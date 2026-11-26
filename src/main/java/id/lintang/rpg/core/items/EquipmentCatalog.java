package id.lintang.rpg.core.items;

import id.lintang.rpg.LintangRPGPlugin;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Locale;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class EquipmentCatalog {
    private final LintangRPGPlugin plugin;
    private final Map<String,EquipmentDefinition> items=new LinkedHashMap<>();
    public EquipmentCatalog(LintangRPGPlugin plugin){this.plugin=plugin;reload();}
    public void reload(){File file=new File(plugin.getDataFolder(),"modules/equipment.yml");if(!file.exists())plugin.saveResource("modules/equipment.yml",false);YamlConfiguration y=YamlConfiguration.loadConfiguration(file);items.clear();ConfigurationSection root=y.getConfigurationSection("items");if(root==null)return;for(String id:root.getKeys(false)){ConfigurationSection s=root.getConfigurationSection(id);if(s==null)continue;var grade=EquipmentGrade.parse(s.getString("grade","Common"));EquipmentSlot slot;try{slot=EquipmentSlot.valueOf(s.getString("slot","MAIN_HAND").toUpperCase(Locale.ROOT));}catch(IllegalArgumentException e){continue;}if(grade.isEmpty())continue;Map<String,Double> stats=new LinkedHashMap<>();ConfigurationSection ss=s.getConfigurationSection("stats");if(ss!=null)for(String key:ss.getKeys(false))stats.put(key,ss.getDouble(key));Set<String> classes=s.getStringList("classes").stream().map(c->c.toLowerCase(Locale.ROOT)).collect(Collectors.toUnmodifiableSet());items.put(id.toLowerCase(Locale.ROOT),new EquipmentDefinition(id.toLowerCase(Locale.ROOT),s.getString("name",id),s.getString("material","PAPER"),s.getInt("level",1),grade.get(),slot,classes,Map.copyOf(stats),s.getStringList("lore")));}}
    public Optional<EquipmentDefinition> find(String id){return Optional.ofNullable(items.get(id.toLowerCase(Locale.ROOT)));}
}
