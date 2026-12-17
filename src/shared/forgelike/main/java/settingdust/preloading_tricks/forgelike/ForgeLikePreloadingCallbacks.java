package settingdust.preloading_tricks.forgelike;

import settingdust.preloading_tricks.util.Event;

public interface ForgeLikePreloadingCallbacks {
    /**
     * Runs after preloading entrypoints have registered, before Forge-like mod locator discovery.
     * Only use the supplied manager during the callback.
     */
    Event<AddEarlyServices> ADD_EARLY_SERVICES = new Event<>(listeners ->
        manager -> {
            for (var listener : listeners) {
                listener.onAddEarlyServices(manager);
            }
        }
    );

    @FunctionalInterface
    interface AddEarlyServices {
        void onAddEarlyServices(EarlyServiceManager manager);
    }
}
