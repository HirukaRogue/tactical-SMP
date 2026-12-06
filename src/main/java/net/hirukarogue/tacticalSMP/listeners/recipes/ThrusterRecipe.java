package net.hirukarogue.tacticalSMP.listeners.recipes;

import net.hirukarogue.tacticalSMP.datacontainer.ThrusterFactory;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

public class ThrusterRecipe implements Listener {
    private final ThrusterFactory factory;

    public ThrusterRecipe(ThrusterFactory factory) {
        this.factory = factory;
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        CraftingInventory inventory = event.getInventory();
        ItemStack[] matrix = inventory.getMatrix();

        boolean matches = false;

        if (matrix.length == 4) {
            matches = matchesPattern(matrix[0], matrix[1], matrix[2], matrix[3]);
        } else if (matrix.length == 9) {
            int[][] subGrids = {
                    {0, 1, 3, 4},
                    {1, 2, 4, 5},
                    {3, 4, 6, 7},
                    {4, 5, 7, 8}
            };

            for (int[] grid : subGrids) {
                if (matchesPattern(matrix[grid[0]], matrix[grid[1]], matrix[grid[2]], matrix[grid[3]])
                        && areOtherSlotsEmpty(matrix, grid)) {
                    matches = true;
                    break;
                }
            }
        } else {
            return;
        }

        if (matches) {
            inventory.setResult(factory.createThrusterItem(1));
        } else {
            inventory.setResult(null);
        }
    }

    private boolean matchesPattern(ItemStack topLeft, ItemStack topRight, ItemStack bottomLeft, ItemStack bottomRight) {
        if (isEmpty(topLeft) || isEmpty(topRight) || isEmpty(bottomLeft) || isEmpty(bottomRight)) {
            return false;
        }

        return Tag.PLANKS.isTagged(topLeft.getType())
                && Tag.PLANKS.isTagged(topRight.getType())
                && Tag.PLANKS.isTagged(bottomLeft.getType())
                && bottomRight.getType() == Material.REDSTONE;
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
