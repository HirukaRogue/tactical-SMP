package net.hirukarogue.tacticalSMP.runnables;

import net.hirukarogue.tacticalSMP.miscelaneous.Generics;
import net.hirukarogue.tacticalSMP.miscelaneous.stamina.StaminaSystem;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ShieldDrain extends BukkitRunnable {
    StaminaSystem system;

    public  ShieldDrain(StaminaSystem system) {
        this.system = system;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.isBlocking()) {
                system.drainStamina(player, 2.0); // para task rodando a cada 20 ticks (1s)
                if (system.getStamina(player) <= 0) {
                    Generics.disableShield(player);
                }
            }
        }
    }
}
