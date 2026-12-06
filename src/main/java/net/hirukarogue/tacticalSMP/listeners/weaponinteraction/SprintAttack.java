package net.hirukarogue.tacticalSMP.listeners.weaponinteraction;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.miscelaneous.stamina.StaminaSystem;
import org.bukkit.Tag;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class SprintAttack implements Listener {
    StaminaSystem system;

    private final int staminaConsumption;

    public SprintAttack(TacticalSMP plugin, StaminaSystem system) {
        this.system = system;
        FileConfiguration config = plugin.getConfig();

        staminaConsumption = config.getInt("stamina.sprint-attack-consume", 5);
    }

    @EventHandler
    public void onSprintAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }
        if (!player.isSprinting()) {
            return;
        }

        system.drainStamina(player, staminaConsumption);
    }
}
