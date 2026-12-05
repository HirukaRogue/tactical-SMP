package net.hirukarogue.tacticalSMP.listeners.weaponinteraction;

import io.papermc.paper.event.player.PlayerShieldDisableEvent;
import net.hirukarogue.tacticalSMP.TacticalSMP;
import net.hirukarogue.tacticalSMP.miscelaneous.stamina.StaminaSystem;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class ShieldBlock implements Listener {
    private static final int VANILLA_SHIELD_DISABLE_TICKS = 100;

    private final StaminaSystem system;
    private final double axeDamageMultiplier;

    public ShieldBlock(TacticalSMP plugin, StaminaSystem system) {
        this.system = system;
        FileConfiguration config = plugin.getConfig();

        this.axeDamageMultiplier = config.getDouble("stamina.axe-shield-damage-multiplier", 2.5);
    }

    @EventHandler
    public void onBlocking(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player target && event.getDamager() instanceof Player attacker)) {
            return;
        }

        if (system.isExhausted(target)) {
            disableShield(target);
            return;
        }

        if (!target.isBlocking()) {
            return;
        }

        double damage = event.getDamage();

        if (Tag.ITEMS_AXES.isTagged(attacker.getInventory().getItemInMainHand().getType())) {
            damage *= axeDamageMultiplier;
        }

        system.drainStamina(target, damage);

        if (system.isExhausted(target)) {
            disableShield(target);
        }
    }

    @EventHandler
    public void onTryRaiseShieldWhileExhausted(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.SHIELD) {
            return;
        }

        if (system.isExhausted(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void disableAxeAutoShieldDisable(PlayerShieldDisableEvent event) {
        event.setCancelled(true);
    }

    private void disableShield(Player player) {
        player.clearActiveItem();
        player.setCooldown(Material.SHIELD, VANILLA_SHIELD_DISABLE_TICKS);
    }
}
