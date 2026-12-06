package net.hirukarogue.tacticalSMP.listeners.recipes;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;

public class TippedArrowRevamp implements Listener {
    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        CraftingInventory inventory = event.getInventory();
        ItemStack[] matrix = inventory.getMatrix();

        if (matrix.length != 9) {
            return;
        }

        ItemStack centerItem = matrix[4];
        if (centerItem == null || centerItem.getType() != Material.POTION) {
            return;
        }

        for (int i = 0; i < 9; i++) {
            if (i == 4) continue;
            ItemStack slot = matrix[i];
            if (slot == null || slot.getType() != Material.ARROW) {
                return;
            }
        }

        if (!(centerItem.getItemMeta() instanceof PotionMeta potionMeta)) {
            return;
        }

        if (potionMeta.getBasePotionType() == null && !potionMeta.hasCustomEffects()) {
            inventory.setResult(null);
            return;
        }

        ItemStack result = new ItemStack(Material.TIPPED_ARROW, 8);
        if (result.getItemMeta() instanceof PotionMeta arrowMeta) {
            if (potionMeta.getBasePotionType() != null) {
                arrowMeta.setBasePotionType(potionMeta.getBasePotionType());
            }

            if (potionMeta.hasCustomEffects()) {
                potionMeta.getCustomEffects().forEach(effect ->
                        arrowMeta.addCustomEffect(effect, true)
                );
            }

            if (potionMeta.hasColor()) {
                arrowMeta.setColor(potionMeta.getColor());
            }

            result.setItemMeta(arrowMeta);
        }

        inventory.setResult(result);
    }
}
