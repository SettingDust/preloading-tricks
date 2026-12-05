package settingdust.preloading_tricks.neoforge.fancy_mod_loader;

import net.neoforged.fml.loading.ProgramArgs;
import net.neoforged.neoforgespi.EarlyBootstrapper;
import settingdust.preloading_tricks.neoforge.NeoForgeBootstrap;

import java.io.IOException;
import java.net.URISyntaxException;

public final class PreloadingEarlyBootstrapper implements EarlyBootstrapper {
    @Override
    public String name() {
        return "Preloading Tricks";
    }

    @Override
    public void bootstrap(ProgramArgs arguments) {
        try {
            NeoForgeBootstrap.initialize();
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("Failed to bootstrap Preloading Tricks", e);
        }
    }
}
