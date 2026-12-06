package net.hirukarogue.tacticalSMP.runnables.stamina;

import net.hirukarogue.tacticalSMP.miscelaneous.stamina.StaminaSystem;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class StaminaDisplay extends BukkitRunnable {
    private final StaminaSystem staminaSystem;
    private final Map<UUID, BossBar> bars = new HashMap<>();

    public StaminaDisplay(StaminaSystem staminaSystem) {
        this.staminaSystem = staminaSystem;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            double current = staminaSystem.getStamina(player);
            double max = staminaSystem.getMaxStamina();
            boolean exhausted = staminaSystem.isExhausted(player);

            BossBar bar = bars.computeIfAbsent(player.getUniqueId(), uuid -> {
                BossBar created = Bukkit.createBossBar("Stamina", BarColor.GREEN, BarStyle.SEGMENTED_10);
                created.addPlayer(player);
                return created;
            });

            if (!bar.getPlayers().contains(player)) {
                bar.addPlayer(player);
            }

            double progress = max > 0 ? Math.max(0.0, Math.min(1.0, current / max)) : 0.0;
            bar.setProgress(progress);
            bar.setColor(exhausted ? BarColor.RED : BarColor.GREEN);
            bar.setTitle(exhausted ? "Stamina (Exausto)" : "Stamina");
        }

        Iterator<Map.Entry<UUID,BossBar>> iterator = bars.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, BossBar> entry = iterator.next();
            if (Bukkit.getPlayer(entry.getKey()) == null) {
                entry.getValue().removeAll();
                iterator.remove();
            }
        }
    }

    public void removePlayer(Player player) {
        BossBar bar = bars.remove(player.getUniqueId());
        if (bar != null) {
            bar.removeAll();
        }
    }

    public void clearAll() {
        bars.values().forEach(BossBar::removeAll);
        bars.clear();
    }
}