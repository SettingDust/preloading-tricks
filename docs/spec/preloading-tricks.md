# Preloading Tricks: Runtime Specification

This specification describes what a mod and its loader must observe during preloading in the [supported environments](../../README.md).

## Entrypoint discovery

A mod registers the fully qualified name of its `PreloadingEntrypoint` implementation in `META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint`. When the provider is visible to early service discovery, startup constructs it so it can register callbacks. The interface has no initialization method. On Forge and NeoForge the provider jar must be visible at the service stage.

## Loader callbacks

- `ADD_EARLY_SERVICES` accepts [early service JARs](#early-service-jars) on Forge and NeoForge.
- `COLLECT_MOD_CANDIDATES` accepts additional candidate paths for discovery in the current startup. Each path is subject to the loader's normal candidate checks.
- `SETUP_LANGUAGE_ADAPTER` invokes registered listeners during language support setup.
- `SETUP_MODS` supplies a `ModManager` for the current loader. Changes made through the manager must be reflected in the mod list used by that loader.

## Early service JARs

Forge and NeoForge invoke `ADD_EARLY_SERVICES` after loading the visible `PreloadingEntrypoint` providers and before discovering mod locators. Fabric does not invoke this event. See the [external and nested JAR example](../../README.md#adding-early-services).

- Use `EarlyServiceManager.add(Path)` only during the callback. It accepts a readable JAR file, not a directory, archive root, or provider instance. It cannot remove or replace services.
- A local file stays at its original location. For a JAR entry in another file system, keep the archive open until `add` returns. The implementation synchronously caches the bytes by SHA-256 and preserves the filename. An unreadable path or invalid archive can fail startup.
- Within one collection, paths that resolve to the same real-path URI are added once. This does not deduplicate provider classes from different JARs. Use distinct module names and avoid split packages on ModLauncher.
- Registration queues JARs, not provider instances. After the callbacks return, ModLauncher adds modules to the SERVICE layer; FancyModLoader appends a child class loader managed by FML. The loader discovers providers through its normal SPI lookups. Do not assume an existing parent class loader can load an added class.
- The event does not restart a discovery pass already underway. A new JAR cannot contribute another `PreloadingEntrypoint`, `ITransformationService`, or `EarlyBootstrapper` to the current pass.

Server GameTests exercise Forge `IModLocator` and NeoForge `IModFileCandidateLocator`. Each run must invoke the external and nested locators exactly once, even when the external path is submitted twice and the enclosing archive closes inside the callback.

## Class transformation

The `ClassTransformConfig` manifest attribute names a JSON resource in the mod jar. A comma-separated value names multiple resources. The `package` and `transformers` fields identify the transformer classes. A valid configuration can target an already-loaded class when the JVM permits retransformation. See the [configuration example](../../README.md#classtransform-configuration).

## Forge variant selection

In a Forge-like environment, an implementation marked `ForgeVariant: LexForge` is eligible on LexForge and excluded on NeoForge. `ForgeVariant: NeoForge` selects the NeoForge environment. This permits both implementations to ship as nested jars in the same mod.

## Startup dependencies and merged resources

For Forge-like artifacts that embed boot dependencies under `libs/boot`, the shipped artifact must contain the jars needed at startup. On ModLauncher the boot classes must be visible in the BOOT layer and readable by the SERVICE modules that use them. On NeoForge FancyModLoader the classloader that loaded `FMLLoader` must be able to resolve those classes. A missing dependency can therefore surface on just one loader.

When inputs are merged into a published jar, duplicate class entries may be excluded. Merged resources must retain the registrations contributed by the inputs: for example, if two inputs register different providers for one service, both names must remain discoverable in the final jar.
