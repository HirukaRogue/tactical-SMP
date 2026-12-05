package net.hirukarogue.tacticalSMP.datacontainer;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.List;

public class ManequimFactory {
    private final NamespacedKey manequinKey;
    private final NamespacedKey hpKey;
    private final NamespacedKey isManequimKey;

    public ManequimFactory(Plugin plugin) {
        this.hpKey = new NamespacedKey(plugin, "manequin_hp");
        this.isManequimKey = new NamespacedKey(plugin, "is_manequin");
        this.manequinKey = new NamespacedKey(plugin, "is_manequin");
    }

    public ArmorStand spawn(Location loc) {
        if (loc.getWorld() == null) return null;

        ArmorStand stand = (ArmorStand) loc.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);
        stand.setVisible(true);
        stand.setArms(true);
        stand.setBasePlate(true);
        stand.setMarker(false); // Mantém a hitbox ativa
        stand.setCustomNameVisible(true);
        stand.setCustomName("§c❤ 18.0 / 18.0");

        PersistentDataContainer pdc = stand.getPersistentDataContainer();
        pdc.set(isManequimKey, PersistentDataType.BYTE, (byte) 1);
        pdc.set(hpKey, PersistentDataType.DOUBLE, 18.0);

        return stand;
    }

    public boolean isManequinItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        Byte val = item.getItemMeta().getPersistentDataContainer()
                .get(manequinKey, PersistentDataType.BYTE);
        return val != null && val == (byte) 1;
    }

    public ItemStack createManequinItem(int amount) {
        ItemStack item = new ItemStack(Material.ARMOR_STAND, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§bManequin");
            meta.setLore(List.of(
                    "§7Even more durable than traditional armor stands"
            ));
            meta.getPersistentDataContainer().set(manequinKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public NamespacedKey getHpKey() {
        return hpKey;
    }

    public NamespacedKey getIsManequimKey() {
        return isManequimKey;
    }
}