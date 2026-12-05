package net.hirukarogue.tacticalSMP.miscelaneous.cooldownandcharge;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChargeStorage {
    private static final class SavedPlayerData {
        long savedAtMs;
        Map<String, CooldownChargeManager.PlayerResourceState> resources = new HashMap<>();
    }

    private final JavaPlugin plugin;
    private final File folder;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ChargeStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "cooldowns_and_charges");
        if (!folder.exists() && !folder.mkdirs()) {
            plugin.getLogger().warning("Could not create cooldown and charges storage folder");
        }
    }

    private File getPlayerFile(UUID playerId) {
        return new File(folder, playerId.toString() + ".json");
    }

    public void savePlayer(UUID playerID, CooldownChargeManager manager) {
        long nowMS = System.currentTimeMillis();
        Map<String, CooldownChargeManager.PlayerResourceState> active = manager.getAllForPlayer(playerID, nowMS);
        File file = getPlayerFile(playerID);

        if (active.isEmpty()) {
            if (file.exists() && !file.delete()) {
                plugin.getLogger().warning("Could not delete empty cooldown file for " + playerID);
            }

            return;
        }

        SavedPlayerData data = new SavedPlayerData();
        data.savedAtMs = nowMS;
        data.resources.putAll(active);

        try(Writer writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save cooldown data for " + playerID + ": " + e.getMessage());
        }
    }

    public void loadPlayer(UUID playerID, CooldownChargeManager manager) {
        File file = getPlayerFile(playerID);
        long nowMS = System.currentTimeMillis();

        if (!file.exists()) {
            return;
        }

        try(Reader reader = new FileReader(file)) {
            SavedPlayerData data = gson.fromJson(reader, SavedPlayerData.class);
            if (data != null && data.resources != null) {
                manager.setPlayerStates(playerID, data.resources, nowMS);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load cooldown data for " + playerID + ": " + e.getMessage());
        }
    }
}
