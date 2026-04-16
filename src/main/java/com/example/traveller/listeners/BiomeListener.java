package com.example.traveller.listeners;

import com.example.traveller.TravellerPlugin;
import com.example.traveller.model.BiomeEntry;
import com.example.traveller.model.BiomeReward;
import com.example.traveller.model.PlayerProgress;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BiomeListener implements Listener {

    private final TravellerPlugin plugin;
    private final Map<UUID, String> lastBiome = new HashMap<>();
    private final Map<UUID, BukkitTask> tasks = new HashMap<>();

    public BiomeListener(TravellerPlugin plugin) {
        this.plugin = plugin;
    }


    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getDataManager().getOrCreate(player); 
        startTracking(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stopTracking(event.getPlayer().getUniqueId());
        plugin.getDataManager().save(); 
    }

    public void startTracking(Player player) {
        stopTracking(player.getUniqueId()); 

        int interval = plugin.getConfig().getInt("check-interval", 60);

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }
                checkBiome(player);
            }
        }.runTaskTimer(plugin, interval, interval);

        tasks.put(player.getUniqueId(), task);
    }

    public void stopTracking(UUID uuid) {
        BukkitTask task = tasks.remove(uuid);
        if (task != null) task.cancel();
        lastBiome.remove(uuid);
    }

    public void startAllOnline() {
        plugin.getServer().getOnlinePlayers().forEach(this::startTracking);
    }

    public void stopAll() {
        tasks.values().forEach(BukkitTask::cancel);
        tasks.clear();
        lastBiome.clear();
    }

    private void checkBiome(Player player) {
        Biome biome = player.getLocation().getBlock().getBiome();
        String biomeKey = biome.name(); 

        String prev = lastBiome.get(player.getUniqueId());

        if (biomeKey.equals(prev)) return;

        lastBiome.put(player.getUniqueId(), biomeKey);

        plugin.getBiomeManager().getEntry(biomeKey).ifPresent(entry -> {
            PlayerProgress progress = plugin.getDataManager().getOrCreate(player);

            if (progress.visit(biomeKey)) {
                onFirstVisit(player, entry, progress);
                plugin.getDataManager().save();
            }
        });
    }


    private void onFirstVisit(Player player, BiomeEntry entry, PlayerProgress progress) {
        player.sendMessage(entry.getMessage());

        if (plugin.getConfig().getBoolean("sounds-enabled", true)) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }

        if (plugin.getConfig().getBoolean("particles-enabled", true)) {
            player.getWorld().spawnParticle(
                    Particle.TOTEM, player.getLocation().add(0, 1, 0),
                    60, 0.5, 1.0, 0.5, 0.3
            );
        }

        giveReward(player, entry);

        int total = plugin.getBiomeManager().getTotalCount();
        if (progress.getVisitedCount() >= total) {
            String allDone = plugin.getConfig()
                    .getString("messages.all-biomes-done", "Все биомы открыты!")
                    .replace("", "");
            plugin.getServer().broadcastMessage(
                    "[Traveller] " + player.getName() + " исследовал все биомы!"
            );
            player.sendMessage(allDone);
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 0.5f);
        }
    }

    private void giveReward(Player player, BiomeEntry entry) {
        BiomeReward reward = entry.getReward();
        if (reward == null) return;

        switch (reward.getType()) {
            case ITEM -> {
                try {
                    Material mat = Material.valueOf(reward.getMaterial().toUpperCase());
                    ItemStack item = new ItemStack(mat, reward.getAmount());

                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setLore(List.of(
                                "Награда за открытие биома:",
                                entry.getDisplayName()
                        ));
                        item.setItemMeta(meta);
                    }

                    Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
                    overflow.values().forEach(leftover ->
                            player.getWorld().dropItemNaturally(player.getLocation(), leftover)
                    );
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Неверный материал в награде биома" +
                            entry.getBiomeKey() + ": " + reward.getMaterial());
                }
            }
            case COMMAND -> {
                String cmd = reward.getCommand().replace("%player%", player.getName());
                plugin.getServer().dispatchCommand(plugin.getServer().getConsoleSender(), cmd);
            }
        }
    }
}
