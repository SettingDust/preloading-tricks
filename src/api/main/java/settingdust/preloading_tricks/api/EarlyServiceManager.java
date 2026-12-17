package settingdust.preloading_tricks.api;

import java.nio.file.Path;

/** Accepts service JARs during {@link PreloadingTricksCallbacks#ADD_EARLY_SERVICES}. */
@FunctionalInterface
public interface EarlyServiceManager {
    /**
     * Adds a regular JAR or a JAR entry in an open archive for subsequent Forge-like SPI discovery.
     * Nested entries are copied before this method returns, so the caller may then close the archive.
     * Does not replay bootstrap services or load ordinary mods.
     */
    void add(Path path);
}
