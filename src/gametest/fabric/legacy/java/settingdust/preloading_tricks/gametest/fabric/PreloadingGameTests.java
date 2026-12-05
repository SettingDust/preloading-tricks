package settingdust.preloading_tricks.gametest.fabric;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public final class PreloadingGameTests {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void earlyLanguageAdapterCallback(GameTestHelper helper) {
        PreloadingProbe.assertLanguageAdapterCallback();
        helper.succeed();
    }
}
