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

    public  ManequinRecipe(ManequimFactory factory) {
        this.factory = factory;
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        CraftingInventory inventory = event.getInventory();
        ItemStack[] matrix = inventory.getMatrix();

        if (matrix.length != 9) {
            return;
        }

        boolean matches = false;

        for (int i = 0; i < 3; i++) {
            if (matches) {
                break;
            }
            ItemStack s0 = matrix[0+i];
            ItemStack s1 = matrix[3+i];
            ItemStack s2 = matrix[6+i];

            if (isEmpty(s0) || isEmpty(s1) || isEmpty(s2)) {
                inventory.setResult(null);
                continue;
            }

            matches = s0.getType() == Material.REDSTONE
                    && s1.getType() == Material.ARMOR_STAND
                    && s2.getType() == Material.IRON_CHESTPLATE;

            if (matches) {
                inventory.setResult(factory.createManequinItem(1));
            } else {
                inventory.setResult(null);
            }
        }
    }

    private boolean isEmpty(ItemStack item) {
        return item == null || item.getType() == Material.AIR;
    }
}
