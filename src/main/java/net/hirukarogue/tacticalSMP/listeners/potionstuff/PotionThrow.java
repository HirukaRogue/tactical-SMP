package net.hirukarogue.tacticalSMP.listeners.potionstuff;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.util.Vector;

public class PotionThrow implements Listener {
    private final double splashableVelocityMultiplier;
    private final boolean splashableUseExactAim;

    private final double lingeringVelocityMultiplier;
    private final boolean lingeringUseExactAim;

    public PotionThrow(TacticalSMP plugin) {
        this.splashableVelocityMultiplier = plugin.getConfig().getDouble("splashableVelocityMultiplier", 3.0);
        this.splashableUseExactAim = plugin.getConfig().getBoolean("splashableUseExactAim", true);

        this.lingeringVelocityMultiplier = plugin.getConfig().getDouble("lingeringVelocityMultiplier", 3.0);
        this.lingeringUseExactAim = plugin.getConfig().getBoolean("lingeringUseExactAim", true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPotionThrow(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof ThrownPotion thrownPotion)) {
            return;
        }
        if (!(thrownPotion.getShooter() instanceof Player player)) {
            return;
        }

        switch (thrownPotion.getType()) {
            case SPLASH_POTION:
                if (splashableUseExactAim) {
                    double baseSpeed = 0.5 * splashableVelocityMultiplier;
                    Vector direction = player.getEyeLocation().getDirection().normalize();
                    thrownPotion.setVelocity(direction.multiply(baseSpeed));
                } else {
                    thrownPotion.setVelocity(thrownPotion.getVelocity().multiply(splashableVelocityMultiplier));
                }
                break;
            case LINGERING_POTION:
                if (lingeringUseExactAim) {
                    double baseSpeed = 0.5 * lingeringVelocityMultiplier;
                    Vector direction = player.getEyeLocation().getDirection().normalize();
                    thrownPotion.setVelocity(direction.multiply(baseSpeed));
                } else {
                    thrownPotion.setVelocity(thrownPotion.getVelocity().multiply(lingeringVelocityMultiplier));
                }
        }
    }
}
