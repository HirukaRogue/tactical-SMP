package net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.blocks;

import io.papermc.paper.event.player.PlayerBedFailEnterEvent;
import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.CooldownChargeManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.RespawnAnchor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BedAndAnchorCooldown implements Listener {
    private record RecentTrigger(UUID playerId, long timestampMs) {}

    private final CooldownChargeManager manager;
    private final long cooldownMs;

    private final Map<Location, RecentTrigger> pendingTriggers = new HashMap<>();

    public BedAndAnchorCooldown(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        cooldownMs = config.getLong("block-cooldown.bed-and-anchor-seconds", 18) * 1000L;
    }

    private Location normalizeKey(Location loc) {
        return new Location(loc.getWorld(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
    }

    private void recordTrigger(Location rawLoc, Player player) {
        pendingTriggers.put(normalizeKey(rawLoc), new RecentTrigger(player.getUniqueId(), System.currentTimeMillis()));
    }

    private boolean isBedExplosionEnvironment(World world) {
        return world.getEnvironment() != World.Environment.NORMAL;
    }

    private boolean isAnchorExplosionEnvironment(World world) {
        return world.getEnvironment() != World.Environment.NETHER;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBedFailEnter(PlayerBedFailEnterEvent event) {
        if (!event.getWillExplode()) {
            return;
        }
        recordTrigger(event.getBed().getLocation(), event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }

        Block clicked = event.getClickedBlock();
        Material type = clicked.getType();
        World world = clicked.getWorld();

        if (Tag.BEDS.isTagged(type) && isBedExplosionEnvironment(world)) {
            recordTrigger(clicked.getLocation(), event.getPlayer());
            return;
        }

        if (type == Material.RESPAWN_ANCHOR && isAnchorExplosionEnvironment(world)) {
            if (clicked.getBlockData() instanceof RespawnAnchor anchor && anchor.getCharges() > 0) {
                // Evita registrar caso o jogador esteja recarregando com glowstone
                if (event.getItem() == null || event.getItem().getType() != Material.GLOWSTONE) {
                    recordTrigger(clicked.getLocation(), event.getPlayer());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExplosion(BlockExplodeEvent event) {
        Material explodedType = event.getExplodedBlockState().getType();
        if (!Tag.BEDS.isTagged(explodedType) && explodedType != Material.RESPAWN_ANCHOR) {
            return;
        }

        Location key = normalizeKey(event.getBlock().getLocation());
        RecentTrigger trigger = pendingTriggers.remove(key);
        if (trigger == null) {
            return;
        }

        Player player = Bukkit.getPlayer(trigger.playerId());
        long nowMS = System.currentTimeMillis();

        if (player == null) {
            return;
        }
        if (nowMS - trigger.timestampMs() > 2000L) {
            return;
        }

        manager.startSimpleCooldown(player.getUniqueId(), "block.anchor", Material.RESPAWN_ANCHOR, cooldownMs, nowMS);
        player.setCooldown(Material.RESPAWN_ANCHOR, CooldownChargeManager.msToTicks(cooldownMs));

        Tag.BEDS.getValues().stream().forEach(bed -> {
            manager.startSimpleCooldown(player.getUniqueId(), "block.bed", bed, cooldownMs, nowMS);
            player.setCooldown(bed, CooldownChargeManager.msToTicks(cooldownMs));
        });
    }
}
