package settingdust.preloading_tricks.modlauncher.module_injector;

import cpw.mods.cl.JarModuleFinder;
import cpw.mods.cl.ModuleClassLoader;
import cpw.mods.jarhandling.SecureJar;
import cpw.mods.modlauncher.api.IModuleLayerManager;
import settingdust.preloading_tricks.forgelike.JavaBypass;
import settingdust.preloading_tricks.forgelike.module_injector.accessor.ModuleAccessor;
import settingdust.preloading_tricks.forgelike.module_injector.accessor.ModuleLayerAccessor;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.LauncherAccessor;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.ModuleClassLoaderAccessor;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.ModuleLayerHandlerAccessor;

import java.lang.invoke.MethodType;
import java.lang.module.Configuration;
import java.lang.module.ModuleFinder;
import java.lang.module.ResolvedModule;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ServiceLoader;
import java.util.Set;

/**
 * Main facade for module injection operations.
 *
 * <p>Provides a unified API for injecting Java modules into ModuleClassLoader and ModuleLayer contexts.
 *
 * <p>All injected modules will have automatic mutual read relationships established.
 */
public class ModuleInjector {
    /** Restrict a fresh SERVICE lookup to direct providers in this injection, never existing services. */
    public static <T> List<ServiceLoader.Provider<T>> addedProviders(Set<Module> added, Class<T> service) {
        if (added.isEmpty()) return List.of();
        var layer = added.iterator().next().getLayer(); // Our own module can be in BOOT.
        var providers = ServiceLoader.load(layer, service).stream()
                .filter(provider -> added.contains(provider.type().getModule())).toList();
        for (var module : added) {
            for (var declaration : module.getDescriptor().provides()) {
                if (!declaration.service().equals(service.getName())) continue;
                for (var implementation : declaration.providers()) {
                    if (providers.stream().noneMatch(p -> p.type().getModule() == module
                            && p.type().getName().equals(implementation))) {
                        throw new IllegalArgumentException("Expected a direct " + service.getName() + " provider: "
                                + implementation + " in " + module.getName());
                    }
                }
            }
        }
        return providers;
    }

    // ==================== Module Injection ====================

    public static Set<Module> injectServiceJars(List<Path> paths) {
        if (paths.isEmpty()) return Set.of();

        var layer = LauncherAccessor.getModuleLayer(IModuleLayerManager.Layer.SERVICE);
        var loader = ModuleLayerHandlerAccessor.getModuleClassLoader(IModuleLayerManager.Layer.SERVICE);
        var jars = paths.stream().map(SecureJar::from).toArray(SecureJar[]::new);
        var names = new HashSet<String>();
        var packages = new HashMap<String, String>();
        for (var module : layer.modules()) {
            for (var pkg : module.getPackages()) packages.put(pkg, module.getName());
        }
        for (var jar : jars) {
            var descriptor = jar.moduleDataProvider().descriptor();
            var name = descriptor.name();
            if (!names.add(name) || layer.findModule(name).isPresent()) {
                throw new IllegalArgumentException("Duplicate SERVICE module " + name + ": " + jar.moduleDataProvider().uri());
            }
            for (var pkg : descriptor.packages()) {
                var owner = packages.putIfAbsent(pkg, name);
                if (owner != null) throw new IllegalArgumentException(
                        "Split SERVICE package " + pkg + " in " + owner + " and " + name);
            }
        }
        var finder = JarModuleFinder.of(jars);
        var configuration = layer.configuration().resolve(ModuleFinder.of(), finder, names);
        if (configuration.modules().size() != names.size()) {
            throw new IllegalStateException("Incomplete SERVICE resolution: " + names);
        }

        try {
            // Entrypoint discovery has already populated this catalog. Append only the new
            // providers, preserving registrations added dynamically by other services.
            var lookup = JavaBypass.TRUSTED_LOOKUP;
            var catalogType = Class.forName("jdk.internal.module.ServicesCatalog");
            var catalog = lookup.findVirtual(ModuleLayer.class, "getServicesCatalog",
                    MethodType.methodType(catalogType)).invoke(layer);
            var register = lookup.findVirtual(catalogType, "register",
                    MethodType.methodType(void.class, Module.class)).bindTo(catalog);

            inject(configuration, loader, layer, false);
            var added = new HashSet<Module>();
            for (var resolved : configuration.modules()) {
                var module = layer.findModule(resolved.name()).orElseThrow();
                register.invokeExact(module);
                added.add(module);
            }
            return Set.copyOf(added);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException("Failed to register SERVICE jars " + paths, e);
        }
    }

    /**
     * Injects modules from a configuration into target class loader and module layer.
     * All injected modules will have mutual read relationships and can read existing modules.
     * All existing modules in the target layer will also be able to read the newly injected modules.
     *
     * @param moduleConfig      configuration containing modules to inject
     * @param targetClassLoader target class loader
     * @param targetLayer       target module layer
     */
    public static void inject(
            Configuration moduleConfig,
            ModuleClassLoader targetClassLoader,
            ModuleLayer targetLayer
    ) {
        inject(moduleConfig, targetClassLoader, targetLayer, true);
    }

    private static void inject(Configuration moduleConfig, ModuleClassLoader targetClassLoader,
                               ModuleLayer targetLayer, boolean linkAll) {
        var targetConfiguration = ModuleClassLoaderAccessor.getConfiguration(targetClassLoader);
        ModuleOperationHelper.mergeConfigurations(targetConfiguration, moduleConfig);

        var allResolvedModules = moduleConfig.modules().stream()
                .map(module -> targetConfiguration.findModule(module.name()).orElseThrow())
                .toList();
        var moduleToReads = new HashMap<Module, Set<ResolvedModule>>();
        var created = new HashSet<Module>();

        for (var resolvedModule : allResolvedModules) {
            var reads = resolvedModule.reads();
            var module = targetLayer.findModule(resolvedModule.name()).orElse(null);
            if (module == null) {
                module = ModuleOperationHelper.createAndRegisterModule(
                        resolvedModule, targetLayer, targetClassLoader, targetConfiguration);
                created.add(module);
            }
            moduleToReads.put(module, reads);
        }

        for (final var module : moduleToReads.entrySet()) {
            if (linkAll) ModuleOperationHelper.setupModuleReads(module.getKey(), targetLayer, module.getValue());
            else ModuleOperationHelper.addDeclaredReads(module.getKey(), targetLayer, module.getValue());
        }

        // Qualified targets can appear later in the batch. Never reset access on existing modules.
        created.forEach(ModuleAccessor::initExportsAndOpens);

        ModuleLayerAccessor.clearModules(targetLayer);

        // Update class loader metadata
        ModuleOperationHelper.updatePackageLookup(targetClassLoader, allResolvedModules);
        ModuleOperationHelper.updateResolvedRoots(targetClassLoader, allResolvedModules);
    }

    /**
     * Injects a single module from JAR into target class loader and layer.
     *
     * @param jar               SecureJar containing the module
     * @param targetClassLoader target class loader
     * @param targetLayer       target module layer
     */
    public static void inject(SecureJar jar, ModuleClassLoader targetClassLoader, ModuleLayer targetLayer) {
        var moduleConfiguration = ModuleClassLoaderAccessor.getConfiguration(targetClassLoader);
        var jarConfiguration = ModuleConfigurationCreator.createConfiguration(jar, moduleConfiguration);
        inject(jarConfiguration, targetClassLoader, targetLayer);
    }

    /**
     * Injects modules from JAR paths into target class loader and layer.
     *
     * @param targetClassLoader target class loader
     * @param targetLayer       target module layer
     * @param jarPaths          JAR file paths (varargs)
     * @throws IllegalArgumentException if any path doesn't end with .jar
     */
    public static void inject(ModuleClassLoader targetClassLoader, ModuleLayer targetLayer, Path... jarPaths) {
        var jars = Arrays.stream(jarPaths)
                .map(SecureJar::from)
                .toArray(SecureJar[]::new);
        var moduleConfiguration = ModuleClassLoaderAccessor.getConfiguration(targetClassLoader);
        var jarConfiguration = ModuleConfigurationCreator.createConfiguration(moduleConfiguration, jars);
        inject(jarConfiguration, targetClassLoader, targetLayer);
    }

    /**
     * Injects modules from JARs into target class loader and layer.
     *
     * @param targetClassLoader target class loader
     * @param targetLayer       target module layer
     * @param jars              SecureJars (varargs)
     */
    public static void inject(ModuleClassLoader targetClassLoader, ModuleLayer targetLayer, SecureJar... jars) {
        var moduleConfiguration = ModuleClassLoaderAccessor.getConfiguration(targetClassLoader);
        var jarConfiguration = ModuleConfigurationCreator.createConfiguration(moduleConfiguration, jars);
        inject(jarConfiguration, targetClassLoader, targetLayer);
    }

    /**
     * Injects modules from JAR paths into a layer.
     *
     * @param targetLayer target layer
     * @param jarPaths    JAR file paths (varargs)
     */
    public static void inject(IModuleLayerManager.Layer targetLayer, Path... jarPaths) {
        inject(
                ModuleLayerHandlerAccessor.getModuleClassLoader(targetLayer),
                LauncherAccessor.getModuleLayer(targetLayer),
                jarPaths
        );
    }

    /**
     * Injects modules from JARs into a layer.
     *
     * @param targetLayer target layer
     * @param jars        SecureJars (varargs)
     */
    public static void inject(IModuleLayerManager.Layer targetLayer, SecureJar... jars) {
        inject(
                ModuleLayerHandlerAccessor.getModuleClassLoader(targetLayer),
                LauncherAccessor.getModuleLayer(targetLayer),
                jars
        );
    }

    /**
     * Injects modules from JAR paths into the same layer as the target class.
     *
     * @param targetClass class whose layer will receive the modules
     * @param jarPaths    JAR file paths (varargs)
     */
    public static void inject(Class<?> targetClass, Path... jarPaths) {
        inject(
                (ModuleClassLoader) targetClass.getClassLoader(),
                targetClass.getModule().getLayer(),
                jarPaths
        );
    }

    /**
     * Injects modules from JARs into the same layer as the target class.
     *
     * @param targetClass class whose layer will receive the modules
     * @param jars        SecureJars (varargs)
     */
    public static void inject(Class<?> targetClass, SecureJar... jars) {
        inject(
                (ModuleClassLoader) targetClass.getClassLoader(),
                targetClass.getModule().getLayer(),
                jars
        );
    }
}
