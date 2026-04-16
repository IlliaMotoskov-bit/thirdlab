package com.example.traveller.model;

import org.bukkit.Material;

public class BiomeEntry {

    private final String biomeKey;       
    private final String displayName;    
    private final Material icon;         
    private final BiomeReward reward;
    private final String message;

    public BiomeEntry(String biomeKey, String displayName, Material icon,
                      BiomeReward reward, String message) {
        this.biomeKey = biomeKey;
        this.displayName = displayName;
        this.icon = icon;
        this.reward = reward;
        this.message = message;
    }

    public String getBiomeKey()    { return biomeKey; }
    public String getDisplayName() { return displayName.replace("&", "§"); }
    public Material getIcon()      { return icon; }
    public BiomeReward getReward() { return reward; }
    public String getMessage()     { return message.replace("&", "§"); }
}
