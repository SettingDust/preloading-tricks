package settingdust.preloading_tricks.neoforge.fancy_mod_loader.transformer;

import net.neoforged.fml.loading.FMLLoader;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CRedirect;
import net.lenni0451.reflect.stream.RStream;
import net.neoforged.fml.loading.moddiscovery.locators.JarInJarDependencyLocator;
import net.neoforged.jarjar.selection.JarSelector;

import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

@CTransformer(JarInJarDependencyLocator.class)
public class JarInJarDependencyLocatorTransformer {
    @CRedirect(method = "scanMods", target = @CTarget(value = "INVOKE",
            target = "Lnet/neoforged/jarjar/selection/JarSelector;detectAndSelect(Ljava/util/List;" +
                    "Ljava/util/function/BiFunction;Ljava/util/function/BiFunction;" +
                    "Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/List;"))
    private <T, E extends Throwable> List<T> preloading_tricks$select(
            List<T> sources,
            BiFunction<T, String, Optional<InputStream>> reader,
            BiFunction<T, String, Optional<T>> producer,
            Function<T, String> identifier,
            Function<Collection<JarSelector.ResolutionFailureInformation<T>>, E> failure
    ) throws E, ClassNotFoundException {
        var loader = FMLLoader.getCurrent().getCurrentClassLoader();
        var filter = loader.loadClass(
                "settingdust.preloading_tricks.forgelike.specified_forge_variant.JarJarVariantFilter");
        reader = RStream.of(filter).methods().by("fancy").invokeArgs(reader);
        return JarSelector.detectAndSelect(sources, reader, producer, identifier, failure);
    }
}
