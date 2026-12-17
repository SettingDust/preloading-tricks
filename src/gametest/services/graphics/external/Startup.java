package external;

import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;

public final class Startup implements GraphicsBootstrapper {
    @Override
    public String name() { return "external-startup"; }

    @Override
    public void bootstrap(String[] args) {
        System.getProperties().merge("preloading.test.bootstrap", "1", (a, b) -> a + "+1");
    }
}
