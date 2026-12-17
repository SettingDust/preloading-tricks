package external;

import cpw.mods.modlauncher.api.ITransformationService;
import cpw.mods.modlauncher.api.IEnvironment;
import java.util.List;
import java.util.Set;

public final class Startup implements ITransformationService {
    public Startup() { recordCall("construct"); }

    private static void recordCall(String stage) {
        System.getProperties().merge("preloading.test.transformation", stage, (a, b) -> a + "/" + b);
    }

    @Override
    public String name() { return "external-startup"; }

    @Override
    public void onLoad(IEnvironment env, Set<String> otherServices) {
        if (!otherServices.contains("Preloading Tricks")) throw new AssertionError(otherServices);
        recordCall("load");
    }

    @Override
    public void initialize(IEnvironment env) { recordCall("initialize"); }

    @Override
    public List transformers() {
        recordCall("transformers");
        return List.of();
    }
}
