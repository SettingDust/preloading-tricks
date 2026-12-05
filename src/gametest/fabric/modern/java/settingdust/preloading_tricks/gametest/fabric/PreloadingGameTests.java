package settingdust.preloading_tricks.gametest.fabric;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public final class PreloadingGameTests {
    @GameTest
    public void earlyLanguageAdapterCallback(GameTestHelper helper) {
        PreloadingProbe.assertLanguageAdapterCallback();
        helper.succeed();
    }
}
