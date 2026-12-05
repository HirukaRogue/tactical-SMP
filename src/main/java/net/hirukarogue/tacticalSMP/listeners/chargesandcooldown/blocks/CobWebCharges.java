package net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.blocks;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.CooldownChargeManager;
import net.hirukarogue.tacticalSMP.miscelaneous.Generics;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

public class CobWebCharges implements Listener {
    private final CooldownChargeManager manager;

    private final long chargesCooldownMS;

    private final CooldownChargeManager.ChargeConfig cobwebConfig;

    public CobWebCharges(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        int maxCharges = config.getInt("block-cooldown.cobweb.max-charges", 4);
        chargesCooldownMS = config.getInt("block-cooldown.cobweb.charge-cooldown-seconds", 9) * 1000L;

        cobwebConfig = new CooldownChargeManager.ChargeConfig(Material.COBWEB, maxCharges, chargesCooldownMS, 0);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();

        if (block.getType() != Material.COBWEB) {
            return;
        }

        if (!Generics.useChargedResource(event.getPlayer(), Material.COBWEB, "blocks.cobweb", manager, cobwebConfig)) {
            event.setCancelled(true);
        }
    }
}
