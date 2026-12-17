package settingdust.preloading_tricks.forgelike;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class PreloadingVersion {
    public static final String VERSION = readVersion();

    private PreloadingVersion() {}

    private static String readVersion() {
        try (var stream = PreloadingVersion.class.getResourceAsStream("/preloading_tricks.version")) {
            if (stream == null) throw new IllegalStateException("Missing Preloading Tricks build version");
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8).strip();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
