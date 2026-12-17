package settingdust.preloading_tricks.neoforge.modlauncher;

import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;
import settingdust.preloading_tricks.modlauncher.PreloadingTricksTransformationService;
import settingdust.preloading_tricks.modlauncher.module_injector.ModuleInjector;
import settingdust.preloading_tricks.util.LoaderPredicates;

public final class ModLauncherGraphicsBootstrapper implements GraphicsBootstrapper {
    @Override
    public String name() { return "Preloading Tricks (ModLauncher)"; }

    @Override
    public void bootstrap(String[] arguments) {
        if (!LoaderPredicates.NeoForgeModLauncher.test()) return;

        // FML is already iterating a snapshot of SERVICE providers, before opening the window.
        var added = PreloadingTricksTransformationService.initializeOnce();
        for (var provider : ModuleInjector.addedProviders(added, GraphicsBootstrapper.class)) {
            provider.get().bootstrap(arguments);
        }
    }
}
