package net.hirukarogue.tacticalSMP.listeners.potionstuff;

import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.FoodComponent;

public class PotionQuickDrink implements Listener {
    @EventHandler
    public void onPotionDrinkStart(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.POTION) {
            return;
        }

        Consumable current = item.getData(DataComponentTypes.CONSUMABLE);
        if (current != null && current.consumeSeconds() <= 0.5f) {
            return;
        }

        Consumable.Builder builder = (current != null)
                ? current.toBuilder()
                : Consumable.consumable();

        Consumable updated = builder
                .consumeSeconds(0.5f)
                .build();

        item.setData(DataComponentTypes.CONSUMABLE, updated);
    }
}
