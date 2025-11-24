package com.partakith.commands;

import com.partakith.data.Home;
import com.partakith.util.HomeDataUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import java.util.*;
import java.util.stream.Collectors;

public class HomeCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use homes.");
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("ossentials.command.home")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use /" + label + ".");
            return true;
        }

        if (args.length == 0) {
            Map<String, Home> homes = HomeDataUtil.loadHomes(player);
            if (homes.isEmpty()) {
                player.sendMessage(ChatColor.RED + "You have no homes set. Use /sethome <name>.");
            } else {
                String homeList = homes.keySet().stream()
                                       .collect(Collectors.joining(ChatColor.GRAY + ", " + ChatColor.GOLD));
                player.sendMessage(ChatColor.YELLOW + "Your homes: " + ChatColor.GOLD + homeList);
            }
            return true;
        }

        String homeName = args[0].toLowerCase();
        Map<String, Home> homes = HomeDataUtil.loadHomes(player);
        Home home = homes.get(homeName);

        if (home == null) {
            player.sendMessage(ChatColor.RED + "Home '" + ChatColor.GOLD + homeName + ChatColor.RED + "' not found.");
            return true;
        }

        Location location = home.toLocation();
        if (location == null) {
            player.sendMessage(ChatColor.RED + "The world for home '" + ChatColor.GOLD + homeName + ChatColor.RED + "' is not loaded!");
            return true;
        }

        // Teleport the player
        player.teleport(location);
        player.sendMessage(ChatColor.GREEN + "Teleported to home: " + ChatColor.GOLD + homeName);

        return true;
    }
    
    // --- Tab Completer Implementation ---

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player)) {
            return Collections.emptyList();
        }
        
        // Only provide completions for the first argument (home name)
        if (args.length == 1) {
            Player player = (Player) sender;
            Map<String, Home> homes = HomeDataUtil.loadHomes(player);
            String partialName = args[0].toLowerCase();
            
            // Filter and return home names that start with the partial input
            return homes.keySet().stream()
                        .filter(name -> name.startsWith(partialName))
                        .sorted()
                        .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }
}