### Overview

**Preloading Tricks** lets Minecraft mod authors run code while the loader is still discovering mods and setting up language support.
For example, a mod can supply a candidate JAR during discovery, before its normal initialization code would run.

See the [product requirements](https://github.com/SettingDust/preloading-tricks/blob/main/docs/prd/preloading-tricks.md) for use cases and the [runtime specification](https://github.com/SettingDust/preloading-tricks/blob/main/docs/spec/preloading-tricks.md) for when each hook runs and what it can change.

### Minecraft versions

The build defines client runs and server GameTests for these combinations. The matrix lists development targets, not every compatible version.

| Minecraft | Fabric Loader | Forge (LexForge) | NeoForge | Java |
| --- | --- | --- | --- | --- |
| 1.20.1 | 0.20.1 | 47.4.29 | — | 17 |
| 1.21.1 | 0.20.1 | — | 21.1.268 | 21 |
| 26.1.2 | 0.20.1 | — | 26.1.2.130 | 25 |
| 26.4 | 0.20.1 | — | 26.4.0.0-beta | 25 |

On Minecraft 26.4, server GameTests verified that the Fabric language adapter ran the early callback and that NeoForge discovered the virtual mod. These tests do not verify client startup.

---

### Features

* **Early entrypoint.** Implement `PreloadingEntrypoint` and list the fully qualified name of your implementation in `META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint`. The loader constructs the provider during startup.

    * In the provider constructor, register listeners with `PreloadingTricksCallbacks` for the stages your mod needs:
        * `SETUP_LANGUAGE_ADAPTER` runs during language adapter setup.
        * `COLLECT_MOD_CANDIDATES` lets you supply paths for the loader to inspect during discovery.
        * `SETUP_MODS` gives you a `ModManager` to query, add or remove mods during setup.
* **Class transformation.** `ClassTransform` uses Java Instrumentation to transform classes, including classes the JVM has already loaded if they support retransformation.
  Eligible targets include JDK and class loader classes.
  Declare your transformers in the [mod manifest](#classtransform-configuration).

* **Forge variant detection.** A mod can select the implementation for the running Forge-like loader.
  * Use `ForgeVariants` to identify the loader at runtime, or [mark a variant-specific JAR](#forge-variant-detection-forge-like-only) in its manifest.

---

### Usage (Gradle)

Add the repository and dependency to your mod project:

**Kotlin DSL:**

```kotlin
repositories {
    maven("https://settingdust-maven.web.app/maven/")
}

dependencies {
    // Use the base coordinate for Gradle variant selection.
    implementation("settingdust.preloading_tricks:PreloadingTricks:VERSION")

    // To pin a platform artifact, replace the dependency above with one of these:
    // implementation("settingdust.preloading_tricks:PreloadingTricks:VERSION:platform-fabric")
    // implementation("settingdust.preloading_tricks:PreloadingTricks:VERSION:platform-forge-modlauncher")
    // implementation("settingdust.preloading_tricks:PreloadingTricks:VERSION:platform-neoforge-modlauncher")
    // implementation("settingdust.preloading_tricks:PreloadingTricks:VERSION:platform-neoforge-fancy-mod-loader")
}
```

Replace `VERSION` with the published Preloading Tricks version you want to use.

With [Cloche](https://github.com/terrarium-earth/cloche), Gradle uses the target’s loader and Minecraft attributes to select a matching variant.

---

### ClassTransform Configuration

On Forge and NeoForge, use Preloading Tricks **3.8.1 or later**. In 3.7.4 and 3.8.0, the loader could silently skip the `ClassTransformConfig` manifest entry.

On all platforms, put the JSON configuration in your mod JAR and name the resource in `META-INF/MANIFEST.MF`:

```
ClassTransformConfig: example.classtransform.json
```

On Forge and NeoForge, separate multiple resource names with commas and no spaces. On Fabric, use one JSON file and list all transformer classes in its `transformers` array.

Forge and NeoForge example:

```
ClassTransformConfig: first.classtransform.json,second.classtransform.json
```

The `package` field supplies the common prefix for the class names in `transformers`. For example, `example.classtransform.json` can register the following transformer:

```json
{
  "package": "settingdust.preloading_tricks.neoforge.fancy_mod_loader.transformer",
  "transformers": [
    "preloading_callback.FMLLoaderTransformer"
  ]
}
```

---

### Forge Variant Detection (Forge-like only)

A single distribution can bundle separate LexForge and NeoForge implementations as nested JARs. Mark each nested JAR with its target loader so only the matching implementation loads.

**Configuration:**

In the LexForge implementation’s `META-INF/MANIFEST.MF`, set:
```
ForgeVariant: LexForge
```
In the NeoForge implementation’s manifest, set:
```
ForgeVariant: NeoForge
```
