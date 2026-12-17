package external;

import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;

import java.util.Arrays;

public final class Graphics implements GraphicsBootstrapper {
    @Override
    public String name() { return "external-graphics"; }

    @Override
    public void bootstrap(String[] arguments) {
        var module = Graphics.class.getModule();
        if (!module.isNamed() || !module.getDescriptor().isAutomatic()
                || !module.canRead(ClassLoader.getSystemClassLoader().getUnnamedModule())) {
            throw new AssertionError("Expected an automatic SERVICE module that reads unnamed modules: " + module);
        }
        if (Arrays.stream(arguments).noneMatch(arg -> arg.startsWith("--launchTarget"))) {
            throw new AssertionError("Missing original launch arguments");
        }
        if (System.getProperty("preloading.test.transformation") != null) {
            throw new AssertionError("Graphics bootstrap ran after transformation service construction");
        }
        System.getProperties().merge("preloading.test.bootstrap", "1", (a, b) -> a + "+1");
    }
}
