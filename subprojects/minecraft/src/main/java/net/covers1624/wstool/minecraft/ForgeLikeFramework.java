package net.covers1624.wstool.minecraft;

import net.covers1624.quack.collection.FastStream;
import net.covers1624.wstool.api.extension.FrameworkType;
import net.covers1624.wstool.api.workspace.SourceSet;
import org.tomlj.Toml;
import org.tomlj.TomlTable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.Manifest;

/**
 * Created by covers1624 on 7/4/25.
 */
public interface ForgeLikeFramework extends FrameworkType {

    default List<String> getModuleIds(SourceSet ss) {
        return FastStream.of(ss.sourcePaths().getOrDefault("resources", List.of()))
                .flatMap(ForgeLikeFramework::getModuleIds)
                .toList();
    }

    private static List<String> getModuleIds(Path folder) {
        var modsTomlIds = parseModsToml(folder);
        if (!modsTomlIds.isEmpty()) return modsTomlIds;

        var automaticModuleName = parseAtomaticModuleName(folder);
        if (!automaticModuleName.isEmpty()) return automaticModuleName;

        // No fallback, Neo/Forge doesn't know how to load this.
        return List.of();
    }

    private static List<String> parseModsToml(Path folder) {
        Path modsToml = folder.resolve("META-INF/mods.toml");
        if (Files.notExists(modsToml)) {
            modsToml = folder.resolve("META-INF/neoforge.mods.toml");
        }
        if (Files.notExists(modsToml)) return List.of();

        try {
            var toml = Toml.parse(modsToml);
            return FastStream.of(toml.getArray("mods").toList())
                    .map(e -> ((TomlTable) e))
                    .map(e -> e.getString("modId"))
                    .toList();
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read mods.toml file.");
        }
    }

    private static List<String> parseAtomaticModuleName(Path folder) {
        var manifestFile = folder.resolve("META-INF/MANIFEST.MF");
        if (Files.notExists(manifestFile)) return List.of();

        Manifest manifest;
        try (var is = Files.newInputStream(manifestFile)) {
            manifest = new Manifest(is);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to parse MANIFEST.MF");
        }

        var mainAttr = manifest.getMainAttributes();
        if (mainAttr == null) return List.of();

        var moduleName = mainAttr.getValue("Automatic-Module-Name");
        if (moduleName == null) return List.of();

        return List.of(moduleName);
    }
}
