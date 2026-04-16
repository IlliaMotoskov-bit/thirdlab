package com.example.traveller.model;

public class BiomeReward {

    public enum Type { ITEM, COMMAND }

    private final Type type;

    private final String material;
    private final int amount;

    private final String command;

    public BiomeReward(String material, int amount) {
        this.type = Type.ITEM;
        this.material = material;
        this.amount = amount;
        this.command = null;
    }

    public BiomeReward(String command) {
        this.type = Type.COMMAND;
        this.command = command;
        this.material = null;
        this.amount = 0;
    }

    public Type getType()     { return type; }
    public String getMaterial() { return material; }
    public int getAmount()    { return amount; }
    public String getCommand() { return command; }
}
