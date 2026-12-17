import settingdust.preloading_tricks.forgelike.specified_forge_variant.JarJarVariantFilter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class JarJarSelectionTest {
    private static final String METADATA = "META-INF/jarjar/metadata.json";
    private static final String LOW = "0.3.7-beta.3";
    private static final String HIGH = "0.3.9";
    private final Map<String, byte[]> files = new HashMap<>();
    private final String platform;

    private JarJarSelectionTest(String platform) {
        this.platform = platform;
    }

    public static void main(String[] args) throws Exception {
        new JarJarSelectionTest(args[0]).run();
        System.out.println(args[0] + ": JarJar selection checks passed");
    }

    private void run() throws Exception {
        boolean forge = platform.equals("Forge");
        String compatible = forge ? "LexForge" : "NeoForge";
        String wrong = forge ? "NeoForge" : "LexForge";
        // Only HIGH satisfies both ranges. Removing the file but retaining its range cannot pass.
        files.put("a/" + METADATA, metadata(HIGH, "[0.3.9,)", "high.jar"));
        files.put("b/" + METADATA, metadata(LOW, "[0.3.7-beta.3,)", "low.jar"));
        files.put("a/high.jar", jar(wrong));
        files.put("b/low.jar", jar(compatible));
        expect(select(false), "a/high.jar");
        expect(select(true), "b/low.jar");

        files.put("a/high.jar/" + METADATA, metadata(HIGH, "[0.3.9,)", "child.jar"));
        files.put("a/high.jar/child.jar", jar(compatible));
        expect(select(true), "b/low.jar");
        files.remove("a/high.jar/" + METADATA);
        files.put("b/low.jar", jar(wrong));
        expect(select(true));
        for (String marker : new String[]{compatible, null, "Unknown"}) {
            files.put("a/high.jar", jar(marker));
            expect(select(true), "a/high.jar");
        }
        files.put("b/low.jar", jar(compatible));
        expect(select(true), "a/high.jar");
        files.put("a/high.jar", jar(wrong));
        files.put("a/" + METADATA, metadata(LOW, "[0.3.7-beta.3,)", "high.jar"));
        expect(select(true), "b/low.jar");

        files.put("a/high.jar", jar(compatible));
        files.put("a/" + METADATA, metadata(HIGH, "[0.3.9,)", "high.jar"));
        files.put("b/" + METADATA, metadata(LOW, "[0.3.7-beta.3,0.3.9)", "low.jar"));
        try {
            select(true);
            throw new AssertionError("Compatible constraints must still conflict");
        } catch (InvocationTargetException e) {
            if (!(e.getCause() instanceof Conflict)) throw e;
        }
        for (var original : List.of("not-json", "{\"jars\":[{}]}", "{ \"jars\": [] }")) {
            files.put("a/" + METADATA, original.getBytes(StandardCharsets.UTF_8));
            try (var in = filteredMetadata().orElseThrow()) {
                if (!Arrays.equals(files.get("a/" + METADATA), in.readAllBytes())) throw new AssertionError(original);
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private BiFunction<String, Object, Optional<InputStream>> filteredReader() {
        if (platform.equals("Forge")) {
            BiFunction<String, Path, Optional<InputStream>> reader = this::read;
            return (BiFunction) JarJarVariantFilter.forge(reader);
        }
        if (platform.equals("NeoForge")) {
            BiFunction<String, Path, Optional<InputStream>> reader = this::read;
            return (BiFunction) JarJarVariantFilter.neoForge(reader);
        }
        BiFunction<String, String, Optional<InputStream>> reader = this::read;
        return (BiFunction) JarJarVariantFilter.fancy(reader);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Optional<InputStream> filteredMetadata() {
        if (platform.equals("Forge")) {
            return ((BiFunction<String, Path, Optional<InputStream>>) (BiFunction) filteredReader())
                    .apply("a", Path.of(METADATA));
        }
        if (platform.equals("NeoForge")) {
            return ((BiFunction<String, Path, Optional<InputStream>>) (BiFunction) filteredReader())
                    .apply("a", Path.of(METADATA));
        }
        return ((BiFunction<String, String, Optional<InputStream>>) (BiFunction) filteredReader())
                .apply("a", METADATA);
    }


    private Optional<InputStream> read(String parent, Object path) {
        return Optional.ofNullable(files.get(key(parent, path))).map(ByteArrayInputStream::new);
    }

    private static String key(String parent, Object path) {
        return parent + "/" + path.toString().replace((char) 92, '/');
    }

    private static class Conflict extends RuntimeException {}

    private Object select(boolean filter) throws Exception {
        String namespace = platform.equals("Forge") ? "net.minecraftforge" : "net.neoforged";
        var select = Class.forName(namespace + ".jarjar.selection.JarSelector").getMethod("detectAndSelect",
                List.class, BiFunction.class, BiFunction.class, Function.class, Function.class);
        BiFunction<String, Object, Optional<InputStream>> raw = this::read;
        BiFunction<String, Path, Optional<InputStream>> paths = this::read;
        BiFunction<String, String, Optional<InputStream>> names = this::read;
        Object reader = !filter ? raw : switch (platform) {
            case "Forge" -> JarJarVariantFilter.forge(paths);
            case "NeoForge" -> JarJarVariantFilter.neoForge(paths);
            default -> JarJarVariantFilter.fancy(names);
        };
        BiFunction<String, Object, Optional<String>> producer = (parent, path) -> Optional.of(key(parent, path));
        Function<Object, Conflict> failure = ignored -> new Conflict();
        return select.invoke(null, List.of("a", "b"), reader, producer, Function.identity(), failure);
    }

    private static void expect(Object actual, String... paths) {
        if (!List.of(paths).equals(actual)) throw new AssertionError(List.of(paths) + " != " + actual);
    }

    private static byte[] metadata(String version, String range, String path) {
        return """
                {"jars":[{"identifier":{"group":"test","artifact":"lib"},
                "version":{"range":"%s","artifactVersion":"%s"},"path":"%s","isObfuscated":false}]}
                """.formatted(range, version, path).getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] jar(String variant) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(bytes)) {
            zip.putNextEntry(new ZipEntry("first.txt"));
            zip.write(42);
            if (variant != null) {
                zip.putNextEntry(new ZipEntry("META-INF/MANIFEST.MF"));
                zip.write(("Manifest-Version: 1.0\r\nForgeVariant: " + variant + "\r\n\r\n")
                        .getBytes(StandardCharsets.UTF_8));
            }
        }
        return bytes.toByteArray();
    }
}
