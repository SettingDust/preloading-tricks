package settingdust.preloading_tricks.neoforge.fancy_mod_loader;

import net.bytebuddy.agent.ByteBuddyAgent;
import net.lenni0451.reflect.Classes;
import net.lenni0451.reflect.stream.RStream;
import net.neoforged.fml.jarcontents.JarContents;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.moddiscovery.ModFile;
import settingdust.preloading_tricks.PreloadingTricks;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;
import settingdust.preloading_tricks.forgelike.EarlyServiceJars;
import settingdust.preloading_tricks.forgelike.UcpClassLoaderInjector;
import settingdust.preloading_tricks.forgelike.specified_forge_variant.ForgeVariants;
import settingdust.preloading_tricks.neoforge.NeoForgeAdapter;
import settingdust.preloading_tricks.util.LoaderPredicates;
import settingdust.preloading_tricks.util.ServiceLoaderUtil;
import settingdust.preloading_tricks.util.class_transform.ClassTransformBootstrap;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FancyModLoaderNeoForgeAdapter implements NeoForgeAdapter {
    public FancyModLoaderNeoForgeAdapter() {
        LoaderPredicates.NeoForge.throwIfNot();
    }

    @Override
    public void bootstrap(final Class<?> sourceClass) throws URISyntaxException, IOException {
        var rootPath = getRootPath(sourceClass);
        injectBootLibraries(rootPath);
        initClassTransform();
        PreloadingTricks.LOGGER.info("[{}] Installed", PreloadingTricks.NAME);
        addClassTransformConfig();
        loadEntrypoints();
        // Reflecting on FMLLoader resolves classes that must be transformed on first load.
        hookInstrumentation();
        appendEarlyServices(EarlyServiceJars.collect());
        registerSetupModsCallback(rootPath);
    }

    private static Path getRootPath(final Class<?> sourceClass) throws URISyntaxException {
        return Path.of(sourceClass.getProtectionDomain().getCodeSource().getLocation().toURI());
    }

    private static void injectBootLibraries(final Path rootPath) throws IOException {
        var contents = JarContents.ofPath(rootPath);
        var prefix = "libs/boot";
        contents.visitContent(
                prefix, (relativePath, resource) -> {
                    if (!relativePath.endsWith(".jar")) return;
                    UcpClassLoaderInjector.inject(
                            contents.getPrimaryPath(),
                            prefix,
                            relativePath,
                            () -> {
                                try {
                                    return contents.openFile(relativePath);
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            },
                            FMLLoader.class.getClassLoader()
                    );
                }
        );
    }

    private static void initClassTransform() throws IOException {
        ByteBuddyAgent.install();
        new ClassTransformBootstrap(ByteBuddyAgent.getInstrumentation());
    }

    private static void addClassTransformConfig() {
        ClassTransformBootstrap.INSTANCE.addConfig("preloading_tricks.neoforge.fml.classtransform.json");
    }

    private static void loadEntrypoints() {
        ServiceLoaderUtil.loadServices(PreloadingEntrypoint.class, false);
    }

    private static void appendEarlyServices(final List<Path> paths) {
        if (paths.isEmpty()) return;

        var loader = RStream.of(FMLLoader.getCurrent());
        var earlyServices = loader.fields().by("earlyServicesJars").<List<ModFile>>get();
        var discovery = Classes.byName("net.neoforged.fml.loading.EarlyServiceDiscovery", FMLLoader.class.getClassLoader());
        var createModFile = RStream.of(discovery).methods().by("createEarlyServiceModFile");
        var contents = new ArrayList<JarContents>(paths.size());
        for (var path : paths) {
            ModFile modFile = createModFile.invokeArgs(path);
            // FML owns each file immediately, even if a later jar fails to open.
            earlyServices.add(modFile);
            contents.add(modFile.getContents());
        }
        loader.methods().by("appendLoader").invokeArgs("Preloading Tricks Early Services", contents);
    }

    private static void hookInstrumentation() {
        ClassTransformBootstrap.INSTANCE
                .getTransformerManager()
                .hookInstrumentation(ByteBuddyAgent.getInstrumentation());
    }

    private static void registerSetupModsCallback(final Path rootPath) {
        PreloadingTricksCallbacks.SETUP_MODS.register(_manager -> {
            if (!(_manager instanceof final NeoForgeModManager manager)) return;
            var mod = manager.createVirtualMod(PreloadingTricks.ID, rootPath);
            manager.add(mod);
            manager.removeIf(it -> !ForgeVariants.NeoForge.accepts(
                    it.getContents().getManifest()));
        });
    }
}
