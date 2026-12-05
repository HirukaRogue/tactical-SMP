package net.hirukarogue.tacticalSMP.listeners;

import net.hirukarogue.tacticalSMP.miscelaneous.stamina.StaminaSystem;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSprintEvent;

public class SprintExhaustion implements Listener {
    StaminaSystem system;

    public SprintExhaustion(StaminaSystem system) {
        this.system = system;
    }

    @EventHandler
    public void onToggleSprint(PlayerToggleSprintEvent event) {
        if (event.isSprinting() && system.isExhausted(event.getPlayer())) {
            event.setCancelled(true);
            event.getPlayer().setSprinting(false);
        }
    }
}
