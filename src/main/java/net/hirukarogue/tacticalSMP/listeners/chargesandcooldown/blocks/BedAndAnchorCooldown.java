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
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BedAndAnchorCooldown implements Listener {
    private record RecentTrigger(UUID playerId, long timestampMs) {}

    private final CooldownChargeManager manager;
    private final long cooldownMs;

    private final Map<Location, RecentTrigger> pendingTriggers = new HashMap<>();
    private final Map<UUID, RecentTrigger> lastPlayerTriggers = new HashMap<>();

    public BedAndAnchorCooldown(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        cooldownMs = config.getLong("block-cooldown.bed-and-anchor-seconds", 18) * 1000L;
    }

    private Location normalizeKey(Location loc) {
        return new Location(loc.getWorld(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
    }

    private void recordTrigger(Location rawLoc, Player player) {
        Location norm = normalizeKey(rawLoc);
        RecentTrigger trigger = new RecentTrigger(player.getUniqueId(), System.currentTimeMillis());
        pendingTriggers.put(norm, trigger);
        lastPlayerTriggers.put(player.getUniqueId(), trigger);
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
                recordTrigger(clicked.getLocation(), event.getPlayer());
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        handleExplosion(event.getBlock().getLocation(), event.getExplodedBlockState().getType());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        Location loc = event.getLocation();
        Material candidateType = Material.RESPAWN_ANCHOR;
        if (loc.getBlock() != null && (Tag.BEDS.isTagged(loc.getBlock().getType()) || loc.getBlock().getType() == Material.RESPAWN_ANCHOR)) {
            candidateType = loc.getBlock().getType();
        }
        handleExplosion(loc, candidateType);
    }

    private void handleExplosion(Location explosionLoc, Material explodedType) {
        if (!Tag.BEDS.isTagged(explodedType) && explodedType != Material.RESPAWN_ANCHOR) {
            return;
        }

        long nowMS = System.currentTimeMillis();
        RecentTrigger trigger = consumeMatchingTrigger(explosionLoc, nowMS);
        if (trigger == null) {
            return;
        }

        Player player = Bukkit.getPlayer(trigger.playerId());
        if (player == null) {
            return;
        }

        int cooldownTicks = CooldownChargeManager.msToTicks(cooldownMs);

        manager.startSimpleCooldown(player.getUniqueId(), "block.anchor_and_bed", Material.RESPAWN_ANCHOR, cooldownMs, nowMS);
        player.setCooldown(Material.RESPAWN_ANCHOR, cooldownTicks);

        for (Material bed : Tag.BEDS.getValues()) {
            manager.startSimpleCooldown(player.getUniqueId(), "block.anchor_and_bed", bed, cooldownMs, nowMS);
            player.setCooldown(bed, cooldownTicks);
        }
    }

    private RecentTrigger consumeMatchingTrigger(Location explosionLoc, long nowMs) {
        Location exactKey = normalizeKey(explosionLoc);
        RecentTrigger exact = pendingTriggers.remove(exactKey);
        if (exact != null && nowMs - exact.timestampMs() <= 5000L) {
            lastPlayerTriggers.remove(exact.playerId(), exact);
            return exact;
        }

        Location matchedKey = null;
        RecentTrigger matchedTrigger = null;
        double bestDistSq = 16.0;

        for (Map.Entry<Location, RecentTrigger> entry : pendingTriggers.entrySet()) {
            RecentTrigger candidate = entry.getValue();
            if (nowMs - candidate.timestampMs() > 5000L) {
                continue;
            }
            Location loc = entry.getKey();
            if (loc.getWorld() != null && loc.getWorld().equals(explosionLoc.getWorld())) {
                double distSq = loc.distanceSquared(explosionLoc);
                if (distSq <= bestDistSq) {
                    bestDistSq = distSq;
                    matchedKey = loc;
                    matchedTrigger = candidate;
                }
            }
        }

        if (matchedTrigger == null) {
            for (Map.Entry<UUID, RecentTrigger> entry : lastPlayerTriggers.entrySet()) {
                RecentTrigger candidate = entry.getValue();
                if (nowMs - candidate.timestampMs() <= 5000L) {
                    Player p = Bukkit.getPlayer(candidate.playerId());
                    if (p != null && p.getWorld().equals(explosionLoc.getWorld())
                            && p.getLocation().distanceSquared(explosionLoc) <= 64.0) {
                        matchedTrigger = candidate;
                        lastPlayerTriggers.remove(entry.getKey());
                        pendingTriggers.values().removeIf(v -> v.equals(candidate));
                        break;
                    }
                }
            }
        }

        if (matchedKey != null) {
            pendingTriggers.remove(matchedKey);
            lastPlayerTriggers.remove(matchedTrigger.playerId(), matchedTrigger);
        }
        return matchedTrigger;
    }
}
