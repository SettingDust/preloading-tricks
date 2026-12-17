import cloche.standard.*
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.target.FabricTarget
import earth.terrarium.cloche.api.target.ForgeLikeTarget
import earth.terrarium.cloche.api.target.MinecraftTarget
import earth.terrarium.cloche.api.target.NeoforgeTarget
import net.msrandom.minecraftcodev.core.utils.lowerCamelCaseGradleName
import net.msrandom.minecraftcodev.runs.task.WriteClasspathFile
import org.gradle.jvm.tasks.Jar

plugins {
    id("cloche.standard")
    `maven-publish`
}

group = "settingdust.preloading_tricks"
base { archivesName.set(providers.gradleProperty("archive_name")) }

// Shared Java is compiled directly; no source uses Cloche class extensions or expect/actual.
configurations.matching { it.name.endsWith("annotationProcessor", ignoreCase = true) }.configureEach {
    exclude(group = "net.msrandom", module = "java-class-extensions-processor")
    exclude(group = "net.msrandom", module = "java-expect-actual-processor")
}

val projectModId = providers.gradleProperty("id").get()
val sourceUrl = providers.gradleProperty("source").get()

tasks.withType<ProcessResources>().configureEach {
    val modVersion = project.version.toString()
    inputs.property("preloadingVersion", modVersion)
    filesMatching("preloading_tricks.version") { expand("version" to modVersion) }
}

repositories {
    maven("https://maven.lenni0451.net/snapshots/") {
        content { includeGroupAndSubgroups("net.lenni0451") }
    }
}

val reflect = "net.lenni0451:Reflect:1.6.3"
val unchecked = "net.lenni0451.commons:unchecked:1.9.2"
val transformVersion = "1.15.1-SNAPSHOT"
val transformCore = "net.lenni0451.classtransform:core:$transformVersion"
val additionalProvider = "net.lenni0451.classtransform:additionalclassprovider:$transformVersion"
val mixinsTranslator = "net.lenni0451.classtransform:mixinstranslator:$transformVersion"
val byteBuddyAgent = "net.bytebuddy:byte-buddy-agent:1.18.8"

fun MinecraftTarget.game(mc: String, loader: String, java: Int, parchmentVersion: String? = null) {
    minecraftVersion.set(mc)
    loaderVersion.set(loader)
    mixinPreapplication.set(false)
    if (parchmentVersion != null) mappings {
        official()
        parchment(parchmentVersion)
    }
    tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) { options.release.set(java) }
    minecraftDefaults(project)
    languageSupport(project)
}

fun FabricTarget.fabricGame(mc: String, java: Int, apiVersion: String, parchment: String? = null) {
    game(mc, "0.20.1", java, parchment)
    includedClient()
    fabricApi(project, "$apiVersion+$mc")
}

fun MinecraftTarget.developmentWithGameTests(fixtures: String) {
    val fabric = this is FabricTarget
    val distribution = configurations.getByName("runtimeElements").outgoing.artifacts.files
    val legacy = this is NeoforgeTarget && minecraftVersion.get() == "1.21.1"
    val testDir = layout.buildDirectory.dir("gametest-native/$featureName")
    val testId = "preloading_tricks_test"
    val targetName = requireNotNull(featureName)
    test {
        val root = "src/gametest"
        if (fabric) {
            sourceSet.java.srcDirs("$root/fabric/common/java", "$root/fabric/$fixtures/java")
            sourceSet.resources.srcDir("$root/fabric/common/resources")
            sourceSet.compileClasspath += project.sourceSets.getByName("platformFabric").output
            val feature = targetName.replaceFirstChar(Char::uppercase)
            configurations.named("mod${feature}TestImplementation") { extendsFrom(configurations.getByName("mod${feature}Implementation")) }
        } else {
            // The test mod supplies its own loader metadata, not the distribution identity.
            tasks.named("generate${targetName.replaceFirstChar(Char::uppercase)}TestModsToml") { enabled = false }
            val dir = if (fixtures == "neo") "$root/neo" else "$root/forge/$fixtures"
            sourceSet.java.srcDir("$dir/java")
            sourceSet.resources.srcDir("$dir/resources")
            if (fixtures != "neo") {
                sourceSet.java.srcDir("$root/forge/shared/java")
                tasks.named<ProcessResources>(sourceSet.processResourcesTaskName) {
                    from("$root/forge/empty.nbt") { into("data/$testId/" + if (legacy) "structure" else "structures") }
                }
            }
        }
    }
    developmentTarget(project)
    runs {
        test {
            workingDirectory.set(testDir)
            if (fabric) {
                jvmArguments.add(testDir.map { "-Dfabric-api.gametest.report-file=${it.file("gametest-results.xml").asFile.absolutePath}" })
                jvmArguments.add(distribution.elements.map { "-Dfabric.addMods=${it.single().asFile.absolutePath}" })
                runTask.configure {
                    dependsOn(distribution)
                    doFirst { testDir.get().asFile.mkdirs() }
                }
            } else {
                val testSource = project.sourceSets.getByName("${targetName}Test")
                // Keep the provider classes off both the game and launcher classpaths.
                val serviceRoot = "src/gametest/services"
                val family = if (fixtures == "forge") "forge" else "neo"
                val feature = targetName.replaceFirstChar(Char::uppercase)
                val stage = when {
                    fixtures == "forge" || legacy -> "transformation"
                    minecraftVersion.get().startsWith("26.1.") -> "graphics"
                    else -> "early"
                }
                val fancy = stage != "transformation"
                val transformApi = if (fancy) project.configurations.detachedConfiguration(
                    project.dependencies.create(transformCore)
                ) else files()
                val compileProbe = tasks.register<JavaCompile>("compile${feature}ServiceProbe") {
                    source("$serviceRoot/common", "$serviceRoot/$family", "$serviceRoot/$stage")
                    if (fancy) source("$serviceRoot/fancy")
                    if (legacy) source("$serviceRoot/modlauncher-graphics")
                    classpath = testSource.compileClasspath + project.sourceSets.getByName("api").output +
                        project.sourceSets.getByName("sharedForgelike").output + transformApi
                    destinationDirectory.set(layout.buildDirectory.dir("service-probes/$targetName/classes"))
                    options.release.set(17)
                }
                val external = tasks.register<Jar>("${targetName}ExternalLocatorJar") {
                    archiveFileName.set("external.jar")
                    destinationDirectory.set(testDir)
                    from(compileProbe) { include("external/**") }
                    from("$serviceRoot/$family-external")
                    from("$serviceRoot/$stage-external")
                    if (legacy) from("$serviceRoot/modlauncher-graphics-external")
                    if (fancy) {
                        from("$serviceRoot/fancy-external")
                        manifest.attributes("ClassTransformConfig" to "probe-transform.json")
                    }
                }
                val probe = tasks.register<Jar>("${targetName}ServiceProbeJar") {
                    archiveFileName.set("service-probe.jar")
                    destinationDirectory.set(testDir.map { it.dir("mods") })
                    from(compileProbe) { include("probe/**") }
                    from("$serviceRoot/probe")
                }
                val testOutput = files(testSource.output.classesDirs, testSource.output.resourcesDir)
                    .builtBy(testSource.classesTaskName)
                val folders = providers.provider { testOutput.files.joinToString(File.pathSeparator) { "$testId%%${it.absolutePath}" } }
                environment.put("MOD_CLASSES", folders)
                runTask.configure {
                    dependsOn(testOutput)
                    dependsOn(external, probe)
                    // Forge scans the system classpath, excluding legacyClassPath entries.
                    if (fixtures == "forge") doFirst { classpath(probe) }
                    if (legacy) {
                        val metadata = layout.buildDirectory.dir("generated/metadata/$targetName")
                        doFirst { setClasspath(classpath.filter { !it.startsWith(metadata.get().asFile) }) }
                    }
                    doFirst { testDir.get().asFile.mkdirs() }
                }
                if (this@developmentWithGameTests is NeoforgeTarget && !legacy) {
                    arguments("--tests", "preloading_tricks_test:virtual_mod", "--report", "gametest-results.xml")
                } else {
                    val loader = if (legacy) "neoforge" else "forge"
                    jvmArguments("-D$loader.enabledGameTestNamespaces=preloading_tricks_test")
                    if (!legacy) {
                        // Forge compares service JAR paths, not module names. Use the same
                        // transformed fmlloader in BOOT and on the test process classpath.
                        val original = tasks.named<WriteClasspathFile>("writeVersionForge201TestLegacyClasspath")
                        runTask.configure {
                            val template = layout.projectDirectory.file("src/gametest/forge/forge/empty.snbt")
                            inputs.file(template)
                            doFirst {
                                val file = testDir.get().file("gameteststructures/empty.snbt").asFile
                                file.parentFile.mkdirs()
                                template.asFile.copyTo(file, overwrite = true)
                            }
                        }
                        // Userdev searches paths by substring. Give client resources a name
                        // distinct from the patched forge-<version> game JAR.
                        val extra = tasks.register<Copy>("stageForgeGameTestClientExtra") {
                            from(original.map { it.classpath.filter { jar -> jar.name.endsWith("-client-extra.jar") } })
                            into(layout.buildDirectory.dir("gametest-fixtures/forge-resources"))
                            rename { "client-extra.jar" }
                        }
                        val aligned = tasks.register<WriteClasspathFile>("writeForgeGameTestBootstrapClasspath") {
                            classpath.from(original.map { writer -> writer.classpath.filter {
                                !it.name.startsWith("fmlloader-") && !it.name.endsWith("-client-extra.jar")
                            } })
                            dependsOn(extra)
                            classpath.from(layout.buildDirectory.file("gametest-fixtures/forge-resources/client-extra.jar"))
                            classpath.from(project.sourceSets.named("versionForge201Test").map { set ->
                                set.runtimeClasspath.filter { it.name.startsWith("fmlloader-") }
                            })
                            separator.set(original.flatMap { it.separator })
                            output.set(layout.buildDirectory.file("gametest-fixtures/forge-bootstrap-classpath.txt"))
                        }
                        prop("legacyClassPath.file", aligned.flatMap { it.output }.map { it.asFile.absolutePath })
                        runTask.configure { dependsOn(aligned) }
                    }
                }
                if (legacy) {
                    dependencies.add("${targetName}TestLegacyClasspath", files(probe))
                    configurations.named("${targetName}TestLegacyClasspath") {
                        extendsFrom(configurations.getByName("${targetName}LegacyClasspath"))
                        attributes {
                            attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category::class.java, Category.LIBRARY))
                            attribute(Attribute.of("net.neoforged.distribution", String::class.java), "server")
                        }
                    }
                }
            }
        }
        client {
            jvmArguments("-Dmixin.debug.verbose=true", "-Dmixin.debug.export=true", "-Dclasstransform.dumpClasses=true")
            if (fabric) {
                // The dev classpath transform strips nested jars; let Fabric discover the distribution itself.
                jvmArguments.add(distribution.elements.map { "-Dfabric.addMods=${it.single().asFile.absolutePath}" })
                runTask.configure { dependsOn(distribution) }
            }
        }
    }
    // Exercise the shipped combined artifact. There is deliberately no remapped dev publication.
    if (fabric) return
    if (this is NeoforgeTarget && minecraftVersion.get() == "1.21.1") {
        legacyClasspath.add(distribution)
    } else dependencies { modRuntimeOnly.add(distribution) }
}

// Platforms are loader integrations, not MC-specific implementations. Keep the published
// cross-version contract; exact MC defaults are appropriate only for the run fixtures.
fun MinecraftTarget.platformCompatibility() {
    metadata.dependency {
        modId.set("minecraft")
        type.set(CommonMetadata.Dependency.Type.Required)
        version { start.set("1.20.1") }
    }
}

cloche {
    metadata {
        modId.set(projectModId)
        name.set(project.providers.gradleProperty("name"))
        description.set(project.providers.gradleProperty("description"))
        license.set("Apache License 2.0")
        icon.set("assets/$projectModId/icon.png")
        sources.set(sourceUrl)
        issues.set("$sourceUrl/issues")
        author(project.providers.gradleProperty("author").get())
    }

    common {}
    val commonApi = common("api") {
        tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) { options.release.set(17) }
    }
    val core = common("core") {
        dependsOn(commonApi)
        tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) { options.release.set(17) }
        dependencies { compileOnly("org.spongepowered:mixin:0.8.7") }
    }
    val forgeLike = common("shared:forgelike") {
        dependsOn(core)
        tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) { options.release.set(17) }
    }
    val modLauncher = common("shared:modlauncher") {
        dependsOn(core, forgeLike)
        tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) { options.release.set(17) }
    }
    val neoShared = common("shared:neoforge") {
        dependsOn(core, forgeLike)
        tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) { options.release.set(21) }
    }

    val fabricPlatform = fabric("platform:fabric") {
        dependsOn(core)
        platformCompatibility()
        fabricGame("1.20.1", 17, "0.92.13", "2023.09.03")
        metadata { languageAdapters.put(projectModId, "$group.fabric.PreloadingTricksLanguageAdapter") }
        dependencies {
            listOf(reflect, transformCore, byteBuddyAgent).forEach { api(it); include(it) }
            implementation(additionalProvider) { exclude(group = "com.google.guava") }
            implementation(mixinsTranslator)
            include(additionalProvider)
            include(mixinsTranslator)
            include(unchecked)
        }
    }

    val forgePlatform = forge("platform:forge:modlauncher") {
        dependsOn(core, modLauncher)
        platformCompatibility()
        game("1.20.1", "47.4.29", 17, "2023.09.03")
        tasks.named(generateModsTomlTaskName) { enabled = false }
        dependencies {
            implementation("io.github.llamalad7:mixinextras-common:0.5.4")
            api(reflect)
            api(transformCore)
            implementation(additionalProvider) { exclude(group = "com.google.guava") }
            implementation(mixinsTranslator)
            implementation(byteBuddyAgent)
        }
    }
    val neoModLauncher = neoforge("platform:neoforge:modlauncher") {
        dependsOn(core, forgeLike, modLauncher, neoShared)
        platformCompatibility()
        game("1.21.1", "21.1.268", 21, "2024.11.17")
        metadata {
            modLoader.set("lowcodefml")
            loaderVersion { start.set("0") }
        }
        tasks.named(generateModsTomlTaskName) { enabled = false }
    }
    val neoFancy = neoforge("platform:neoforge:fancy-mod-loader") {
        dependsOn(core, forgeLike, neoShared)
        platformCompatibility()
        game("26.1.2", "26.1.2.130", 25)
    }
    val neoEarly = neoforge("platform:neoforge:early-bootstrap") {
        dependsOn(core, forgeLike, neoShared)
        platformCompatibility()
        game("26.3", "26.3.0.119", 25)
        tasks.named(generateModsTomlTaskName) { enabled = false }
    }

    listOf(neoModLauncher, neoFancy, neoEarly).forEach { target ->
        target.dependencies {
            api(reflect)
            api(transformCore) { exclude(group = "org.ow2.asm") }
            listOf(additionalProvider, mixinsTranslator).forEach { library ->
                implementation(library) { exclude(group = "org.ow2.asm"); exclude(group = "com.google.guava") }
            }
            implementation(byteBuddyAgent)
        }
        listOf(reflect, transformCore, additionalProvider, mixinsTranslator, byteBuddyAgent).forEach {
            target.legacyClasspath.add(it)
        }
    }
    listOf(forgePlatform, neoModLauncher, neoFancy).forEach { target ->
        target.metadata {
            dependency {
                modId.set(projectModId)
                type.set(CommonMetadata.Dependency.Type.Recommended)
            }
        }
        val boot = configurations.create(lowerCamelCaseGradleName(target.featureName, "bootClasspath")) {
            isCanBeResolved = true
            isCanBeConsumed = false
            isTransitive = false
        }
        listOf(unchecked, reflect, transformCore, additionalProvider, mixinsTranslator, byteBuddyAgent).forEach {
            project.dependencies.add(boot.name, it)
        }
        tasks.named<Jar>(target.jarTaskName) { from(boot) { into("libs/boot") } }
    }

    fabric("version:fabric:20.1") { fabricGame("1.20.1", 17, "0.92.13", "2023.09.03"); developmentWithGameTests("legacy") }
    fabric("version:fabric:21.1") { fabricGame("1.21.1", 21, "0.116.19", "2024.11.17"); developmentWithGameTests("legacy") }
    fabric("version:fabric:26.1") { fabricGame("26.1.2", 25, "0.155.4"); developmentWithGameTests("modern") }
    fabric("version:fabric:26.4") { fabricGame("26.4", 25, "0.169.2"); developmentWithGameTests("modern") }
    forge("version:forge:20.1") { game("1.20.1", "47.4.29", 17, "2023.09.03"); developmentWithGameTests("forge") }
    neoforge("version:neoforge:21.1") { game("1.21.1", "21.1.268", 21, "2024.11.17"); developmentWithGameTests("neoforge") }
    neoforge("version:neoforge:26.1") { game("26.1.2", "26.1.2.130", 25); developmentWithGameTests("neo") }
    neoforge("version:neoforge:26.4") { game("26.4", "26.4.0.0-beta", 25); developmentWithGameTests("neo") }

    // The version targets run the distribution and do not contribute to the common API.
    val rootCommon = commonTargets.getByName("common")
    targets.filter { it.name.startsWith("version:") }.forEach { it.dependsOn.remove(rootCommon) }

    packaging(dev = false) {
        // A shared Java source can have different class bytes in each MC compilation.
        // Select the oldest runnable copy, including its nested classes, by source ownership.
        fun classFiles(vararg nodes: String): List<String> = nodes.flatMap { node ->
            val root = project.file("src/$node/main/java")
            project.fileTree(root).matching { include("**/*.java") }.files.flatMap { java ->
                val type = java.relativeTo(root).invariantSeparatorsPath.removeSuffix(".java")
                listOf("$type.class", "$type\$*.class")
            }
        }
        val commonClasses = classFiles("api", "core")
        val forgeClasses = classFiles("shared/forgelike", "shared/modlauncher")
        val neoClasses = classFiles("shared/neoforge")

        // All three outer parts are flat. Keep the real Fabric metadata (including the
        // language adapter and nested libraries) rather than adding a second fabric.mod.json.
        val fabricPart = container("fabricBundle", MinecraftModLoader.fabric) { embedTarget(fabricPlatform) }
        val forgePart = container("forgeBundle", MinecraftModLoader.forge) {
            embedTarget(forgePlatform)
            contents { manifest.attributes("FMLModType" to "GAMELIBRARY") }
        }
        val neoPart = container("neoforgeBundle", MinecraftModLoader.neoforge) {
            embedTarget(neoModLauncher)
            embedTarget(neoFancy) { exclude(commonClasses + forgeClasses + neoClasses) }
            embedTarget(neoEarly) { exclude(commonClasses + forgeClasses + neoClasses) }
            contents { manifest.attributes("FMLModType" to "GAMELIBRARY") }
        }
        finalJar {
            parts(fabricPart, forgePart, neoPart)
            files { part ->
                if (part != fabricPart) exclude(commonClasses)
                if (part == neoPart) exclude(forgeClasses)
            }
        }
    }
}

// Isolate selectors: NeoForge changed the reader from Path to String without changing its erased signature.
val jarJarTest = sourceSets.create("jarJarTest")
dependencies {
    add(jarJarTest.implementationConfigurationName, sourceSets["sharedForgelike"].output)
    add(jarJarTest.runtimeOnlyConfigurationName, "com.google.code.gson:gson:2.11.0")
}
val verifyJarJarSelection = tasks.register("verifyJarJarSelection") { group = "verification" }
mapOf(
    "Forge" to "net.minecraftforge:JarJarSelector:0.3.19",
    "NeoForge" to "net.neoforged:JarJarSelector:0.4.1",
    "Fancy" to "net.neoforged:JarJarSelector:0.5.0",
    "FancyLatest" to "net.neoforged:JarJarSelector:0.5.3",
).forEach { (platform, coordinate) ->
    val selector = configurations.detachedConfiguration(dependencies.create(coordinate))
    val verify = tasks.register<JavaExec>("verifyJarJarSelection$platform") {
        classpath(jarJarTest.runtimeClasspath, selector)
        mainClass.set("JarJarSelectionTest")
        args(platform)
    }
    verifyJarJarSelection.configure { dependsOn(verify) }
}
tasks.named("check") { dependsOn(verifyJarJarSelection) }

// Keep Gradle module metadata for the native target variants as well as the classifierless
// release. The standard merged-only publication deliberately has no Java component.
afterEvaluate {
    val release = tasks.named<Jar>("finalJar")
    configurations.named("apiElements") {
        outgoing.artifacts.clear()
        outgoing.artifact(release)
    }
    (components["java"] as AdhocComponentWithVariants).addVariantsFromConfiguration(configurations["runtimeElements"]) {
        if (configurationVariant.name in setOf("classes", "resources")) skip()
        mapToMavenScope("runtime")
    }
    publishing.publications.register<MavenPublication>("maven") {
        from(components["java"])
        artifact(tasks.named("finalSourcesJar")) { classifier = "sources" }
        pom {
            name.set(projectModId)
            description.set(cloche.metadata.description)
            url.set(sourceUrl)
            licenses { license { name.set(cloche.metadata.license) } }
            developers { developer { name.set(project.providers.gradleProperty("author")) } }
        }
    }
}

providers.gradleProperty("mavenCandidate").orNull?.let { destination ->
    publishing.repositories.maven {
        name = "candidate"
        url = uri(destination)
    }
}
