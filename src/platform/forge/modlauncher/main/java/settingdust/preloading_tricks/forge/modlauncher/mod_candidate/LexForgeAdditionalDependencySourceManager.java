package settingdust.preloading_tricks.forge.modlauncher.mod_candidate;

import cpw.mods.jarhandling.SecureJar;
import cpw.mods.jarhandling.impl.SimpleJarMetadata;
import net.minecraftforge.fml.loading.moddiscovery.ModFile;
import settingdust.preloading_tricks.api.modlauncher.AdditionalDependencySourceManager;
import settingdust.preloading_tricks.forge.modlauncher.virtual_mod.VirtualModFile;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class LexForgeAdditionalDependencySourceManager implements AdditionalDependencySourceManager {
    public static final List<ModFile> additionalDependencySources = new ArrayList<>();

    @Override
    public void add(final Path path, final String name) {
        var jar = SecureJar.from(source ->
                new SimpleJarMetadata(name, null, source.getPackages(), source.getProviders()), path);
        additionalDependencySources.add(new VirtualModFile(name, jar));
    }

    @Override
    public void addAll(final Collection<Path> paths, final String name) {
        for (final var path : paths) {
            add(path, name);
        }
    }
}
