package net.hirukarogue.tacticalSMP.runnables.stamina;

import net.hirukarogue.tacticalSMP.miscelaneous.stamina.StaminaSystem;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class StaminaRegen extends BukkitRunnable {
    private final StaminaSystem staminaManager;

    public StaminaRegen(StaminaSystem staminaManager) {
        this.staminaManager = staminaManager;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (staminaManager.getStamina(player) < staminaManager.getMaxStamina()) {
                staminaManager.addStamina(player, staminaManager.getRegenAmout());
            }
        }
    }
}
