package net.hirukarogue.tacticalSMP.runnables.stamina;

import net.hirukarogue.tacticalSMP.miscelaneous.stamina.StaminaSystem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class StaminaDisplay extends BukkitRunnable {
    private final StaminaSystem staminaSystem;

    public StaminaDisplay(StaminaSystem staminaSystem) {
        this.staminaSystem = staminaSystem;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            double current = staminaSystem.getStamina(player);
            double max = staminaSystem.getMaxStamina();
            boolean exhausted = staminaSystem.isExhausted(player);

            BossBar bar = Bukkit.createBossBar("Stamina", BarColor.GREEN, BarStyle.SEGMENTED_10);
            bar.addPlayer(player);

            double progress = Math.max(0.0, Math.min(1.0, current / max));
            bar.setProgress(progress);
            bar.setColor(exhausted ? BarColor.RED : BarColor.GREEN);
            bar.setTitle(exhausted ? "Stamina (Exausto)" : "Stamina");
        }
    }
}
