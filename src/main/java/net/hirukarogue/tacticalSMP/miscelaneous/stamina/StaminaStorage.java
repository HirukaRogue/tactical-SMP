package net.hirukarogue.tacticalSMP.miscelaneous.stamina;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class StaminaStorage {
    public record PlayerStaminaData(double stamina, boolean exhausted) {}

    private final File file;
    private final YamlConfiguration config;

    private final StaminaSystem system;

    public StaminaStorage(JavaPlugin plugin, StaminaSystem system) {
        this.file = new File(plugin.getDataFolder(), "stamina.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
        this.system = system;
    }

    public PlayerStaminaData loadPlayer(UUID uuid) {
        String path = "players." + uuid;
        if (!config.contains(path)) {
            return new PlayerStaminaData(system.getMaxStamina(), false);
        }

        double stamina = config.getDouble(path + ".stamina", system.getMaxStamina());
        boolean exhausted = config.getBoolean(path + ".exhausted", false);
        return new PlayerStaminaData(stamina, exhausted);
    }

    public void savePlayer(UUID uuid, double stamina, boolean exhausted) {
        String path = "players." + uuid;
        config.set(path + ".stamina", stamina);
        config.set(path + ".exhausted", exhausted);
        saveFile();
    }

    public void saveAll(Map<UUID, Double> staminaMap, Set<UUID> exhaustedPlayers) {
        ConfigurationSection playersSection = config.createSection("players");

        for (Map.Entry<UUID, Double> entry : staminaMap.entrySet()) {
            UUID uuid = entry.getKey();
            String key = uuid.toString();
            playersSection.set(key + ".stamina", entry.getValue());
            playersSection.set(key + ".exhausted", exhaustedPlayers.contains(uuid));
        }

        saveFile();
    }

    public Map<UUID, PlayerStaminaData> loadAll() {
        Map<UUID, PlayerStaminaData> loaded = new HashMap<>();
        ConfigurationSection playersSection = config.getConfigurationSection("players");
        if (playersSection == null) {
            return loaded;
        }

        for (String key : playersSection.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                double stamina = playersSection.getDouble(key + ".stamina", system.getMaxStamina());
                boolean exhausted = playersSection.getBoolean(key + ".exhausted", false);
                loaded.put(uuid, new PlayerStaminaData(stamina, exhausted));
            } catch (IllegalArgumentException ignored) {
                // Ignora chaves inválidas caso existam no YAML
            }
        }
        return loaded;
    }

    private void saveFile() {
        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
