package net.hirukarogue.tacticalSMP.listeners.customitemsandblocks;

import net.hirukarogue.tacticalSMP.datacontainer.ManequimFactory;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ManequimArmor implements Listener {
    private final ManequimFactory factory;
    private final Map<UUID, Long> lastHitMillis = new HashMap<>();
    private static final long HIT_COOLDOWN_MS = 500L;

    public ManequimArmor(ManequimFactory factory) {
        this.factory = factory;
    }

    @EventHandler
    public void onHitManequim(EntityDamageByEntityEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof ArmorStand stand)){
            return;
        }

        PersistentDataContainer pdc = stand.getPersistentDataContainer();
        Byte isManequim = pdc.get(factory.getIsManequimKey(), PersistentDataType.BYTE);
        if (isManequim == null || isManequim != (byte) 1) {
            return;
        }

        event.setCancelled(true);

        long now = System.currentTimeMillis();
        long lastHit = lastHitMillis.getOrDefault(stand.getUniqueId(), 0L);
        if (now - lastHit < HIT_COOLDOWN_MS) {
            return;
        }
        lastHitMillis.put(stand.getUniqueId(), now);

        double currentHp = pdc.getOrDefault(factory.getHpKey(), PersistentDataType.DOUBLE, 18.0);
        double newHP = currentHp - 1.0;

        if (newHP <= 0.0) {
            lastHitMillis.remove(stand.getUniqueId());
            stand.getWorld().playSound(stand.getLocation(), Sound.ENTITY_ARMOR_STAND_BREAK, 1.0f, 1.0f);
            stand.getWorld().spawnParticle(Particle.BLOCK, stand.getLocation().add(0, 1, 0), 20,
                    org.bukkit.Material.OAK_PLANKS.createBlockData());
            stand.remove();
            return;
        }

        pdc.set(factory.getHpKey(), PersistentDataType.DOUBLE, newHP);
        stand.setCustomName("§c❤ " + newHP + " / 18.0");
        stand.getWorld().playSound(stand.getLocation(), Sound.ENTITY_ARMOR_STAND_HIT, 1.0f, 1.0f);
    }

    @EventHandler
    public void onManipulate(PlayerArmorStandManipulateEvent event) {
        PersistentDataContainer pdc = event.getRightClicked().getPersistentDataContainer();
        Byte isManequim = pdc.get(factory.getIsManequimKey(), PersistentDataType.BYTE);
        if (isManequim != null && isManequim == (byte) 1) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlaceManequim(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) {
            return;
        }

        ItemStack item = event.getItem();
        if (!factory.isManequinItem(item)) {
            return;
        }

        event.setCancelled(true);

        BlockFace face = event.getBlockFace();
        Location spawnLoc = clickedBlock.getLocation()
                .add(0.5, 0.0, 0.5)
                .add(face.getModX() * 0.5, face.getModY(), face.getModZ() * 0.5);

        Location playerLoc = event.getPlayer().getLocation();
        float yaw = playerLoc.getYaw() + 180.0f;
        spawnLoc.setYaw(yaw);

        ArmorStand spawned = factory.spawn(spawnLoc);
        if (spawned == null) {
            return;
        }

        spawned.getWorld().playSound(spawnLoc, Sound.ENTITY_ARMOR_STAND_PLACE, 1.0f, 1.0f);

        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }
    }
}
