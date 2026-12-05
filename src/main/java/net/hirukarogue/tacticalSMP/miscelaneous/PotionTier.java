package net.hirukarogue.tacticalSMP.miscelaneous;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;

public enum PotionTier {
    NORMAL,
    EXTENDED,
    STRONG,
    NONE;

    public static PotionTier fromItem(ItemStack item) {
        if (item == null || !(item.getItemMeta() instanceof PotionMeta meta)) {
            return NONE;
        }

        PotionType baseType = meta.getBasePotionType();
        if (baseType == null || baseType.getPotionEffects().isEmpty()) {
            // Caso seja poção customizada criada via comandos/plugins sem BasePotionType
            if (meta.hasCustomEffects()) {
                for (PotionEffect effect : meta.getCustomEffects()) {
                    if (effect.getAmplifier() >= 1) {
                        return STRONG;
                    }
                }
                return NORMAL;
            }
            return NONE;
        }

        String keyName = baseType.getKey().getKey(); // Ex: "strong_healing", "long_swiftness", "strength"

        if (keyName.startsWith("strong_")) {
            return STRONG;
        }
        if (keyName.startsWith("long_")) {
            return EXTENDED;
        }
        return NORMAL;
    }
}