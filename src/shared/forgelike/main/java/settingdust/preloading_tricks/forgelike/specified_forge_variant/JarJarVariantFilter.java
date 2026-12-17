package settingdust.preloading_tricks.forgelike.specified_forge_variant;

import com.google.gson.JsonParser;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.jar.Manifest;
import java.util.zip.ZipInputStream;

/** Decorates only the metadata reader. JarJar still resolves versions and opens selected mods. */
public final class JarJarVariantFilter {
    private static final String METADATA = "META-INF/jarjar/metadata.json";
    private static final System.Logger LOGGER = System.getLogger(JarJarVariantFilter.class.getName());

    private JarJarVariantFilter() {}

    public static <T> BiFunction<T, Path, Optional<InputStream>> forge(BiFunction<T, Path, Optional<InputStream>> reader) {
        return wrap(reader, Path::of, ForgeVariants.LexForge);
    }

    public static <T> BiFunction<T, Path, Optional<InputStream>> neoForge(BiFunction<T, Path, Optional<InputStream>> reader) {
        return wrap(reader, Path::of, ForgeVariants.NeoForge);
    }

    public static <T> BiFunction<T, String, Optional<InputStream>> fancy(BiFunction<T, String, Optional<InputStream>> reader) {
        return wrap(reader, Function.identity(), ForgeVariants.NeoForge);
    }

    private static <T, P> BiFunction<T, P, Optional<InputStream>> wrap(
            BiFunction<T, P, Optional<InputStream>> reader, Function<String, P> path, ForgeVariants platform
    ) {
        var metadata = path.apply(METADATA);
        return (source, name) -> {
            var resource = reader.apply(source, name);
            if (!metadata.equals(name) || resource.isEmpty()) return resource;
            try (var stream = resource.get()) {
                var bytes = stream.readAllBytes();
                return Optional.of(new ByteArrayInputStream(filter(bytes, platform,
                        nested -> reader.apply(source, path.apply(nested)).orElse(null))));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        };
    }

    private static byte[] filter(byte[] bytes, ForgeVariants platform, Function<String, InputStream> open) {
        try {
            var root = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            var jars = root.getAsJsonArray("jars");
            if (jars == null) return bytes;
            boolean changed = false;
            for (var it = jars.iterator(); it.hasNext();) {
                var value = it.next().getAsJsonObject().get("path");
                if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) return bytes;
                var path = value.getAsString();
                if (incompatible(path, platform, open)) {
                    // Remove its range too, before JarJar records candidates or recurses.
                    it.remove();
                    changed = true;
                    LOGGER.log(System.Logger.Level.DEBUG, "Excluding {0} on {1}", path, platform);
                }
            }
            return changed ? root.toString().getBytes(StandardCharsets.UTF_8) : bytes;
        } catch (RuntimeException malformed) {
            // Let the native parser diagnose malformed metadata.
            return bytes;
        }
    }

    private static boolean incompatible(String path, ForgeVariants platform, Function<String, InputStream> open) {
        if (path.startsWith("/") || path.contains("\\") || path.contains(":") || path.contains("../")) return false;
        try (var stream = open.apply(path)) {
            if (stream == null) return false;
            try (var zip = new ZipInputStream(stream)) {
                // A manifest need not be first. Bound inflation while looking for it.
                int remaining = 16 * 1024 * 1024;
                var buffer = new byte[8192];
                for (int i = 0; i < 4096; i++) {
                    var entry = zip.getNextEntry();
                    if (entry == null) break;
                    if ("META-INF/MANIFEST.MF".equalsIgnoreCase(entry.getName())) {
                        var data = zip.readNBytes(1024 * 1024 + 1);
                        return data.length <= 1024 * 1024 && !platform.accepts(new Manifest(new ByteArrayInputStream(data)));
                    }
                    int count;
                    while ((count = zip.read(buffer)) != -1) {
                        remaining -= count;
                        if (remaining <= 0) return false;
                    }
                }
            }
        } catch (IOException | RuntimeException unreadable) {
            LOGGER.log(System.Logger.Level.DEBUG, "Cannot inspect " + path, unreadable);
        }
        return false;
    }
}
