package de.javakuba.aura;

import org.bukkit.plugin.java.JavaPlugin;

public class AuraPlugin extends JavaPlugin {

    private static AuraPlugin instance;
    private AuraManager auraManager;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        configManager = new ConfigManager(this);
        auraManager = new AuraManager(this);

        getCommand("aura").setExecutor(new AuraCommand(this));
        getServer().getPluginManager().registerEvents(new AuraListener(this), this);

        getLogger().info("AuraPlugin enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("AuraPlugin disabled!");
    }

    public static AuraPlugin getInstance() {
        return instance;
    }

    public AuraManager getAuraManager() {
        return auraManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
