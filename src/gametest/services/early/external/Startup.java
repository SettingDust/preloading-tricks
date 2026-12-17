package external;

import net.neoforged.neoforgespi.EarlyBootstrapper;
import net.neoforged.fml.loading.ProgramArgs;

public final class Startup implements EarlyBootstrapper {
    @Override
    public String name() { return "external-startup"; }

    @Override
    public void bootstrap(ProgramArgs args) {
        System.getProperties().merge("preloading.test.bootstrap", "1", (a, b) -> a + "+1");
    }
}
