package settingdust.preloading_tricks.forgelike;

import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.jar.JarFile;

public final class EarlyServiceJars {
    private EarlyServiceJars() {}

    public static List<Path> collect() {
        var jars = new LinkedHashMap<URI, Path>();
        PreloadingTricksCallbacks.ADD_EARLY_SERVICES.getInvoker().onAddEarlyServices(path -> {
            try {
                var source = path.toRealPath();
                jars.computeIfAbsent(source.toUri(), ignored -> prepare(source));
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot resolve early service JAR " + path, e);
            }
        });
        return List.copyOf(jars.values());
    }

    private static Path prepare(Path source) {
        try {
            if (!Files.isRegularFile(source)) {
                throw new IllegalArgumentException("Expected an early service JAR: " + source);
            }
            var jar = source;
            if (source.getFileSystem() != FileSystems.getDefault()) {
                // Preserve the filename: automatic module names can be derived from it.
                jar = UcpClassLoaderInjector.cacheNestedJar(source, source.getFileName().toString(), () -> {
                    try {
                        return Files.newInputStream(source);
                    } catch (IOException e) {
                        throw new UncheckedIOException("Cannot read nested service JAR " + source, e);
                    }
                }).toAbsolutePath();
            }
            try (var ignored = new JarFile(jar.toFile())) {
                return jar;
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot open early service JAR " + source, e);
        }
    }
}
