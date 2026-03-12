package de.javakuba.aura;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {

    private final AuraPlugin plugin;
    private List<String> allowedPlayers;
    private double pushRadius;
    private double pushStrength;

    // javakuba always has access, hardcoded as the owner
    private static final String OWNER = "javakuba";

    public ConfigManager(AuraPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        allowedPlayers = new ArrayList<>(config.getStringList("allowed-players"));

        // Make sure owner is always in the list
        if (!allowedPlayers.contains(OWNER)) {
            allowedPlayers.add(OWNER);
        }

        pushRadius = config.getDouble("push-radius", 2.0);
        pushStrength = config.getDouble("push-strength", 0.8);
    }

    public void save() {
        plugin.getConfig().set("allowed-players", allowedPlayers);
        plugin.saveConfig();
    }

    public boolean isAllowed(String playerName) {
        return playerName.equalsIgnoreCase(OWNER) ||
               allowedPlayers.stream().anyMatch(p -> p.equalsIgnoreCase(playerName));
    }

    public void addPlayer(String playerName) {
        if (!isAllowed(playerName)) {
            allowedPlayers.add(playerName);
            save();
        }
    }

    public boolean removePlayer(String playerName) {
        if (playerName.equalsIgnoreCase(OWNER)) {
            return false; // Can't remove the owner
        }
        boolean removed = allowedPlayers.removeIf(p -> p.equalsIgnoreCase(playerName));
        if (removed) save();
        return removed;
    }

    public List<String> getAllowedPlayers() {
        return new ArrayList<>(allowedPlayers);
    }

    public double getPushRadius() {
        return pushRadius;
    }

    public double getPushStrength() {
        return pushStrength;
    }

    public String getOwner() {
        return OWNER;
    }
}
