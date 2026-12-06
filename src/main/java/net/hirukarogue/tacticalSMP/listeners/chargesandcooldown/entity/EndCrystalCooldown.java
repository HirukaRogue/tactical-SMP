package net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.entity;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.CooldownChargeManager;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPlaceEvent;

public class EndCrystalCooldown implements Listener {
    private final CooldownChargeManager manager;
    private final long cooldownMs;

    public EndCrystalCooldown(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        cooldownMs = config.getLong("entity-cooldown.end-crystal-seconds", 20) * 1000L;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof EnderCrystal)) {
            return;
        }

        Player player = event.getPlayer();
        long nowMS = System.currentTimeMillis();

        manager.startSimpleCooldown(player.getUniqueId(), "entity.end_crystal", Material.END_CRYSTAL, cooldownMs, nowMS);
        player.setCooldown(Material.END_CRYSTAL, CooldownChargeManager.msToTicks(cooldownMs));
    }
}
