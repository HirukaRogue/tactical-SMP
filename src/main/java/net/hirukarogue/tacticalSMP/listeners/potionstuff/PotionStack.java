package net.hirukarogue.tacticalSMP.listeners.potionstuff;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class PotionStack implements Listener {
    private int drinkableMaxStack = 16;
    private int splashableMaxStack = 8;
    private int lingeringMaxStack = 4;

    public PotionStack(TacticalSMP plugin) {
        FileConfiguration config = plugin.getConfig();
        this.drinkableMaxStack = clampStackSize(config.getInt("potion-stack.drinkable", 16));
        this.splashableMaxStack = clampStackSize(config.getInt("potion-stack.splashable", 8));
        this.lingeringMaxStack = clampStackSize(config.getInt("potion-stack.lingering", 8));
    }

    private int clampStackSize(int value) {
        if (value < 1) {
            return 1;
        }
        return Math.min(value, 99);
    }

    private boolean isPotion(ItemStack itemStack) {
        return itemStack.getType() == Material.POTION
                || itemStack.getType() == Material.SPLASH_POTION
                || itemStack.getType() == Material.LINGERING_POTION;
    }

    private void applyStackLimit(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir() || !isPotion(itemStack)) {
            return;
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            switch (itemStack.getType()) {
                case POTION:
                    if (meta.hasMaxStackSize() && meta.getMaxStackSize() == drinkableMaxStack) {
                        return;
                    }
                    meta.setMaxStackSize(drinkableMaxStack);
                    itemStack.setItemMeta(meta);
                    break;
                case SPLASH_POTION:
                    if (meta.hasMaxStackSize() && meta.getMaxStackSize() == splashableMaxStack) {
                        return;
                    }
                    meta.setMaxStackSize(splashableMaxStack);
                    itemStack.setItemMeta(meta);
                    break;
                case LINGERING_POTION:
                    if (meta.hasMaxStackSize() && meta.getMaxStackSize() == lingeringMaxStack) {
                        return;
                    }
                    meta.setMaxStackSize(lingeringMaxStack);
                    itemStack.setItemMeta(meta);
                    break;
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        for (ItemStack itemStack : event.getPlayer().getInventory().getContents()) {
            applyStackLimit(itemStack);
        }
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        for (ItemStack itemStack : event.getInventory().getContents()) {
            applyStackLimit(itemStack);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        applyStackLimit(event.getCurrentItem());
        applyStackLimit(event.getCursor());
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent event) {
        applyStackLimit(event.getItem().getItemStack());
    }
}
