package net.hirukarogue.tacticalSMP.listeners.weaponinteraction;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class Backstab implements Listener {
    private final double critMultiplier;
    private final double threshold;
    private final boolean enabled;

    public Backstab(TacticalSMP plugin) {
        FileConfiguration config = plugin.getConfig();

        critMultiplier = config.getDouble("backstab.crit-multiplier", 1.5);
        threshold = config.getDouble("backstab.threshold", 0.5);
        enabled = config.getBoolean("backstab.enabled", true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwordBackstab(EntityDamageByEntityEvent event) {
        if (!enabled) {
            return;
        }

        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            return;
        }

        if (!(event.getDamager() instanceof Player attacker) || !(event.getEntity() instanceof LivingEntity target)) {
            return;
        }

        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        if (!Tag.ITEMS_SWORDS.isTagged(weapon.getType())) {
            return;
        }

        if (event.isCritical()) {
            return;
        }

        Vector targetLook = target.getLocation().getDirection().setY(0).normalize();

        Vector attackDirection = target.getLocation().toVector()
                .subtract(attacker.getLocation().toVector())
                .setY(0);

        if (attackDirection.lengthSquared() == 0) {
            return;
        }
        attackDirection.normalize();

        double dot = targetLook.dot(attackDirection);

        if (dot >= threshold) {
            event.setDamage(event.getDamage() * critMultiplier);

            // Efeitos visuais e sonoros idênticos ao crítico vanilla
            target.getWorld().spawnParticle(
                    Particle.CRIT,
                    target.getLocation().add(0, target.getHeight() * 0.6, 0),
                    15,
                    0.3, 0.3, 0.3,
                    0.1
            );
            attacker.getWorld().playSound(
                    attacker.getLocation(),
                    Sound.ENTITY_PLAYER_ATTACK_CRIT,
                    1.0f,
                    1.0f
            );
        }
    }
}
