package settingdust.preloading_tricks.forgelike;

import java.nio.file.Path;

/** Accepts local service JARs during {@link ForgeLikePreloadingCallbacks#ADD_EARLY_SERVICES}. */
@FunctionalInterface
public interface EarlyServiceManager {
    /**
     * Adds a local JAR file for subsequent Forge-like SPI discovery.
     * Existing providers are not replayed. This does not load ordinary mods.
     */
    void add(Path path);
}
