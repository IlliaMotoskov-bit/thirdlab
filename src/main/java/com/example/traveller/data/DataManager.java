package com.example.traveller.data;

import com.example.traveller.TravellerPlugin;
import com.example.traveller.model.PlayerProgress;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class DataManager {

    private final TravellerPlugin plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;

    private final Map<UUID, PlayerProgress> cache = new HashMap<>();

    public DataManager(TravellerPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data/progress.yml");
    }

    public void load() {
        if (!dataFile.exists()) {
            dataFile.getParentFile().mkdirs();
            try { dataFile.createNewFile(); }
            catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Не удалось создать файл данных!", e);
            }
        }

        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        cache.clear();

        var section = dataConfig.getConfigurationSection("players");
        if (section == null) return;

        for (String uuidStr : section.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                String name = dataConfig.getString("players." + uuidStr + ".name", "Unknown");
                List<String> visited = dataConfig.getStringList("players." + uuidStr + ".visited");

                PlayerProgress progress = new PlayerProgress(uuid, name);
                visited.forEach(progress::addVisited);
                cache.put(uuid, progress);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Некорректный UUID: " + uuidStr);
            }
        }

        plugin.getLogger().info("DataManager: загружен прогресс " + cache.size() + " игроков.");
    }

    public void save() {
        dataConfig.set("players", null);

        for (Map.Entry<UUID, PlayerProgress> entry : cache.entrySet()) {
            String path = "players." + entry.getKey();
            PlayerProgress p = entry.getValue();
            dataConfig.set(path + ".name", p.getPlayerName());
            dataConfig.set(path + ".visited", new ArrayList<>(p.getVisitedBiomes()));
        }

        try { dataConfig.save(dataFile); }
        catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Не удалось сохранить прогресс!", e);
        }
    }

    public PlayerProgress getOrCreate(Player player) {
        return cache.computeIfAbsent(
                player.getUniqueId(),
                uuid -> new PlayerProgress(uuid, player.getName())
        );
    }

    public List<PlayerProgress> getTopPlayers(int limit) {
        return cache.values().stream()
                .sorted(Comparator.comparingInt(PlayerProgress::getVisitedCount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
}
