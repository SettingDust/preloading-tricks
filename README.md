### Overview

**Preloading Tricks** lets Minecraft mod authors run code while the loader is still discovering mods and setting up language support.
For example, a mod can supply a candidate JAR during discovery, before its normal initialization code would run.

The [product requirements](docs/prd/preloading-tricks.md) describe the use cases. The [runtime specification](docs/spec/preloading-tricks.md) explains when each hook runs and what it can change.

The current build defines client test targets for the following Minecraft versions. Startup results refer to the development build with the loader versions shown.

| Loader | Minecraft targets | Client startup |
| --- | --- | --- |
| Fabric Loader 0.20.1 | 1.20.1, 1.21.1, 26.1.2, 26.3 | The client loaded the bundled Reflect library and initialized sound and textures on 26.1.2 and 26.3. Startup on 1.20.1 and 1.21.1 is unverified with this loader version. |
| Forge (LexForge) 47.4.29 | 1.20.1 | Startup failed because the module path contained two modules with the same name. |
| NeoForge | 1.21.1, 26.1.2, 26.3 | The client initialized sound and textures on 1.21.1 (21.1.268) and 26.3 (26.3.0.119). Startup on 26.1.2 (26.1.2.130) is unverified. |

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

On all platforms, put the JSON configuration in your mod JAR and name the resource in `META-INF/MANIFEST.MF`:

```
ClassTransformConfig: example.classtransform.json
```

To load more than one configuration, separate the resource names with commas:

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
