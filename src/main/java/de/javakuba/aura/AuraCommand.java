package de.javakuba.aura;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AuraCommand implements CommandExecutor, TabCompleter {

    private final AuraPlugin plugin;

    public AuraCommand(AuraPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;
        AuraManager auraManager = plugin.getAuraManager();
        ConfigManager configManager = plugin.getConfigManager();

        // No args -> toggle or show usage
        if (args.length == 0) {
            if (!auraManager.isAllowed(player)) {
                player.sendMessage(ChatColor.RED + "You don't have permission to use /aura.");
                return true;
            }
            // Toggle
            if (auraManager.hasAura(player)) {
                auraManager.disableAura(player);
                player.sendMessage(ChatColor.GOLD + "✦ " + ChatColor.RED + "Aura " + ChatColor.GRAY + "deactivated.");
            } else {
                auraManager.enableAura(player);
                player.sendMessage(ChatColor.GOLD + "✦ " + ChatColor.GREEN + "Aura " + ChatColor.GRAY + "activated.");
            }
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "on": {
                if (!auraManager.isAllowed(player)) {
                    player.sendMessage(ChatColor.RED + "You don't have permission to use /aura.");
                    return true;
                }
                auraManager.enableAura(player);
                player.sendMessage(ChatColor.GOLD + "✦ " + ChatColor.GREEN + "Aura " + ChatColor.GRAY + "activated.");
                break;
            }
            case "off": {
                if (!auraManager.isAllowed(player)) {
                    player.sendMessage(ChatColor.RED + "You don't have permission to use /aura.");
                    return true;
                }
                auraManager.disableAura(player);
                player.sendMessage(ChatColor.GOLD + "✦ " + ChatColor.RED + "Aura " + ChatColor.GRAY + "deactivated.");
                break;
            }
            case "add": {
                if (!isAdmin(player)) {
                    player.sendMessage(ChatColor.RED + "You don't have permission for this.");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage(ChatColor.YELLOW + "Usage: /aura add <player>");
                    return true;
                }
                String targetName = args[1].startsWith("@") ? args[1].substring(1) : args[1];
                if (configManager.isAllowed(targetName)) {
                    player.sendMessage(ChatColor.YELLOW + targetName + " already has aura access.");
                    return true;
                }
                configManager.addPlayer(targetName);
                player.sendMessage(ChatColor.GREEN + "✔ " + ChatColor.GRAY + targetName
                        + ChatColor.GREEN + " now has aura access.");
                // Notify the target if online
                Player target = Bukkit.getPlayerExact(targetName);
                if (target != null) {
                    target.sendMessage(ChatColor.GOLD + "✦ " + ChatColor.GRAY + "You were granted aura access by "
                            + ChatColor.AQUA + player.getName() + ChatColor.GRAY + ".");
                }
                break;
            }
            case "remove": {
                if (!isAdmin(player)) {
                    player.sendMessage(ChatColor.RED + "You don't have permission for this.");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage(ChatColor.YELLOW + "Usage: /aura remove <player>");
                    return true;
                }
                String targetName = args[1].startsWith("@") ? args[1].substring(1) : args[1];
                if (targetName.equalsIgnoreCase(configManager.getOwner())) {
                    player.sendMessage(ChatColor.RED + "You cannot remove the owner's aura access.");
                    return true;
                }
                boolean removed = configManager.removePlayer(targetName);
                if (removed) {
                    player.sendMessage(ChatColor.RED + "✖ " + ChatColor.GRAY + targetName
                            + ChatColor.RED + "'s aura access was removed.");
                    // Disable their active aura if online
                    Player target = Bukkit.getPlayerExact(targetName);
                    if (target != null) {
                        plugin.getAuraManager().disableAura(target);
                        target.sendMessage(ChatColor.RED + "✖ " + ChatColor.GRAY + "Your aura access was removed by "
                                + ChatColor.AQUA + player.getName() + ChatColor.GRAY + ".");
                    }
                } else {
                    player.sendMessage(ChatColor.YELLOW + targetName + " doesn't have aura access.");
                }
                break;
            }
            case "reload": {
                if (!isAdmin(player)) {
                    player.sendMessage(ChatColor.RED + "You don't have permission for this.");
                    return true;
                }
                configManager.load();
                player.sendMessage(ChatColor.GREEN + "✔ " + ChatColor.GRAY + "AuraPlugin config reloaded.");
                break;
            }
            case "list": {
                if (!isAdmin(player)) {
                    player.sendMessage(ChatColor.RED + "You don't have permission for this.");
                    return true;
                }
                List<String> allowed = configManager.getAllowedPlayers();
                player.sendMessage(ChatColor.GOLD + "--- Aura Access List ---");
                if (allowed.isEmpty()) {
                    player.sendMessage(ChatColor.GRAY + "  (nobody)");
                } else {
                    for (String name : allowed) {
                        boolean isOwner = name.equalsIgnoreCase(configManager.getOwner());
                        player.sendMessage(ChatColor.GRAY + "  - " + ChatColor.AQUA + name
                                + (isOwner ? ChatColor.YELLOW + " [Owner]" : ""));
                    }
                }
                break;
            }
            default: {
                player.sendMessage(ChatColor.YELLOW + "Usage: /aura [on|off|add|remove|list|reload]");
                break;
            }
        }

        return true;
    }

    private boolean isAdmin(Player player) {
        return player.getName().equalsIgnoreCase(plugin.getConfigManager().getOwner())
                || player.hasPermission("aura.admin");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player)) return new ArrayList<>();
        Player player = (Player) sender;

        if (args.length == 1) {
            List<String> subs = new ArrayList<>(Arrays.asList("on", "off"));
            if (isAdmin(player)) {
                subs.addAll(Arrays.asList("add", "remove", "list", "reload"));
            }
            List<String> result = new ArrayList<>();
            for (String s : subs) {
                if (s.startsWith(args[0].toLowerCase())) result.add(s);
            }
            return result;
        }

        if (args.length == 2 && (args[0].equalsIgnoreCase("add") || args[0].equalsIgnoreCase("remove"))) {
            List<String> names = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                    names.add(p.getName());
                }
            }
            return names;
        }

        return new ArrayList<>();
    }
}
