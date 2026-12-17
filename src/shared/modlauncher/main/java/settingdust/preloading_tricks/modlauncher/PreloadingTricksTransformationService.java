package settingdust.preloading_tricks.modlauncher;

import cpw.mods.modlauncher.LaunchPluginHandler;
import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.TransformationServiceDecorator;
import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.IModuleLayerManager;
import cpw.mods.modlauncher.api.ITransformationService;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import cpw.mods.niofs.union.UnionPath;
import net.bytebuddy.agent.ByteBuddyAgent;
import net.lenni0451.reflect.stream.RStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import settingdust.preloading_tricks.PreloadingTricks;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.forgelike.EarlyServiceJars;
import settingdust.preloading_tricks.forgelike.module_injector.accessor.ModuleAccessor;
import settingdust.preloading_tricks.forgelike.module_injector.accessor.ModuleLayerAccessor;
import settingdust.preloading_tricks.modlauncher.class_transform.ClassTransformLaunchPlugin;
import settingdust.preloading_tricks.modlauncher.module_injector.ModuleConfigurationCreator;
import settingdust.preloading_tricks.modlauncher.module_injector.ModuleInjector;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.LauncherAccessor;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.ModuleClassLoaderAccessor;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.ModuleLayerHandlerAccessor;
import settingdust.preloading_tricks.util.ServiceLoaderUtil;
import settingdust.preloading_tricks.util.class_transform.ClassTransformBootstrap;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;

public class PreloadingTricksTransformationService implements ITransformationService,
        java.util.function.Consumer<Map<String, TransformationServiceDecorator>> {
    private static boolean initialized;
    private final Set<Module> additions;
    private final Throwable initializationFailure;
    private static final Logger LOGGER = LogManager.getLogger(PreloadingTricks.NAME);

    public static void init() {
        try {
            var codeSource = PreloadingTricksTransformationService.class.getProtectionDomain().getCodeSource();
            var rootPath = (UnionPath) Path.of(codeSource.getLocation().toURI());

            var bootClassLoader = ModuleLayerHandlerAccessor.getModuleClassLoader(IModuleLayerManager.Layer.BOOT);
            var bootJars = Files.list(rootPath.resolve("libs/boot"))
                                .filter(it -> it.getFileName().toString().endsWith(".jar"))
                                .toList();
            LOGGER.info("Injected {} jars into BOOT layer", bootJars.size());
            LOGGER.debug("Injected jars: {}", bootJars);
            var configuration = ModuleConfigurationCreator.createConfigurationFromPaths(
                bootJars,
                ModuleClassLoaderAccessor.getConfiguration(bootClassLoader)
            );
            var bootLayer = LauncherAccessor.getModuleLayer(IModuleLayerManager.Layer.BOOT);
            ModuleInjector.inject(
                configuration,
                bootClassLoader,
                bootLayer
            );

            var bootNameToModule = ModuleLayerAccessor.getNameToModule(bootLayer);
            var serviceModules = LauncherAccessor.getModuleLayer(IModuleLayerManager.Layer.SERVICE).modules();
            for (final var module : configuration.modules()) {
                for (final var serviceModule : serviceModules) {
                    ModuleAccessor.implAddReads(serviceModule, bootNameToModule.get(module.name()));
                }
            }

            ByteBuddyAgent.install();

            new ClassTransformBootstrap(ByteBuddyAgent.getInstrumentation());
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    public PreloadingTricksTransformationService() {
        // ModLauncher catches ServiceConfigurationError from Provider.get() and skips the service.
        // Its subsequent toMap(ITransformationService::name, ...) runs outside that catch.
        Set<Module> added = Set.of();
        Throwable failure = null;
        try {
            // When graphics ran first, ModLauncher discovers the injected transformers natively.
            added = initializeOnce();
            if (added.stream().flatMap(module -> module.getDescriptor().provides().stream())
                    .anyMatch(p -> p.service().equals(ITransformationService.class.getName()))) {
                AdditionalTransformationServices.install();
            }
        } catch (Throwable cause) {
            failure = cause;
        }
        additions = added;
        initializationFailure = failure;
    }

    /** Only the first caller receives modules to dispatch for the SPI pass already in progress. */
    public static synchronized Set<Module> initializeOnce() {
        if (initialized) return Set.of();
        TransformationServiceCallback.invoker.init();
        if (ClassTransformBootstrap.INSTANCE == null) {
            PreloadingTricks.LOGGER.debug(
                "The `CLASS_TRANSFORM` is null. Looks like it's loaded from unnamed module at the second time. Need to address by the developer. Ignore this message");
            return Set.of();
        }
        PreloadingTricks.LOGGER.info("{} Installed", PreloadingTricks.NAME);

        injectClassTransform();

        ClassTransformBootstrap.INSTANCE
            .getTransformerManager()
            .hookInstrumentation(ByteBuddyAgent.getInstrumentation());

        ServiceLoaderUtil.loadServices(
                PreloadingEntrypoint.class,
                ServiceLoader.load(PreloadingEntrypoint.class.getModule().getLayer(), PreloadingEntrypoint.class),
                false
        );

        var added = ModuleInjector.injectServiceJars(EarlyServiceJars.collect());
        initialized = true;
        return added;
    }

    @Override
    public void accept(Map<String, TransformationServiceDecorator> services) {
        AdditionalTransformationServices.merge(services, additions);
    }

    private static void injectClassTransform() {
        PreloadingTricks.LOGGER.info("Inject ClassTransformLaunchPlugin");
        LaunchPluginHandler launchPlugins =
            RStream.of(Launcher.class).fields().by("launchPlugins").get(Launcher.INSTANCE);
        Map<String, ILaunchPluginService> plugins =
            RStream.of(LaunchPluginHandler.class).fields().by("plugins").get(launchPlugins);
        plugins.put("class_transform", new ClassTransformLaunchPlugin());
    }

    @Override
    public String name() {
        if (initializationFailure != null) {
            throw new IllegalStateException("Preloading Tricks failed during ModLauncher initialization", initializationFailure);
        }
        return PreloadingTricks.NAME;
    }

    @Override
    public void initialize(final IEnvironment environment) {}

    @Override
    public void onLoad(final IEnvironment env, final Set<String> otherServices) {}

    @Override
    public List transformers() {
        return List.of();
    }
}
