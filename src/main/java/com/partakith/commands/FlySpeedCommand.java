package com.partakith.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter; // New Import
import org.bukkit.entity.Player;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class FlySpeedCommand implements CommandExecutor, TabCompleter { // UPDATED Class Definition

    private static final String SELF_PERM = "ossentials.command.flyspeed";
    private static final String OTHERS_PERM = "ossentials.command.flyspeed.others";

    // ... (onCommand method remains EXACTLY the same as the previous response) ...
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // ... (Your existing, corrected onCommand logic goes here) ...
        
        Player targetPlayer = null;
        String speedString;
        
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage: /" + label + " <1-10> [player]");
            return true;
        }

        // Determine if target player is specified
        if (args.length == 2) {
            // Check for 'others' permission
            if (!sender.hasPermission(OTHERS_PERM)) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to change other players' fly speed.");
                return true;
            }
            targetPlayer = Bukkit.getPlayer(args[1]);
            speedString = args[0];
            
            if (targetPlayer == null || !targetPlayer.isOnline()) {
                sender.sendMessage(ChatColor.RED + "Player '" + args[1] + "' is not online.");
                return true;
            }

        } else if (args.length == 1) {
            // Self command: /flyspeed <1-10>
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "Usage: /" + label + " <1-10> [player]");
                return true;
            }
            targetPlayer = (Player) sender;
            speedString = args[0];

            // Check for 'self' permission
            if (!targetPlayer.hasPermission(SELF_PERM)) {
                targetPlayer.sendMessage(ChatColor.RED + "You do not have permission to use /" + label + ".");
                return true;
            }
        } else {
            sender.sendMessage(ChatColor.RED + "Usage: /" + label + " <1-10> [player]");
            return true;
        }

        // 1. Parse Speed
        int speed;
        try {
            speed = Integer.parseInt(speedString);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Speed must be a number between 1 and 10.");
            return true;
        }

        if (speed < 1 || speed > 10) {
            sender.sendMessage(ChatColor.RED + "Speed must be between 1 and 10.");
            return true;
        }
        
        // 2. Calculate Bukkit float speed (0.1 to 1.0)
        float bukkitSpeed = (float) speed / 10.0f;
        
        // 3. Apply Speed
        targetPlayer.setFlySpeed(bukkitSpeed);

        // 4. Send Confirmation Messages
        String state = ChatColor.GOLD + String.valueOf(speed) + ChatColor.YELLOW + " (" + bukkitSpeed + ")";

        if (targetPlayer.equals(sender)) {
            targetPlayer.sendMessage(ChatColor.YELLOW + "Your fly speed has been set to " + state + ".");
        } else {
            sender.sendMessage(ChatColor.YELLOW + "Set " + ChatColor.GOLD + targetPlayer.getName() + ChatColor.YELLOW + "'s fly speed to " + state + ".");
            targetPlayer.sendMessage(ChatColor.YELLOW + "Your fly speed was set to " + state + ChatColor.YELLOW + " by " + sender.getName() + ".");
        }

        return true;
    }


    // --- TabCompleter Implementation (NEW) ---
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            // Argument 1: Suggest speed levels (1-10)
            return List.of("1", "2", "3", "5", "7", "10").stream()
                       .filter(s -> s.startsWith(args[0]))
                       .collect(Collectors.toList());
        }

        if (args.length == 2 && sender.hasPermission(OTHERS_PERM)) {
            // Argument 2: Suggest player names, but only if the sender has the 'others' permission
            String partialName = args[1].toLowerCase();
            
            return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(partialName))
                        .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }
}