val targetSources = extensions.getByType<SourceSetContainer>()

// The native test legacy classpath otherwise matches client, server and platform variants.
configurations.matching { it.name == "versionNeoforge211TestLegacyClasspath" }.configureEach {
    // The test compilation has its own legacy collector; include the main run's distribution.
    extendsFrom(configurations.getByName("versionNeoforge211LegacyClasspath"))
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category::class.java, Category.LIBRARY))
        attribute(Attribute.of("net.neoforged.distribution", String::class.java), "server")
    }
}

// Only the staged fixture supplies test mod metadata. The native run also sees
// the empty development compilation on its process classpath.
tasks.named<JavaExec>("runVersionNeoforge211Test") {
    val metadata = layout.buildDirectory.dir("generated/metadata/versionNeoforge211")
    doFirst { setClasspath(classpath.filter { !it.startsWith(metadata.get().asFile) }) }
}

// Forge 47 userdev also looks up loose templates under the GameTest working directory.
val forgeGameTestStructure = tasks.register<Copy>("stageForgeGameTestStructure") {
    from("src/gametest/forge/forge/empty.snbt")
    into(layout.buildDirectory.dir("gametest/versionForge201/gameteststructures"))
}
tasks.named("runVersionForge201Test") { dependsOn(forgeGameTestStructure) }

for ((feature, loader, javaRelease) in listOf(
    Triple("versionForge201", "forge", 17),
    Triple("versionNeoforge211", "neoforge", 21),
)) {
    val sources = targetSources.named(feature)
    val fixtureRoot = layout.projectDirectory.dir("src/gametest/forge")
    val compile = tasks.register<JavaCompile>("compile${feature.replaceFirstChar { it.uppercase() }}GameTestFixture") {
        source(fixtureRoot.dir("shared/java"), fixtureRoot.dir("$loader/java"))
        classpath = sources.get().compileClasspath
        destinationDirectory.set(layout.buildDirectory.dir("gametest-classes/$feature"))
        options.release.set(javaRelease)
    }
    tasks.register<Jar>("${feature}GameTestFixtureJar") {
        from(compile.flatMap { it.destinationDirectory })
        from(fixtureRoot.dir("$loader/resources"))
        from(fixtureRoot.file("empty.nbt")) {
            val structures = if (loader == "forge") "structures" else "structure"
            into("data/preloading_tricks_test/$structures")
        }
        archiveFileName.set("preloading-tricks-test-$feature.jar")
        destinationDirectory.set(layout.buildDirectory.dir("gametest-fixtures"))
    }
}
