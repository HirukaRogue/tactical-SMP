package net.hirukarogue.tacticalSMP.listeners.potionstuff;

import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.CooldownChargeManager;
import net.hirukarogue.tacticalSMP.miscelaneous.Generics;
import net.hirukarogue.tacticalSMP.miscelaneous.PotionTier;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionType;

public class PotionChargesAndCooldown implements Listener {
    private final CooldownChargeManager manager;

    private final long turtleMasterSumMs;
    private final long drinkableNormalMs;
    private final long drinkableTierIIMs;
    private final long drinkableDurableMs;

    private final CooldownChargeManager.ChargeConfig splashConfig;
    private final CooldownChargeManager.ChargeConfig lingeringConfig;

    public PotionChargesAndCooldown(JavaPlugin plugin, CooldownChargeManager manager) {
        this.manager = manager;
        FileConfiguration config = plugin.getConfig();

        turtleMasterSumMs = config.getLong("item-cooldown.potion.turtle-master-cooldown-seconds-sum", 4L) * 1000L;
        drinkableNormalMs = config.getLong("item-cooldown.potion.drinkable.cooldown-seconds-normal", 4L) * 1000L;
        drinkableTierIIMs = config.getLong("item-cooldown.potion.drinkable.cooldown-seconds-tierII", 6L) * 1000L;
        drinkableDurableMs = config.getLong("item-cooldown.potion.drinkable.cooldown-seconds-durable", 7L) * 1000L;

        int splashMax = config.getInt("item-cooldown.potion.splashable.max-charges", 4);
        long splashChargeMs = config.getLong("item-cooldown.potion.splashable.charge-cooldown-seconds", 10L) * 1000L;
        long splashIntervalMs = Math.round(config.getDouble("item-cooldown.potion.splashable.throw-interval-seconds", 1.5) * 1000.0);
        splashConfig = new CooldownChargeManager.ChargeConfig(Material.SPLASH_POTION, splashMax, splashChargeMs, splashIntervalMs);

        int lingeringMax = config.getInt("item-cooldown.potion.lingering.max-charges", 3);
        long lingeringChargeMs = config.getLong("item-cooldown.potion.lingering.charge-cooldown-seconds", 12L) * 1000L;
        long lingeringIntervalMs = Math.round(config.getDouble("item-cooldown.potion.lingering.throw-interval-seconds", 2.0) * 1000.0);
        lingeringConfig = new CooldownChargeManager.ChargeConfig(Material.LINGERING_POTION, lingeringMax, lingeringChargeMs, lingeringIntervalMs);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrinking(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item.getType() != Material.POTION) {
            return;
        }

        long totalMs = switch (PotionTier.fromItem(item)) {
            case NORMAL -> drinkableNormalMs;
            case STRONG -> drinkableTierIIMs;
            case EXTENDED -> drinkableDurableMs;
            default -> 0L;
        };

        if (totalMs <= 0L) {
            return;
        }

        if (item.getItemMeta() instanceof PotionMeta meta) {
            PotionType baseType = meta.getBasePotionType();
            if (baseType == PotionType.TURTLE_MASTER
                    || baseType == PotionType.STRONG_TURTLE_MASTER
                    || baseType == PotionType.LONG_TURTLE_MASTER) {
                totalMs += turtleMasterSumMs;
            }
        }

        long nowMs = System.currentTimeMillis();
        manager.startSimpleCooldown(player.getUniqueId(), "potion.drinkable", Material.POTION, totalMs, nowMs);
        player.setCooldown(Material.POTION, CooldownChargeManager.msToTicks(totalMs));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPotionThrow(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof ThrownPotion thrownPotion)) {
            return;
        }
        if (!(thrownPotion.getShooter() instanceof Player player)) {
            return;
        }

        Material potionType = thrownPotion.getItem().getType();

        boolean canUse = true;

        if (potionType == Material.SPLASH_POTION) {
            canUse = Generics.useChargedResource(player, Material.SPLASH_POTION, "potion.splash", manager, splashConfig);
        } else if (potionType == Material.LINGERING_POTION) {
            canUse = Generics.useChargedResource(player, Material.LINGERING_POTION, "potion.lingering", manager, lingeringConfig);
        }

        if (!canUse) {
            event.setCancelled(true);
        }
    }
}
