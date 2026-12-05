package net.hirukarogue.tacticalSMP.listeners.weaponinteraction;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public class Headshot implements Listener {

    private final double headshotMultiplier;
    private final boolean enabled;

    public Headshot(TacticalSMP plugin) {
        FileConfiguration config = plugin.getConfig();

        headshotMultiplier = config.getDouble("headshot.multiplier", 1.75);
        enabled = config.getBoolean("headshot.enabled", true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onArrowHeadshot(EntityDamageByEntityEvent event) {
        if (!enabled) {
            return;
        }

        if (!(event.getDamager() instanceof AbstractArrow arrow)) {
            return;
        }

        if (!(event.getEntity() instanceof LivingEntity target)) {
            return;
        }

        ItemStack weapon = arrow.getWeapon();
        if (weapon == null || (weapon.getType() != Material.BOW && weapon.getType() != Material.CROSSBOW)) {
            return;
        }

        double projectileY = arrow.getLocation().getY();
        double eyeY = target.getEyeLocation().getY();
        double headThreshold = eyeY - 0.25;

        double maxHeadY = target.getBoundingBox().getMaxY() + 0.15;
        if (projectileY >= headThreshold && projectileY <= maxHeadY) {
            event.setDamage(event.getDamage() * headshotMultiplier);

            if (arrow.getShooter() instanceof Player shooter) {
                shooter.playSound(shooter.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.5f);
                target.getWorld().spawnParticle(
                        Particle.CRIT,
                        target.getEyeLocation(),
                        12,
                        0.2, 0.2, 0.2,
                        0.1
                );
            }
        }
    }
}
