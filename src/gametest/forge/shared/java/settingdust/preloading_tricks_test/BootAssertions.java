package settingdust.preloading_tricks_test;

import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.api.IModuleLayerManager;
import net.minecraft.gametest.framework.GameTestHelper;

final class BootAssertions {
    static void check(GameTestHelper test) {
        for (var name : new String[]{"external", "nested"}) {
            var count = System.getProperty("preloading.test." + name);
            if (!"1".equals(count)) {
                throw new AssertionError("Expected one " + name + " locator call, got " + count);
            }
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
