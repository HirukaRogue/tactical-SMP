package net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.items;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.CooldownChargeManager;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;

public class TotemCooldown implements Listener {
    private final CooldownChargeManager manager;
    private final long cooldownMs;

    public TotemCooldown(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        cooldownMs = config.getLong("item-cooldown.totem-seconds", 45) * 1000L;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onResurrectCheck(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        long nowMs = System.currentTimeMillis();
        CooldownChargeManager.PlayerResourceState state =
                manager.getState(player.getUniqueId(), "item.totem", Material.TOTEM_OF_UNDYING, nowMs);

        if (state.intervalReadyAt > nowMs) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        long nowMs = System.currentTimeMillis();
        manager.startSimpleCooldown(player.getUniqueId(), "item.totem", Material.TOTEM_OF_UNDYING, cooldownMs, nowMs);
        player.setCooldown(Material.TOTEM_OF_UNDYING, CooldownChargeManager.msToTicks(cooldownMs));
    }
}
