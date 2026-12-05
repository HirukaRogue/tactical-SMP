package net.hirukarogue.tacticalSMP.listeners;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AttributeSwapping implements Listener {
    private final boolean allowAttributeSwapping;
    private final Map<UUID, Integer> lastSlotChangeTick = new HashMap<>();

    public AttributeSwapping(TacticalSMP plugin) {
        this.allowAttributeSwapping = plugin.getConfig().getBoolean("attribute-swapping.enabled", false);
    }

    private void recordSwap(Player player) {
        if (allowAttributeSwapping) {
            return;
        }
        lastSlotChangeTick.put(player.getUniqueId(), Bukkit.getCurrentTick());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSlotChange(PlayerItemHeldEvent event) {
        if (event.getPreviousSlot() != event.getNewSlot()) {
            recordSwap(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        if (allowAttributeSwapping) {
            return;
        }
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && event.getCause() != EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK) {
            return;
        }

        Integer lastSwap = lastSlotChangeTick.get(player.getUniqueId());
        if (lastSwap == null) {
            return;
        }

        int ticksSinceSwap = Bukkit.getCurrentTick() - lastSwap;
        if (ticksSinceSwap < 1) {
            event.setCancelled(true);
            player.resetCooldown();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastSlotChangeTick.remove(event.getPlayer().getUniqueId());
    }
}
