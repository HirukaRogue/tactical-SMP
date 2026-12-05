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

        if (matrix.length != 4 && matrix.length != 9) {
            return;
        }

        boolean matches = false;

        if (matrix.length == 9) {
            for (int i = 0; i <= 1; i++) {
                if (matches) {
                    break;
                }
                for (int j = 0; j <= 1; j++) {
                    if (matches) {
                        break;
                    }
                    if (i == 0) {
                        ItemStack s0 = matrix[0+j];
                        ItemStack s1 = matrix[1+j];
                        ItemStack s2 = matrix[3+j];
                        ItemStack s3 = matrix[4+j];

                        if (isEmpty(s0) || isEmpty(s1) || isEmpty(s2) || isEmpty(s3)) {
                            inventory.setResult(null);
                            continue;
                        }

                        matches = Tag.PLANKS.isTagged(s0.getType())
                                && Tag.PLANKS.isTagged(s1.getType())
                                && Tag.PLANKS.isTagged(s2.getType())
                                && s3.getType() == Material.REDSTONE;
                        continue;
                    }
                    ItemStack s0 = matrix[3+j];
                    ItemStack s1 = matrix[4+j];
                    ItemStack s2 = matrix[6+j];
                    ItemStack s3 = matrix[7+j];

                    if (isEmpty(s0) || isEmpty(s1) || isEmpty(s2) || isEmpty(s3)) {
                        inventory.setResult(null);
                        continue;
                    }

                    matches = Tag.PLANKS.isTagged(s0.getType())
                            && Tag.PLANKS.isTagged(s1.getType())
                            && Tag.PLANKS.isTagged(s2.getType())
                            && s3.getType() == Material.REDSTONE;
                }
            }
        } else {
            ItemStack s0 = matrix[0];
            ItemStack s1 = matrix[1];
            ItemStack s2 = matrix[2];
            ItemStack s3 = matrix[3];

            if (isEmpty(s0) || isEmpty(s1) || isEmpty(s2) || isEmpty(s3)) {
                inventory.setResult(null);
                return;
            }

            matches = Tag.PLANKS.isTagged(s0.getType())
                    && Tag.PLANKS.isTagged(s1.getType())
                    && Tag.PLANKS.isTagged(s2.getType())
                    && s3.getType() == Material.REDSTONE;
        }

        if (matches) {
            inventory.setResult(factory.createThrusterItem(1));
        } else {
            inventory.setResult(null);
        }
    }

    private boolean isEmpty(ItemStack item) {
        return item == null || item.getType() == Material.AIR;
    }
}
