package net.hirukarogue.tacticalSMP.listeners.recipes;

import net.hirukarogue.tacticalSMP.datacontainer.ManequimFactory;
import net.hirukarogue.tacticalSMP.datacontainer.ThrusterFactory;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

public class ManequinRecipe implements Listener {
    private final ManequimFactory factory;

    public ManequinRecipe(ManequimFactory factory) {
        this.factory = factory;
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        CraftingInventory inventory = event.getInventory();
        ItemStack[] matrix = inventory.getMatrix();

        if (matrix.length != 9) {
            return;
        }

        int[][] columns = {
                {0, 3, 6},
                {1, 4, 7},
                {2, 5, 8}
        };

        for (int[] col : columns) {
            ItemStack top = matrix[col[0]];
            ItemStack mid = matrix[col[1]];
            ItemStack bot = matrix[col[2]];

            if (!isEmpty(top) && top.getType() == Material.REDSTONE
                    && !isEmpty(mid) && mid.getType() == Material.ARMOR_STAND
                    && !isEmpty(bot) && bot.getType() == Material.IRON_CHESTPLATE
                    && areOtherSlotsEmpty(matrix, col)) {
                inventory.setResult(factory.createManequinItem(1));
                return;
            }
        }
    }

    private boolean areOtherSlotsEmpty(ItemStack[] matrix, int[] usedIndices) {
        for (int i = 0; i < matrix.length; i++) {
            boolean isUsed = false;
            for (int idx : usedIndices) {
                if (i == idx) {
                    isUsed = true;
                    break;
                }
            }
            if (!isUsed && !isEmpty(matrix[i])) {
                return false;
            }
        }
        return true;
    }

    private boolean isEmpty(ItemStack item) {
        return item == null || item.getType() == Material.AIR;
    }
}
