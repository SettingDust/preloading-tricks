package probe;

import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.forgelike.ForgeLikePreloadingCallbacks;

import java.nio.file.Path;

public final class Entrypoint implements PreloadingEntrypoint {
    public Entrypoint() {
        ForgeLikePreloadingCallbacks.ADD_EARLY_SERVICES.register(services -> {
            services.add(Path.of("external.jar"));
            services.add(Path.of(".", "external.jar"));
        });
    }
}
