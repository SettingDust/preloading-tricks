package settingdust.preloading_tricks.gametest.fabric;

import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;

public final class PreloadingProbe implements PreloadingEntrypoint {
    private static int setupCalls;

    public PreloadingProbe() {
        PreloadingTricksCallbacks.SETUP_LANGUAGE_ADAPTER.register(() -> setupCalls++);
    }

    static void assertLanguageAdapterCallback() {
        if (setupCalls != 1) {
            throw new IllegalStateException("Expected one early SETUP_LANGUAGE_ADAPTER callback, got " + setupCalls);
        }
    }
}
