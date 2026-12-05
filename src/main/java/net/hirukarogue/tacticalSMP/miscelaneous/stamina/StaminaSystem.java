package net.hirukarogue.tacticalSMP.miscelaneous.stamina;

import net.hirukarogue.tacticalSMP.TacticalSMP;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

public class StaminaSystem {
    private final double maxStamina;
    private final double regenAmout;
    private final double exhaustionThreshold;

    private final Map<UUID, Double> staminaMap = new HashMap<>();
    private final Set<UUID> exhaustedPlayers = new HashSet<>();

    public StaminaSystem(TacticalSMP plugin) {
        FileConfiguration config = plugin.getConfig();

        maxStamina = config.getDouble("stamina.max", 100);
        regenAmout = config.getDouble("stamina.regen", 0.6);
        exhaustionThreshold = config.getDouble("stamina.exhaustion-threshold", 20);
    }

    public void initPlayer(Player player) {
        staminaMap.putIfAbsent(player.getUniqueId(), maxStamina);
    }

    public void removePlayer(Player player) {
        UUID uuid = player.getUniqueId();
        staminaMap.remove(uuid);
        exhaustedPlayers.remove(uuid);
    }

    public double getStamina(Player player) {
        return staminaMap.getOrDefault(player.getUniqueId(), maxStamina);
    }

    public void setStamina(Player player, double amount) {
        UUID uuid = player.getUniqueId();
        double clamped = Math.max(0.0, Math.min(maxStamina, amount));
        staminaMap.put(uuid, clamped);

        if (clamped <= 0.0) {
            exhaustedPlayers.add(uuid);
        }
        else if (exhaustedPlayers.contains(uuid) && clamped >= exhaustionThreshold) {
            exhaustedPlayers.remove(uuid);
        }
    }

    public boolean consumeStamina(Player player, double cost) {
        double current = getStamina(player);
        if (current < cost) {
            return false;
        }
        setStamina(player, current - cost);
        return true;
    }

    public void drainStamina(Player player, double cost) {
        setStamina(player, getStamina(player) - cost);
    }

    public void addStamina(Player player, double amount) {
        setStamina(player, getStamina(player) + amount);
    }

    public boolean hasStamina(Player player, double amount) {
        return getStamina(player) >= amount;
    }

    public boolean isExhausted(Player player) {
        return exhaustedPlayers.contains(player.getUniqueId());
    }

    public double getMaxStamina() {
        return maxStamina;
    }

    public double getRegenAmout() {
        return regenAmout;
    }

    public double getExhaustionThreshold() {
        return exhaustionThreshold;
    }

    public void restorePlayer(Player player, double stamina, boolean exhausted) {
        UUID uuid = player.getUniqueId();
        double clamped = Math.max(0.0, Math.min(maxStamina, stamina));
        staminaMap.put(uuid, clamped);

        if (clamped <= 0.0 || (exhausted && clamped < exhaustionThreshold)) {
            exhaustedPlayers.add(uuid);
        } else {
            exhaustedPlayers.remove(uuid);
        }
    }

    public boolean isExhausted(UUID uuid) {
        return exhaustedPlayers.contains(uuid);
    }

    public Map<UUID, Double> getStaminaSnapshot() {
        return Map.copyOf(staminaMap);
    }

    public Set<UUID> getExhaustedSnapshot() {
        return Set.copyOf(exhaustedPlayers);
    }
}
