package settingdust.preloading_tricks.forge.modlauncher.transformer;

import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.api.IModuleLayerManager;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CRedirect;
import net.lenni0451.reflect.stream.RStream;
import net.minecraftforge.fml.loading.moddiscovery.JarInJarDependencyLocator;
import net.minecraftforge.jarjar.selection.JarSelector;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

@CTransformer(JarInJarDependencyLocator.class)
public class JarInJarDependencyLocatorTransformer {
    @CRedirect(method = "scanMods", target = @CTarget(value = "INVOKE",
            target = "Lnet/minecraftforge/jarjar/selection/JarSelector;detectAndSelect(Ljava/util/List;" +
                    "Ljava/util/function/BiFunction;Ljava/util/function/BiFunction;" +
                    "Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/List;"))
    private <T, E extends Throwable> List<T> preloading_tricks$select(
            List<T> sources,
            BiFunction<T, Path, Optional<InputStream>> reader,
            BiFunction<T, Path, Optional<T>> producer,
            Function<T, String> identifier,
            Function<Collection<JarSelector.ResolutionFailureInformation<T>>, E> failure
    ) throws E, ClassNotFoundException {
        // The locator runs in BOOT; the mod and its filter live in SERVICE.
        var manager = Launcher.INSTANCE.findLayerManager().orElseThrow();
        var layers = RStream.of(manager).fields().by("completedLayers")
                .<EnumMap<IModuleLayerManager.Layer, Object>>get();
        var loader = RStream.of(layers.get(IModuleLayerManager.Layer.SERVICE)).fields().by("cl").<ClassLoader>get();
        var filter = loader.loadClass(
                "settingdust.preloading_tricks.forgelike.specified_forge_variant.JarJarVariantFilter");
        reader = RStream.of(filter).methods().by("forge").invokeArgs(reader);
        return JarSelector.detectAndSelect(sources, reader, producer, identifier, failure);
    }
}
