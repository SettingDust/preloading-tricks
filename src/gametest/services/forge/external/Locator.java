package external;

import net.minecraftforge.fml.loading.moddiscovery.AbstractJarFileModLocator;

import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;

public final class Locator extends AbstractJarFileModLocator {
    @Override
    public Stream<Path> scanCandidates() {
        System.getProperties().merge("preloading.test.external", "1", (a, b) -> a + "+1");
        return Stream.empty();
    }

    @Override
    public String name() {
        return "external";
    }

    @Override
    public void initArguments(Map<String, ?> arguments) {}
}
