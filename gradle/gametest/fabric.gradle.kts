// Only the four development targets compile or discover these test mod entrypoints.
val sourceSets = extensions.getByType<SourceSetContainer>()
val fabricFixtures = mapOf(
    "versionFabric201" to "legacy",
    "versionFabric211" to "legacy",
    "versionFabric261" to "modern",
    "versionFabric263" to "modern",
)
for ((target, family) in fabricFixtures) {
    val feature = target.replaceFirstChar { it.uppercase() }
    configurations.named("mod${feature}TestImplementation") {
        extendsFrom(configurations.getByName("mod${feature}Implementation"))
    }
    sourceSets.named("${target}Test") {
        java.srcDirs("src/gametest/fabric/common/java", "src/gametest/fabric/$family/java")
        resources.srcDir("src/gametest/fabric/common/resources")
        // Compile against the API, but let the real distribution supply it at runtime.
        compileClasspath += sourceSets.getByName("platformFabric").output
    }
}
