package id.lintang.rpg.core.items;

import id.lintang.rpg.LintangRPGPlugin;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class RPGItemFactory {
    private final NamespacedKey idKey,gradeKey,levelKey,slotKey;
    public RPGItemFactory(LintangRPGPlugin plugin){idKey=new NamespacedKey(plugin,"item_id");gradeKey=new NamespacedKey(plugin,"grade");levelKey=new NamespacedKey(plugin,"item_level");slotKey=new NamespacedKey(plugin,"equipment_slot");}
    public ItemStack create(EquipmentDefinition d){Material m=Material.matchMaterial(d.material());if(m==null)throw new IllegalArgumentException("Unknown material: "+d.material());ItemStack item=new ItemStack(m);ItemMeta meta=item.getItemMeta();meta.setDisplayName(color(d.name()));List<String> lore=new ArrayList<>();lore.add(color("&7Grade: &f"+d.grade().displayName()));lore.add(color("&7Level: &f"+d.level()));for(var stat:d.stats().entrySet())lore.add(color("&7"+stat.getKey()+": &a"+stat.getValue()));lore.addAll(d.lore().stream().map(this::color).toList());if(!d.allowedClasses().isEmpty())lore.add(color("&7Class: &f"+String.join(", ",d.allowedClasses())));meta.setLore(lore);var pdc=meta.getPersistentDataContainer();pdc.set(idKey,PersistentDataType.STRING,d.id());pdc.set(gradeKey,PersistentDataType.STRING,d.grade().name());pdc.set(levelKey,PersistentDataType.INTEGER,d.level());pdc.set(slotKey,PersistentDataType.STRING,d.slot().name());item.setItemMeta(meta);return item;}
    public String itemId(ItemStack item){if(item==null||item.getType().isAir()||!item.hasItemMeta())return null;return item.getItemMeta().getPersistentDataContainer().get(idKey,PersistentDataType.STRING);}
    public boolean isRpgItem(ItemStack item){return itemId(item)!=null;}
    private String color(String s){return ChatColor.translateAlternateColorCodes('&',s);}
}
