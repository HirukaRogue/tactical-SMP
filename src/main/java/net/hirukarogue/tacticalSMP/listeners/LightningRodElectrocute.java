package net.hirukarogue.tacticalSMP.listeners;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.datacontainer.LightningRodFactory;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.LightningRod;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.util.BoundingBox;

import java.util.ArrayList;
import java.util.List;

public class LightningRodElectrocute implements Listener {
    private final TacticalSMP plugin;
    private final LightningRodFactory factory;
    private static final double DAMAGE_PER_SECOND = 3.0;
    private static final long PARTICLE_PERIOD_TICKS = 5L;
    private static final long DAMAGE_INTERVAL_TICKS = 20L;
    private static final BlockFace[] NEIGHBORS = {
            BlockFace.SELF, BlockFace.UP, BlockFace.DOWN,
            BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
    };

    private long tickCounter = 0L;

    public LightningRodElectrocute(TacticalSMP plugin, LightningRodFactory factory) {
        this.plugin = plugin;
        this.factory = factory;
        startRodTask();
    }

    private boolean hasRedstonePower(Block block) {
        if (block == null || block.getType() != Material.LIGHTNING_ROD) {
            return false;
        }
        return block.getBlockPower() > 0
                || block.isBlockPowered()
                || block.isBlockIndirectlyPowered();
    }

    private void refreshAround(Block origin) {
        if (origin == null) return;
        for (BlockFace face : NEIGHBORS) {
            Block candidate = origin.getRelative(face);
            if (candidate.getType() == Material.LIGHTNING_ROD) {
                factory.setPowered(candidate.getLocation(), hasRedstonePower(candidate));
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        refreshAround(event.getBlockPlaced());
    }

    @EventHandler
    public void onBlockPhysics(BlockPhysicsEvent event) {
        refreshAround(event.getBlock());
    }

    @EventHandler
    public void onBlockRedstone(BlockRedstoneEvent event) {
        refreshAround(event.getBlock());
    }

    @EventHandler
    public void onRodBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() == Material.LIGHTNING_ROD) {
            factory.setPowered(block.getLocation(), false);
        }
    }

    private void startRodTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            tickCounter += PARTICLE_PERIOD_TICKS;
            boolean shouldDamage = (tickCounter % DAMAGE_INTERVAL_TICKS) == 0L;

            List<Location> snapshot = new ArrayList<>(factory.getPoweredRods());
            for (Location loc : snapshot) {
                World world = loc.getWorld();
                if (world == null || !loc.isChunkLoaded()) continue;

                Block block = loc.getBlock();
                boolean stillPowered = hasRedstonePower(block);

                if (!stillPowered) {
                    factory.setPowered(loc, false);
                    continue;
                }

                Location center = block.getLocation().add(0.5, 0.5, 0.5);

                world.spawnParticle(
                        Particle.ELECTRIC_SPARK,
                        center,
                        6,
                        0.25, 0.35, 0.25,
                        0.02
                );

                if (!shouldDamage) continue;

                BoundingBox rodBox = block.getBoundingBox().expand(0.25, 0.25, 0.25);
                for (LivingEntity entity : world.getNearbyLivingEntities(center, 1.25)) {
                    if (entity.isDead() || !entity.isValid()) continue;
                    if (entity.getBoundingBox().overlaps(rodBox)) {
                        entity.damage(DAMAGE_PER_SECOND);
                    }
                }
            }
        }, PARTICLE_PERIOD_TICKS, PARTICLE_PERIOD_TICKS);
    }
}
