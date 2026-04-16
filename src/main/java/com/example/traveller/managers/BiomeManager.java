package com.example.traveller.managers;

import com.example.traveller.TravellerPlugin;
import com.example.traveller.model.BiomeEntry;
import com.example.traveller.model.BiomeReward;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;
import java.util.*;

public class BiomeManager {

    private final TravellerPlugin plugin;

    private final Map<String, BiomeEntry> biomeMap = new LinkedHashMap<>();

    public BiomeManager(TravellerPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        biomeMap.clear();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("biomes");
        if (section == null) {
            plugin.getLogger().warning("Секция 'biomes' отсутствует в config.yml!");
            return;
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection bs = section.getConfigurationSection(key);
            if (bs == null) continue;

            try {
                Biome.valueOf(key.toUpperCase());
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Неизвестный биом '" + key + "' — пропускаем.");
                continue;
            }

            String displayName = bs.getString("display-name", key);

            Material icon = Material.GRASS_BLOCK;
            String iconStr = bs.getString("icon", "GRASS_BLOCK");
            try { icon = Material.valueOf(iconStr.toUpperCase()); }
            catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Неверная иконка '" + iconStr + "' для биома " + key);
            }

            ConfigurationSection rs = bs.getConfigurationSection("reward");
            BiomeReward reward = null;
            if (rs != null) {
                String type = rs.getString("type", "ITEM").toUpperCase();
                if (type.equals("COMMAND")) {
                    reward = new BiomeReward(rs.getString("command", "say Hello"));
                } else {
                    String mat = rs.getString("material", "APPLE");
                    int amt = rs.getInt("amount", 1);
                    reward = new BiomeReward(mat, amt);
                }
            }

            String message = bs.getString("message", "Вы открыли биом " + displayName + "!");

            biomeMap.put(key.toUpperCase(), new BiomeEntry(key.toUpperCase(), displayName, icon, reward, message));
        }

        plugin.getLogger().info("BiomeManager: загружено " + biomeMap.size() + " биомов.");
    }

    public void reload() { load(); }

    public Optional<BiomeEntry> getEntry(String biomeKey) {
        return Optional.ofNullable(biomeMap.get(biomeKey.toUpperCase()));
    }

    public Collection<BiomeEntry> getAllEntries() {
        return Collections.unmodifiableCollection(biomeMap.values());
    }

    public int getTotalCount() {
        return biomeMap.size();
    }
}
