package settingdust.preloading_tricks.forgelike;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.jar.JarFile;

public final class EarlyServiceJars {
    private EarlyServiceJars() {}

    public static List<Path> collect() {
        var jars = new LinkedHashSet<Path>();
        ForgeLikePreloadingCallbacks.ADD_EARLY_SERVICES.getInvoker().onAddEarlyServices(path -> {
            if (path.getFileSystem() != FileSystems.getDefault()) {
                throw new IllegalArgumentException("Expected a local early service JAR: " + path);
            }
            try {
                var source = path.toRealPath();
                if (jars.add(source)) validate(source);
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot resolve early service JAR " + path, e);
            }
        });
        return List.copyOf(jars);
    }

    private static void validate(Path source) {
        if (!Files.isRegularFile(source)) {
            throw new IllegalArgumentException("Expected an early service JAR: " + source);
        }
        try (var ignored = new JarFile(source.toFile())) {
            // Validate the archive before handing any paths to the loader.
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot open early service JAR " + source, e);
        }
    }
}
