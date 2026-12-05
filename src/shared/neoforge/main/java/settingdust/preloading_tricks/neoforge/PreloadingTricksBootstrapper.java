package settingdust.preloading_tricks.neoforge;

import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;
import java.io.IOException;
import java.net.URISyntaxException;

public final class PreloadingTricksBootstrapper implements GraphicsBootstrapper {
    public PreloadingTricksBootstrapper() throws URISyntaxException, IOException {
        bootstrap();
    }

    public void bootstrap() throws URISyntaxException, IOException {
        NeoForgeBootstrap.initialize();
    }

    @Override
    public String name() {
        return "Preloading Tricks";
    }

    @Override
    public void bootstrap(final String[] arguments) {
    }
}
