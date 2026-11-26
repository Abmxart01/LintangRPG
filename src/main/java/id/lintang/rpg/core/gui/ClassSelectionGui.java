package id.lintang.rpg.core.gui;

import id.lintang.rpg.core.character.ClassDefinition;
import id.lintang.rpg.core.character.ClassService;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** Small cross-client-compatible class preview/selection inventory using standard chest UI. */
public final class ClassSelectionGui implements Listener {
    private final ClassService classes;
    private final Map<UUID,String> selection = new HashMap<>();
    public ClassSelectionGui(ClassService classes) { this.classes=classes; }
    public void open(Player player) {
        int size=Math.min(54, Math.max(9, ((classes.all().size()+8)/9)*9));
        Inventory inventory=Bukkit.createInventory(null,size,ChatColor.DARK_PURPLE+"Choose your Class");
        int slot=0;
        for (ClassDefinition definition: classes.all()) {
            Material icon=switch(definition.id()) { case "knight" -> Material.IRON_SWORD; case "warrior" -> Material.IRON_AXE; case "assassin" -> Material.IRON_SWORD; case "mage" -> Material.BLAZE_ROD; case "archer" -> Material.BOW; case "healer" -> Material.GOLDEN_APPLE; case "berserker" -> Material.NETHERITE_AXE; default -> Material.EVOKER_SPAWN_EGG; };
            ItemStack item=new ItemStack(icon); ItemMeta meta=item.getItemMeta();
            meta.setDisplayName(color(definition.displayName()));
            java.util.List<String> lore=new java.util.ArrayList<>(); lore.add(color(definition.description())); lore.add(color("§7Style: "+definition.combatStyle()));
            lore.add("§7Innate STR/VIT/AGI/INT/PER: "+definition.innateStr()+"/"+definition.innateVit()+"/"+definition.innateAgi()+"/"+definition.innateInt()+"/"+definition.innatePer());
            lore.add("§7Skills: "+String.join(", ",definition.skillPreview())); lore.add("§eClick to select permanently"); meta.setLore(lore); item.setItemMeta(meta); inventory.setItem(slot++,item);
        }
        selection.put(player.getUniqueId(),"class-menu"); player.openInventory(inventory);
    }
    @EventHandler public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player) || !"class-menu".equals(selection.get(player.getUniqueId()))) return;
        event.setCancelled(true);
        if (event.getClickedInventory()!=event.getView().getTopInventory()) return;
        int slot=event.getRawSlot();
        if (slot<0 || slot>=classes.all().size()) return;
        ClassDefinition definition=classes.all().stream().skip(slot).findFirst().orElse(null);
        if (definition==null) return;
        player.closeInventory(); player.performCommand("lintangrpg class choose "+definition.id());
    }
    public void forget(Player player) { selection.remove(player.getUniqueId()); }
    private String color(String s) { return ChatColor.translateAlternateColorCodes('&',s); }
}
