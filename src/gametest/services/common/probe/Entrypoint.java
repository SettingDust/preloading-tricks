package probe;

import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;

public final class Entrypoint implements PreloadingEntrypoint {
    public Entrypoint() {
        PreloadingTricksCallbacks.ADD_EARLY_SERVICES.register(services -> {
            services.add(Path.of("external.jar"));
            services.add(Path.of(".", "external.jar"));
            try (var archive = FileSystems.newFileSystem(Path.of("mods", "service-probe.jar"))) {
                services.add(archive.getPath("/nested.jar"));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
