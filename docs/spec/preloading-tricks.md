# Preloading Tricks: Runtime Specification

This specification describes what a mod and its loader must observe during preloading in the [supported environments](../../README.md).

## Entrypoint discovery

A mod registers the fully qualified name of its `PreloadingEntrypoint` implementation in `META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint`. When the provider is visible to early service discovery, startup constructs it so it can register callbacks. The interface has no initialization method. On Forge and NeoForge the provider jar must be visible at the service stage.

## Loader callbacks

- `COLLECT_MOD_CANDIDATES` accepts additional candidate paths for discovery in the current startup. Each path is subject to the loader's normal candidate checks.
- `SETUP_LANGUAGE_ADAPTER` invokes registered listeners during language support setup.
- `SETUP_MODS` supplies a `ModManager` for the current loader. Changes made through the manager must be reflected in the mod list used by that loader.

## Class transformation

The `ClassTransformConfig` manifest attribute names a JSON resource in the mod jar. A comma-separated value names multiple resources. The `package` and `transformers` fields identify the transformer classes. A valid configuration can target an already-loaded class when the JVM permits retransformation. See the [configuration example](../../README.md#classtransform-configuration).

## Forge variant selection

In a Forge-like environment, an implementation marked `ForgeVariant: LexForge` is eligible on LexForge and excluded on NeoForge. `ForgeVariant: NeoForge` selects the NeoForge environment. This permits both implementations to ship as nested jars in the same mod.

## Startup dependencies and merged resources

For Forge-like artifacts that embed boot dependencies under `libs/boot`, the shipped artifact must contain the jars needed at startup. On ModLauncher the boot classes must be visible in the BOOT layer and readable by the SERVICE modules that use them. On NeoForge FancyModLoader the classloader that loaded `FMLLoader` must be able to resolve those classes. A missing dependency can therefore surface on just one loader.

When inputs are merged into a published jar, duplicate class entries may be excluded. Merged resources must retain the registrations contributed by the inputs: for example, if two inputs register different providers for one service, both names must remain discoverable in the final jar.
