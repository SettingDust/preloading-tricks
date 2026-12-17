package external;

import net.neoforged.neoforgespi.locating.IDependencyLocator;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;

import java.util.List;

public final class DependencyProbe implements IDependencyLocator {
    @Override
    public void scanMods(List<IModFile> loaded, IDiscoveryPipeline pipeline) {
        var count = loaded.stream().filter(file -> file.getFileName().equals("external.jar")).count();
        System.getProperties().merge("preloading.test.files", Long.toString(count), (a, b) -> a + "+" + b);
    }
}
