package settingdust.preloading_tricks_test;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("preloading_tricks_test")
@PrefixGameTestTemplate(false)
public final class PreloadingTests {
    @GameTest(template = "empty")
    public static void bootPluginReadsEmbeddedDependency(GameTestHelper test) {
        BootAssertions.check(test);
    }
}
