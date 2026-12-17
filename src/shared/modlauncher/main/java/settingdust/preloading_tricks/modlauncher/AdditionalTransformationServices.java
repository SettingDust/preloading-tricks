package settingdust.preloading_tricks.modlauncher;

import cpw.mods.modlauncher.TransformationServiceDecorator;
import cpw.mods.modlauncher.api.ITransformationService;
import settingdust.preloading_tricks.modlauncher.module_injector.ModuleInjector;
import net.lenni0451.classtransform.annotations.CInline;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.lenni0451.classtransform.utils.ASMUtils;
import settingdust.preloading_tricks.PreloadingTricks;
import settingdust.preloading_tricks.forgelike.JavaBypass;
import settingdust.preloading_tricks.util.class_transform.ClassTransformBootstrap;

import java.lang.invoke.MethodType;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

final class AdditionalTransformationServices {
    private AdditionalTransformationServices() {}

    // discoverServices is already on the stack. Its serviceLookup is assigned only after
    // our constructor returns, so merge at the next method, before the first onLoad.
    static void install() {
        try (var bytes = Handler.class.getResourceAsStream("/" + Handler.class.getName().replace('.', '/') + ".class")) {
            if (bytes == null) throw new IllegalStateException("Missing service handler transformer");
            ClassTransformBootstrap.INSTANCE.getTransformerManager().addTransformer(
                    ASMUtils.fromBytes(bytes.readAllBytes()), true, true);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    @CTransformer(name = "cpw.mods.modlauncher.TransformationServicesHandler")
    static class Handler {
        @CShadow private Map<String, TransformationServiceDecorator> serviceLookup;

        @CInline
        @CInject(method = "loadTransformationServices", target = @CTarget("HEAD"))
        @SuppressWarnings("unchecked")
        private void mergeAdditionalServices() throws ReflectiveOperationException {
            // Inlined into BOOT: lookup has package access to the native decorator.
            var self = serviceLookup.get(PreloadingTricks.NAME);
            var getter = TransformationServiceDecorator.class.getDeclaredMethod("getService");
            ((Consumer<Map<String, TransformationServiceDecorator>>) getter.invoke(self)).accept(serviceLookup);
        }
    }

    static void merge(Map<String, TransformationServiceDecorator> services, Set<Module> added) {
        try {
            var lookup = JavaBypass.TRUSTED_LOOKUP;
            var constructor = lookup.findConstructor(TransformationServiceDecorator.class,
                    MethodType.methodType(void.class, ITransformationService.class));
            var getter = lookup.findVirtual(TransformationServiceDecorator.class, "getService",
                    MethodType.methodType(ITransformationService.class));
            for (var provider : ModuleInjector.addedProviders(added, ITransformationService.class)) {
                // A loader may have picked up the provider while its original stream was still open.
                boolean discovered = false;
                for (var decorator : services.values()) {
                    if (getter.invoke(decorator).getClass() == provider.type()) {
                        discovered = true;
                        break;
                    }
                }
                if (discovered) continue;
                var service = provider.get();
                var name = service.name();
                var wrapped = (TransformationServiceDecorator) constructor.invokeExact(service);
                if (services.putIfAbsent(name, wrapped) != null) {
                    throw new IllegalStateException("Duplicate transformation service: " + name);
                }
            }
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException("Cannot register additional transformation services", e);
        }
    }
}
