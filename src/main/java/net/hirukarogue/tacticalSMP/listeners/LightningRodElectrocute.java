package net.hirukarogue.tacticalSMP.listeners;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.datacontainer.LightningRodFactory;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.LightningRod;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.util.BoundingBox;

import java.util.ArrayList;
import java.util.List;

public class LightningRodElectrocute implements Listener {
    private final TacticalSMP plugin;
    private final LightningRodFactory factory;
    private static final double DAMAGE_PER_SECOND = 3.0; // 1.5 coração = 3.0 HP
    private static final BlockFace[] NEIGHBORS = {
            BlockFace.SELF, BlockFace.UP, BlockFace.DOWN,
            BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
    };

    public LightningRodElectrocute(TacticalSMP plugin, LightningRodFactory factory) {
        this.plugin = plugin;
        this.factory = factory;
        startDamageTask();
    }

    @EventHandler
    public void onBlockPhysics(BlockPhysicsEvent event) {
        Block base = event.getBlock();
        for (BlockFace face : NEIGHBORS) {
            Block candidate = base.getRelative(face);
            if (candidate.getType() == Material.LIGHTNING_ROD) {
                boolean powered = candidate.isBlockPowered() || candidate.isBlockIndirectlyPowered();
                factory.setPowered(candidate.getLocation(), powered);
            }
        }
    }

    @EventHandler
    public void onRodBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() == Material.LIGHTNING_ROD) {
            factory.setPowered(block.getLocation(), false);
        }
    }

    private void startDamageTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            List<Location> snapshot = new ArrayList<>(factory.getPoweredRods());
            for (Location loc : snapshot) {
                World world = loc.getWorld();
                if (world == null || !loc.isChunkLoaded()) continue;

                Block block = loc.getBlock();
                boolean stillPowered = block.getType() == Material.LIGHTNING_ROD
                        && (block.isBlockPowered() || block.isBlockIndirectlyPowered());

                if (!stillPowered) {
                    factory.setPowered(loc, false);
                    continue;
                }


                Location center = block.getLocation().add(0.5, 0.5, 0.5);
                BoundingBox rodBox = block.getBoundingBox().expand(0.05, 0.05, 0.05);

                for (LivingEntity entity : world.getNearbyLivingEntities(center, 1.0)) {
                    if (entity.isDead() || !entity.isValid()) continue;

                    if (entity.getBoundingBox().overlaps(rodBox)) {
                        entity.damage(DAMAGE_PER_SECOND);
                    }
                }
            }
        }, 20L, 20L);
    }
}
