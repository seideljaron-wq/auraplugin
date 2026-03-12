package de.javakuba.aura;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.util.Vector;

public class AuraListener implements Listener {

    private final AuraPlugin plugin;

    public AuraListener(AuraPlugin plugin) {
        this.plugin = plugin;
        startPushTask();
    }

    private void startPushTask() {
        // Run every 5 ticks (4 times per second) to check for nearby players
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            AuraManager auraManager = plugin.getAuraManager();
            double radius = plugin.getConfigManager().getPushRadius();
            double strength = plugin.getConfigManager().getPushStrength();

            for (Player auraPlayer : Bukkit.getOnlinePlayers()) {
                if (!auraManager.hasAura(auraPlayer)) continue;

                for (Player nearby : Bukkit.getOnlinePlayers()) {
                    if (nearby.equals(auraPlayer)) continue;
                    if (!nearby.getWorld().equals(auraPlayer.getWorld())) continue;

                    double distance = nearby.getLocation().distance(auraPlayer.getLocation());

                    if (distance <= radius && distance > 0.1) {
                        // Calculate direction: away from auraPlayer
                        Vector direction = nearby.getLocation().toVector()
                                .subtract(auraPlayer.getLocation().toVector())
                                .normalize();

                        // Scale push strength (weaker the further away, stronger the closer)
                        double scale = strength * (1.0 - (distance / (radius * 2)));
                        direction.multiply(Math.max(scale, 0.3));
                        direction.setY(Math.max(direction.getY(), 0.2)); // small upward kick

                        nearby.setVelocity(direction);
                    }
                }
            }
        }, 0L, 5L);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getAuraManager().removePlayer(event.getPlayer().getUniqueId());
    }
}
