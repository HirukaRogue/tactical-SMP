package net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.entity;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.CooldownChargeManager;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPlaceEvent;

public class MinecartCooldown implements Listener {
    private final CooldownChargeManager manager;
    private final long cooldownMs;

    public MinecartCooldown(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        cooldownMs = config.getLong("entity-cooldown.minecart-seconds", 15) * 1000L;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof Minecart minecart)) {
            return;
        }
        if ((minecart.getType() != EntityType.TNT_MINECART)) {
            return;
        }

        Player player = event.getPlayer();
        long nowMS = System.currentTimeMillis();

        manager.startSimpleCooldown(player.getUniqueId(), "entity.minecart_tnt", Material.TNT_MINECART, cooldownMs, nowMS);
        player.setCooldown(Material.TNT_MINECART, CooldownChargeManager.msToTicks(cooldownMs));
    }
}
