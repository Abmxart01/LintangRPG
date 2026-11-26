package id.lintang.rpg.core.character;

import id.lintang.rpg.LintangRPGPlugin;
import java.io.File;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

/** Loads class presentation and innate bonuses from modules/classes.yml. */
public final class ClassService {
    private final LintangRPGPlugin plugin;
    private final Map<String, ClassDefinition> definitions = new LinkedHashMap<>();
    public ClassService(LintangRPGPlugin plugin) { this.plugin = plugin; reload(); }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "modules/classes.yml");
        if (!file.exists()) plugin.saveResource("modules/classes.yml", false);
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        definitions.clear();
        ConfigurationSection classes = yaml.getConfigurationSection("classes");
        if (classes == null) return;
        for (String id : classes.getKeys(false)) {
            ConfigurationSection section = classes.getConfigurationSection(id);
            if (section == null) continue;
            definitions.put(id.toLowerCase(Locale.ROOT), new ClassDefinition(id.toLowerCase(Locale.ROOT), section.getString("name", id), section.getString("description", ""), section.getString("combat-style", ""), section.getInt("innate.str"), section.getInt("innate.vit"), section.getInt("innate.agi"), section.getInt("innate.int"), section.getInt("innate.per"), section.getStringList("skill-preview"), section.getString("evolution-one", ""), section.getString("evolution-two", "")));
        }
    }
    public Collection<ClassDefinition> all() { return java.util.List.copyOf(definitions.values()); }
    public Optional<ClassDefinition> find(String id) { return Optional.ofNullable(definitions.get(id.toLowerCase(Locale.ROOT))); }
}
