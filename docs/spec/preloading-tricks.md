# Preloading Tricks: Runtime Specification

This specification describes what a mod and its loader must observe during preloading in the [supported environments](../../README.md).

## Entrypoint discovery

A mod registers the fully qualified name of its `PreloadingEntrypoint` implementation in `META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint`. When the provider is visible to early service discovery, startup constructs it so it can register callbacks. The interface has no initialization method. On Forge and NeoForge the provider jar must be visible at the service stage.

## Loader callbacks

- `ForgeLikePreloadingCallbacks.ADD_EARLY_SERVICES` accepts [early service JARs](#early-service-jars) on Forge and NeoForge.
- `COLLECT_MOD_CANDIDATES` accepts additional candidate paths for discovery in the current startup. Each path is subject to the loader's normal candidate checks.
- `SETUP_LANGUAGE_ADAPTER` invokes registered listeners during language support setup.
- `SETUP_MODS` supplies a `ModManager` for the current loader. Changes made through the manager must be reflected in the mod list used by that loader.

## Early service JARs

Forge and NeoForge invoke `ADD_EARLY_SERVICES` after loading the visible `PreloadingEntrypoint` providers and before discovering mod locators. The callback and manager belong to `settingdust.preloading_tricks.forgelike`, not the common API. See the [external JAR example](../../README.md#adding-early-services).

- Use `EarlyServiceManager.add(Path)` only during the callback. It accepts a readable JAR file, not a directory, archive root, or provider instance. It cannot remove or replace services.
- Only regular files on the default file system are supported. The loader uses the original file in place. Nested entries, unreadable files and invalid archives fail registration.
- Within one collection, paths that resolve to the same real path are added once. This does not deduplicate provider classes from different JARs. ModLauncher rejects conflicting module names and split SERVICE packages before injection. Use direct provider classes, not static JPMS provider factories, for additional transformation services.
- ModLauncher adds modules to the existing SERVICE loader and updates its service catalog. FancyModLoader adds local classpath JARs to the loader of `FMLLoader`. Neither creates a separate loader for these JARs. On Fancy, use `META-INF/services` and keep dependencies visible from that loader.
- Later discovery (including locators) stays native. On ModLauncher, additional `ITransformationService` providers join the service map before `onLoad`, without replacing existing names. The earlier `ITransformerDiscoveryService` pass is not repeated.
- On NeoForge 1.21.1, FML invokes the ModLauncher graphics hook before initializing the window. The hook collects and injects JARs once, then calls only their direct `GraphicsBootstrapper` providers with the original arguments. FML is already iterating the previous SERVICE catalog snapshot. The subsequent transformation service pass sees the added modules natively; it does not repeat collection.
- On FancyModLoader, Preloading Tricks appends JARs in its bootstrap provider constructor while FML is still collecting providers. FML invokes `EarlyBootstrapper` or legacy `GraphicsBootstrapper` with the original arguments. Preloading Tricks does not rescan or manually invoke providers. No earlier stage is replayed.

Server GameTests require one external locator call despite duplicate paths. Fancy also checks one bootstrap call, one matching dependency input and execution of the external `ClassTransformConfig`. ModLauncher checks the native transformation service lifecycle. NeoForge 1.21.1 also requires exactly one external graphics callback with launch arguments before the external transformation service is constructed.

## Class transformation

The `ClassTransformConfig` manifest attribute names a JSON resource in the mod jar. A comma-separated value names multiple resources. The `package` and `transformers` fields identify the transformer classes. A valid configuration can target an already-loaded class when the JVM permits retransformation. See the [configuration example](../../README.md#classtransform-configuration).

## Forge variant selection

In a Forge-like environment, an implementation marked `ForgeVariant: LexForge` is eligible on LexForge and excluded on NeoForge. `ForgeVariant: NeoForge` selects the NeoForge environment. This permits both implementations to ship as nested jars in the same mod.

## Startup dependencies and merged resources

For Forge-like artifacts that embed boot dependencies under `libs/boot`, the shipped artifact must contain the jars needed at startup. On ModLauncher the boot classes must be visible in the BOOT layer and readable by the SERVICE modules that use them. On NeoForge FancyModLoader the classloader that loaded `FMLLoader` must be able to resolve those classes. A missing dependency can therefore surface on just one loader.

When inputs are merged into a published jar, duplicate class entries may be excluded. Merged resources must retain the registrations contributed by the inputs: for example, if two inputs register different providers for one service, both names must remain discoverable in the final jar.
