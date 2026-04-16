package com.example.traveller;

import com.example.traveller.commands.TravellerCommand;
import com.example.traveller.data.DataManager;
import com.example.traveller.listeners.BiomeListener;
import com.example.traveller.managers.BiomeManager;
import org.bukkit.plugin.java.JavaPlugin;

public class TravellerPlugin extends JavaPlugin {

    private static TravellerPlugin instance;

    private DataManager dataManager;
    private BiomeManager biomeManager;
    private BiomeListener biomeListener;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.dataManager  = new DataManager(this);
        this.biomeManager = new BiomeManager(this);

        dataManager.load();

        this.biomeListener = new BiomeListener(this);
        getServer().getPluginManager().registerEvents(biomeListener, this);

        biomeListener.startAllOnline();

        TravellerCommand cmd = new TravellerCommand(this);
        getCommand("traveller").setExecutor(cmd);
        getCommand("traveller").setTabCompleter(cmd);

        getLogger().info("Traveller Plugin запущен!");
    }

    @Override
    public void onDisable() {
        if (biomeListener != null) biomeListener.stopAll();
        if (dataManager   != null) dataManager.save();
        getLogger().info("Traveller: данные сохранены.");
    }

    public void reload() {
        reloadConfig();
        biomeManager.reload();
        biomeListener.stopAll();
        biomeListener.startAllOnline();
        getLogger().info("Traveller: конфигурация перезагружена.");
    }

    public static TravellerPlugin getInstance() { return instance; }
    public DataManager   getDataManager()  { return dataManager; }
    public BiomeManager  getBiomeManager() { return biomeManager; }
}
