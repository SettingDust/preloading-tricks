package settingdust.preloading_tricks_test;

import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.api.IModuleLayerManager;
import net.minecraft.gametest.framework.GameTestHelper;

final class BootAssertions {
    static void check(GameTestHelper test) {
        var count = System.getProperty("preloading.test.external");
        if (!"1".equals(count)) {
            throw new AssertionError("Expected one external locator call, got " + count);
        }
        var calls = System.getProperty("preloading.test.transformation");
        if (!"construct/load/initialize/transformers".equals(calls)) {
            throw new AssertionError("Unexpected external transformation lifecycle: " + calls);
        }
        var launcher = Launcher.INSTANCE;
        var plugin = launcher.environment().findLaunchPlugin("class_transform").orElseThrow(
            () -> new AssertionError("Preloading Tricks did not register its class transform plugin"));
        var layers = launcher.findLayerManager().orElseThrow();
        var boot = layers.getLayer(IModuleLayerManager.Layer.BOOT).orElseThrow();
        var reflect = boot.findModule("Reflect").orElseThrow(
            () -> new AssertionError("Embedded Reflect dependency missing from BOOT"));
        if (!plugin.getClass().getModule().canRead(reflect)) {
            throw new AssertionError("Class transform plugin cannot read Reflect from BOOT");
        }
        test.succeed();
    }
}
