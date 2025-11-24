package com.partakith.commands;

import com.partakith.util.ConfigUtil;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class KitDelayCommand implements CommandExecutor, TabCompleter {
    
    private final ConfigUtil configUtil;

    public KitDelayCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Admin permission check
        if (!sender.hasPermission("ossentials.command.kitdelay")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to set kit delays.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /kitdelay <kitname> <hours>.<minutes> (e.g., 2.30 for 2h 30m)");
            return true;
        }

        String kitName = args[0].toLowerCase();
        
        // 1. Validate kit existence
        if (configUtil.loadKitContents(kitName) == null) {
            sender.sendMessage(ChatColor.RED + "Kit '" + kitName + "' does not exist.");
            return true;
        }

        // 2. Parse time format H.M
        String[] timeParts = args[1].split("\\.");
        if (timeParts.length != 2) {
            sender.sendMessage(ChatColor.RED + "Invalid time format. Use <hours>.<minutes>.");
            return true;
        }

        long hours;
        long minutes;
        try {
            hours = Long.parseLong(timeParts[0]);
            minutes = Long.parseLong(timeParts[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Hours and minutes must be valid numbers.");
            return true;
        }
        
        if (hours < 0 || minutes < 0 || minutes >= 60) {
            sender.sendMessage(ChatColor.RED + "Invalid time range. Minutes must be 0-59.");
            return true;
        }

        // 3. Calculate total seconds
        long totalSeconds = TimeUnit.HOURS.toSeconds(hours) + TimeUnit.MINUTES.toSeconds(minutes);
        
        // 4. Update the kit cooldown in the config
        configUtil.saveKit(kitName, Bukkit.createInventory(null, 9), totalSeconds); // Use placeholder inventory to keep existing items
        
        sender.sendMessage(ChatColor.GREEN + "Cooldown for kit '" + ChatColor.GOLD + kitName + ChatColor.GREEN + "' set to " + 
                           ChatColor.AQUA + hours + "h " + minutes + "m" + ChatColor.GREEN + ".");

        return true;
    }

    // --- Tab Completer Implementation ---
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            // Suggest kit names
            String partialName = args[0].toLowerCase();
            return configUtil.getKitNames().stream()
                        .filter(name -> name.startsWith(partialName))
                        .sorted()
                        .collect(Collectors.toList());
        } else if (args.length == 2 && sender instanceof Player) {
            // Suggest time format (e.g., 2.30 for 2h 30m)
            return List.of("1.00", "12.00", "24.00", "0.30").stream()
                       .filter(s -> s.startsWith(args[1]))
                       .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}