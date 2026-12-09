package net.hirukarogue.tacticalSMP.miscelaneous;

import net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge.CooldownChargeManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class Generics {
    private static final int VANILLA_SHIELD_DISABLE_TICKS = 100;

    public static boolean useChargedResource(
            Player player,
            Material visualMaterial,
            String resourceKey,
            CooldownChargeManager manager,
            CooldownChargeManager.ChargeConfig config
    ) {
        long nowMs = System.currentTimeMillis();
        CooldownChargeManager.ChargeResult result =
                manager.consumeCharge(player.getUniqueId(), resourceKey, config, nowMs);

        if (!result.allowed()) {
            player.sendMessage(Component.text("Not enough charges! Please wait.", NamedTextColor.YELLOW));
        }

        int remainingCharges = result.remainingCharges();

        Component display = Component.empty();
        for (int i = 1; i <= config.maxCharges; i++) {
            if (i <= remainingCharges) {
                display = display.append(Component.text("◆ ", NamedTextColor.BLUE));
            } else {
                display = display.append(Component.text("◇ ", NamedTextColor.RED));
            }
        }

        if (remainingCharges == 0) {
            display = display.append(Component.text("| On Cooldown...", NamedTextColor.RED));
        } else if (remainingCharges == config.maxCharges) {
            display = display.append(Component.text("| Ready!", NamedTextColor.GREEN));
        } else {
            display = display.append(Component.text("| Ready!", NamedTextColor.YELLOW));
        }

        player.sendActionBar(display);

        if (result.waitMs() > 0L && visualMaterial != null) {
            player.setCooldown(visualMaterial, CooldownChargeManager.msToTicks(result.waitMs()));
        }

        return result.allowed();
    }

    public static void disableShield(Player player) {
        player.clearActiveItem();
        player.setCooldown(Material.SHIELD, VANILLA_SHIELD_DISABLE_TICKS);
    }
}
