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

public class TNTCharges implements Listener {
    private final CooldownChargeManager manager;

    private final long chargesCooldownMS;

    private final CooldownChargeManager.ChargeConfig tntConfig;

    public TNTCharges(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        int maxCharges = config.getInt("block-cooldown.tnt.max-charges", 4);
        chargesCooldownMS = config.getInt("block-cooldown.tnt.charge-cooldown-seconds", 10) * 1000L;

        tntConfig = new CooldownChargeManager.ChargeConfig(Material.TNT, maxCharges, chargesCooldownMS, 0);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();

        if (block.getType() != Material.TNT) {
            return;
        }

        if (!Generics.useChargedResource(event.getPlayer(), Material.TNT, "blocks.tnt", manager, tntConfig)) {
            event.setCancelled(true);
        }
    }
}
