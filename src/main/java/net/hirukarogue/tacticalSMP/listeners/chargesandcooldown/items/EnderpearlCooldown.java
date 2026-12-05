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
import org.bukkit.event.entity.ProjectileLaunchEvent;

public class EnderpearlCooldown implements Listener {
    private final CooldownChargeManager manager;
    private final long cooldownMs;

    public EnderpearlCooldown(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        cooldownMs = config.getLong("item-cooldown.enderpearl-seconds", 10) * 1000L;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPearlThrow(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof EnderPearl enderPearl)) {
            return;
        }
        if (!(enderPearl.getShooter() instanceof Player player)) {
            return;
        }
        long nowMs = System.currentTimeMillis();

        manager.startSimpleCooldown(player.getUniqueId(), "item.enderpearl", Material.ENDER_PEARL, cooldownMs, nowMs);
        player.setCooldown(Material.ENDER_PEARL, CooldownChargeManager.msToTicks(cooldownMs));
    }
}
