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

public class SweetBerryCharges implements Listener {
    private final CooldownChargeManager manager;

    private final long chargesCooldownMS;

    private final CooldownChargeManager.ChargeConfig sweeberryConfig;

    public SweetBerryCharges(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        int maxCharges = config.getInt("block-cooldown.sweet-berries.max-charges", 8);
        chargesCooldownMS = config.getInt("block-cooldown.sweet-berries.charge-cooldown-seconds", 9) * 1000L;

        sweeberryConfig = new CooldownChargeManager.ChargeConfig(Material.SWEET_BERRIES, maxCharges, chargesCooldownMS, 0);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();

        if (block.getType() != Material.SWEET_BERRY_BUSH) {
            return;
        }

        if (!Generics.useChargedResource(event.getPlayer(), Material.SWEET_BERRIES, "blocks.sweet-berries", manager, sweeberryConfig)) {
            event.setCancelled(true);
        }
    }
}
