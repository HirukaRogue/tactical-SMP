package net.hirukarogue.tacticalSMP.listeners.customitemsandblocks.thruster;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.datacontainer.ThrusterFactory;
import net.hirukarogue.tacticalSMP.miscelaneous.Propulsor26D;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.util.Vector;

import java.util.*;

public class Thruster implements Listener {
    private final TacticalSMP plugin;
    private final ThrusterFactory factory;
    private final Map<UUID, Long> lastPushMillis = new HashMap<>();

    private static final Material THRUSTER_MATERIAL = Material.NOTE_BLOCK;
    private static final double SEARCH_RADIUS = 2.5;
    private static final double LAUNCH_SPEED = 1.1;
    private static final long PUSH_COOLDOWN_MS = 250L;

    private static final BlockFace[] NEIGHBORS = {
            BlockFace.SELF, BlockFace.UP, BlockFace.DOWN,
            BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
    };

    public Thruster(TacticalSMP plugin, ThrusterFactory factory) {
        this.plugin = plugin;
        this.factory = factory;
        startPushTask();
    }

    @EventHandler
    public void onBlockPhysics(BlockPhysicsEvent event) {
        Block base = event.getBlock();
        for (BlockFace face : NEIGHBORS) {
            Block candidate = base.getRelative(face);
            if (candidate.getType() == THRUSTER_MATERIAL) {
                boolean powered = candidate.isBlockPowered() || candidate.isBlockIndirectlyPowered();
                factory.setPowered(candidate.getLocation(), powered);
            }
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() == THRUSTER_MATERIAL) {
            factory.setPowered(event.getBlock().getLocation(), false);
        }
    }

    private void startPushTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();
            List<Location> snapshot = new ArrayList<>(factory.getPoweredThrusters());

            for (Location loc : snapshot) {
                World world = loc.getWorld();
                if (world == null || !loc.isChunkLoaded()) continue;

                Block block = loc.getBlock();
                boolean stillPowered = block.getType() == THRUSTER_MATERIAL
                        && (block.isBlockPowered() || block.isBlockIndirectlyPowered());

                if (!stillPowered) {
                    factory.setPowered(loc, false);
                    continue;
                }

                Location center = block.getLocation().add(0.5, 0.5, 0.5);
                for (Entity entity : world.getNearbyEntities(center, SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS)) {
                    if (!entity.isValid() || entity.isDead()) continue;

                    long lastPush = lastPushMillis.getOrDefault(entity.getUniqueId(), 0L);
                    if (now - lastPush < PUSH_COOLDOWN_MS) continue;

                    org.bukkit.util.Vector diff = entity.getLocation().toVector().subtract(center.toVector());
                    org.bukkit.util.Vector snappedDir = Propulsor26D.snapToNearest(diff);
                    Vector impulse = snappedDir.multiply(LAUNCH_SPEED);

                    // Soma com a velocidade atual ou substitui: somar costuma dar sensação mais fluida
                    entity.setVelocity(entity.getVelocity().add(impulse));
                    lastPushMillis.put(entity.getUniqueId(), now);
                }
            }
        }, 4L, 4L);
    }
}
