package com.example.traveller.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerProgress {

    private final UUID uuid;
    private String playerName;

    private final Set<String> visitedBiomes = new HashSet<>();

    public PlayerProgress(UUID uuid, String playerName) {
        this.uuid = uuid;
        this.playerName = playerName;
    }

    public boolean visit(String biomeKey) {
        return visitedBiomes.add(biomeKey);
    }

    public boolean hasVisited(String biomeKey) {
        return visitedBiomes.contains(biomeKey);
    }

    public int getVisitedCount() {
        return visitedBiomes.size();
    }

    public Set<String> getVisitedBiomes() {
        return Collections.unmodifiableSet(visitedBiomes);
    }

    public void addVisited(String biomeKey) {
        visitedBiomes.add(biomeKey);
    }

    public UUID getUuid()          { return uuid; }
    public String getPlayerName()  { return playerName; }
    public void setPlayerName(String name) { this.playerName = name; }
}
