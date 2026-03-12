package de.javakuba.aura;

import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AuraManager {

    private final AuraPlugin plugin;
    private final Set<UUID> activeAuras = new HashSet<>();

    public AuraManager(AuraPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean hasAura(Player player) {
        return activeAuras.contains(player.getUniqueId());
    }

    public void enableAura(Player player) {
        activeAuras.add(player.getUniqueId());
    }

    public void disableAura(Player player) {
        activeAuras.remove(player.getUniqueId());
    }

    public void removePlayer(UUID uuid) {
        activeAuras.remove(uuid);
    }

    public boolean isAllowed(Player player) {
        return plugin.getConfigManager().isAllowed(player.getName());
    }
}
