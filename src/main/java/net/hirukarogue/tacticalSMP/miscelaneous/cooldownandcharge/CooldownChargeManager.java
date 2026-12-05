package net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge;

import org.bukkit.Material;

import java.util.*;

public class CooldownChargeManager {
    public static final class ChargeConfig {
        public final Material visualMaterial;
        public final int maxCharges;
        public final long chargeDurationMs;
        public final long intervalMs;

        public ChargeConfig(Material visualMaterial, int maxCharges, long chargeDurationMs, long intervalMs) {
            this.visualMaterial = visualMaterial;
            this.maxCharges = Math.max(1, maxCharges);
            this.chargeDurationMs = Math.max(0L, chargeDurationMs);
            this.intervalMs = Math.max(0L, intervalMs);
        }
    }

    public static final class PlayerResourceState {
        public Material visualMaterial;
        public final Deque<Long> pendingChargeReadyAt = new ArrayDeque<>();
        public long intervalReadyAt = 0L;

        public void pruneExpired(long nowMs) {
            while (!pendingChargeReadyAt.isEmpty() && pendingChargeReadyAt.peekFirst() <= nowMs) {
                pendingChargeReadyAt.pollFirst();
            }
            if (intervalReadyAt <= nowMs) {
                intervalReadyAt = 0L;
            }
        }
    }

    public record ChargeResult(boolean allowed, int remainingCharges, long waitMs) {}

    private final Map<UUID, Map<String, PlayerResourceState>> states = new HashMap<>();

    public PlayerResourceState getState(UUID playerId, String resourceKey, Material visualMaterial, long nowMs) {
        PlayerResourceState state = states
                .computeIfAbsent(playerId, k -> new HashMap<>())
                .computeIfAbsent(resourceKey, k -> new PlayerResourceState());

        if (visualMaterial != null) {
            state.visualMaterial = visualMaterial;
        }
        state.pruneExpired(nowMs);
        return state;
    }

    public void startSimpleCooldown(UUID playerId, String resourceKey, Material visualMaterial, long durationMs, long nowMs) {
        if (durationMs <= 0L) {
            return;
        }
        PlayerResourceState state = getState(playerId, resourceKey, visualMaterial, nowMs);
        state.intervalReadyAt = Math.max(state.intervalReadyAt, nowMs + durationMs);
    }

    public ChargeResult consumeCharge(UUID playerId, String resourceKey, ChargeConfig config, long nowMs) {
        PlayerResourceState state = getState(playerId, resourceKey, config.visualMaterial, nowMs);

        int usedCharges = state.pendingChargeReadyAt.size();
        int availableCharges = config.maxCharges - usedCharges;

        // Sem cargas disponíveis: bloqueia e informa quanto falta para a próxima recarregar
        if (availableCharges <= 0) {
            long firstReadyAt = state.pendingChargeReadyAt.peekFirst();
            long waitMs = Math.max(50L, firstReadyAt - nowMs);
            return new ChargeResult(false, 0, waitMs);
        }

        // Consome 1 carga: agenda quando ela termina de recarregar
        long rechargeStartMs = state.pendingChargeReadyAt.isEmpty() ? nowMs : state.pendingChargeReadyAt.peekLast();
        long readyAtMs = rechargeStartMs + config.chargeDurationMs;
        state.pendingChargeReadyAt.addLast(readyAtMs);

        if (config.intervalMs > 0L) {
            state.intervalReadyAt = Math.max(state.intervalReadyAt, nowMs + config.intervalMs);
        }

        int remainingCharges = config.maxCharges - state.pendingChargeReadyAt.size();
        long visualCooldownMs;

        if (remainingCharges == 0) {
            visualCooldownMs = Math.max(config.intervalMs, state.pendingChargeReadyAt.peekFirst() - nowMs);
        } else {
            visualCooldownMs = config.intervalMs;
        }

        return new ChargeResult(true, remainingCharges, visualCooldownMs);
    }

    public void setPlayerStates(UUID playerId, Map<String, PlayerResourceState> loadedStates, long nowMs) {
        Map<String, PlayerResourceState> cleanMap = new HashMap<>();
        if (loadedStates != null) {
            for (Map.Entry<String, PlayerResourceState> entry : loadedStates.entrySet()) {
                PlayerResourceState state = entry.getValue();
                if (state != null) {
                    state.pruneExpired(nowMs);
                    if (!state.pendingChargeReadyAt.isEmpty() || state.intervalReadyAt > nowMs) {
                        cleanMap.put(entry.getKey(), state);
                    }
                }
            }
        }
        if (cleanMap.isEmpty()) {
            states.remove(playerId);
        } else {
            states.put(playerId, cleanMap);
        }
    }

    public Map<String, PlayerResourceState> getAllForPlayer(UUID playerId, long nowMs) {
        Map<String, PlayerResourceState> map = states.get(playerId);
        if (map == null) {
            return Map.of();
        }
        for (PlayerResourceState state : map.values()) {
            state.pruneExpired(nowMs);
        }
        return map;
    }

    public void removePlayer(UUID playerId) {
        states.remove(playerId);
    }

    public static int msToTicks(long ms) {
        if (ms <= 0L) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(ms / 50.0));
    }
}
