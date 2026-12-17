package settingdust.preloading_tricks.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(NeoGameTests.MOD_ID)
public final class NeoGameTests {
    static final String MOD_ID = "preloading_tricks_test";

    public NeoGameTests(IEventBus bus) {
        var functions = DeferredRegister.create(Registries.TEST_FUNCTION, MOD_ID);
        functions.register("virtual_mod", () -> NeoGameTests::virtualMod);
        functions.register(bus);
    }

    private static void virtualMod(GameTestHelper test) {
        var count = System.getProperty("preloading.test.external");
        if (!"1".equals(count)) {
            throw new AssertionError("Expected one external locator call, got " + count);
        }
        var calls = System.getProperty("preloading.test.bootstrap");
        if (!"1".equals(calls)) {
            throw new AssertionError("Expected one external bootstrap call, got " + calls);
        }
        for (var key : new String[]{"files", "transform"}) {
            var value = System.getProperty("preloading.test." + key);
            if (!"1".equals(value)) throw new AssertionError("Expected one " + key + " match, got " + value);
        }
        // The adapter adds this virtual file through SETUP_MODS; ordinary TOML discovery cannot produce it.
        var file = ModList.get().getModFileById("preloading_tricks");
        test.assertTrue(file != null, "SETUP_MODS did not add preloading_tricks to NeoForge's mod list");
        test.assertTrue("Virtual mod by Preloading Tricks".equals(file.getLicense()),
                "Expected the file registered by the preloading callback, not a regular mod file");
        test.succeed();
    }
}
