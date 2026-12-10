package net.hirukarogue.tacticalSMP.listeners.potionstuff;

import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.hirukarogue.tacticalSMP.TacticalSMP;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;

public class PotionStack implements Listener {
    private final int drinkableMaxStack;
    private final int splashableMaxStack;
    private final int lingeringMaxStack;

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

    private int getLimitFor(Material type) {
        return switch (type) {
            case POTION -> drinkableMaxStack;
            case SPLASH_POTION -> splashableMaxStack;
            case LINGERING_POTION -> lingeringMaxStack;
            default -> -1;
        };
    }

    public void applyStackLimit(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) {
            return;
        }
        int targetLimit = getLimitFor(itemStack.getType());
        if (targetLimit < 1) {
            return;
        }

        int currentMaxStack = itemStack.getDataOrDefault(DataComponentTypes.MAX_STACK_SIZE, -1);

        if (currentMaxStack == targetLimit || currentMaxStack < 1) {
            return;
        }

        itemStack.setData(DataComponentTypes.MAX_STACK_SIZE, targetLimit);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        for (ItemStack item : event.getPlayer().getInventory().getContents()) {
            applyStackLimit(item);
        }
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        for (ItemStack item : event.getInventory().getContents()) {
            applyStackLimit(item);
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
