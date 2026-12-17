package settingdust.preloading_tricks.forgelike.specified_forge_variant;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.jar.Manifest;

public enum ForgeVariants {
    LexForge, NeoForge;

    public boolean accepts(final Manifest manifest) {
        if (manifest == null) return true;
        var value = manifest.getMainAttributes().getValue(MANIFEST_KEY);
        if (value == null) return true;
        var variant = BY_NAME.get(value.toLowerCase(Locale.ROOT));
        return variant == null || variant == this;
    }

    public static final Map<String, ForgeVariants> BY_NAME = new HashMap<>();
    public static final String MANIFEST_KEY = "ForgeVariant";

    static {
        for (var variant : values()) {
            BY_NAME.put(variant.name().toLowerCase(Locale.ROOT), variant);
        }
    }
}
