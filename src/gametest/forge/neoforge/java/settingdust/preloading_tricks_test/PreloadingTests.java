package settingdust.preloading_tricks_test;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("preloading_tricks_test")
@PrefixGameTestTemplate(false)
public final class PreloadingTests {
    @GameTest(template = "empty")
    public static void bootPluginReadsEmbeddedDependency(GameTestHelper test) {
        var calls = System.getProperty("preloading.test.bootstrap");
        if (!"1".equals(calls)) throw new AssertionError("Expected one graphics bootstrap, got " + calls);
        BootAssertions.check(test);
    }
}
