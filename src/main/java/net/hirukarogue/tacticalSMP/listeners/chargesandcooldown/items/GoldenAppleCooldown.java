package net.hirukarogue.tacticalSMP.listeners.chargesandcooldown.items;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.CooldownChargeManager;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;

public class GoldenAppleCooldown implements Listener {
    private final CooldownChargeManager manager;
    private final long goldenAppleCooldownMs;
    private final long notchAppleCooldownMs;

    public GoldenAppleCooldown(TacticalSMP plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        long goldenAppleSeconds = config.getLong("goldenAppleCooldownSeconds", 14L);
        long notchAppleSeconds = config.getLong("notchAppleCooldownSeconds", 40L);

        this.goldenAppleCooldownMs = goldenAppleSeconds * 1000L;
        this.notchAppleCooldownMs = notchAppleSeconds * 1000L;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        Material type = event.getItem().getType();
        long nowMs = System.currentTimeMillis();

        if (type == Material.GOLDEN_APPLE && goldenAppleCooldownMs > 0L) {
            manager.startSimpleCooldown(player.getUniqueId(), "item.golden_apple",Material.GOLDEN_APPLE, goldenAppleCooldownMs, nowMs);
            player.setCooldown(Material.GOLDEN_APPLE, CooldownChargeManager.msToTicks(goldenAppleCooldownMs));
        } else if (type == Material.ENCHANTED_GOLDEN_APPLE && notchAppleCooldownMs > 0L) {
            manager.startSimpleCooldown(player.getUniqueId(), "item.enchanted_golden_apple", Material.ENCHANTED_GOLDEN_APPLE, notchAppleCooldownMs, nowMs);
            player.setCooldown(Material.ENCHANTED_GOLDEN_APPLE, CooldownChargeManager.msToTicks(notchAppleCooldownMs));
        }
    }
}
