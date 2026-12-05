package settingdust.preloading_tricks.neoforge;

import settingdust.preloading_tricks.util.ServiceLoaderUtil;

import java.io.IOException;
import java.net.URISyntaxException;

public final class NeoForgeBootstrap {
    private static boolean initialized;

    private NeoForgeBootstrap() {}

    public static synchronized void initialize() throws IOException, URISyntaxException {
        if (initialized) return;
        for (var adapter : ServiceLoaderUtil.findServices(NeoForgeAdapter.class, false)) {
            adapter.bootstrap(NeoForgeBootstrap.class);
        }
        initialized = true;
    }
}
