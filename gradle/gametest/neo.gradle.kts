import org.gradle.api.tasks.SourceSetContainer
import org.gradle.jvm.tasks.Jar

val sets = extensions.getByType<SourceSetContainer>()
listOf("versionNeoforge261", "versionNeoforge263").forEach { feature ->
    // The test mod is loaded only from its staged jar, which provides its own metadata.
    tasks.named("generate${feature.replaceFirstChar(Char::uppercase)}TestModsToml") { enabled = false }
    val compileFixture = tasks.register<JavaCompile>("compile${feature.replaceFirstChar(Char::uppercase)}GameTestFixture") {
        source("src/gametest/neo/java")
        classpath = sets.getByName("${feature}Test").compileClasspath
        options.release.set(25)
        destinationDirectory.set(layout.buildDirectory.dir("gametest-fixtures/$feature/classes"))
    }
    tasks.register<Jar>("${feature}GameTestFixtureJar") {
        archiveFileName.set("preloading-tricks-gametest.jar")
        destinationDirectory.set(layout.buildDirectory.dir("gametest-fixtures/$feature"))
        from(compileFixture.flatMap { it.destinationDirectory })
        from("src/gametest/neo/resources")
    }
}
