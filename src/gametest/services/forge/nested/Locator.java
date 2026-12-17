package nested;

import net.minecraftforge.fml.loading.moddiscovery.AbstractJarFileModLocator;

import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;

public final class Locator extends AbstractJarFileModLocator {
    @Override
    public Stream<Path> scanCandidates() {
        System.getProperties().merge("preloading.test.nested", "1", (a, b) -> a + "+1");
        return Stream.empty();
    }

    @Override
    public String name() {
        return "nested";
    }

    @Override
    public void initArguments(Map<String, ?> arguments) {}
}
