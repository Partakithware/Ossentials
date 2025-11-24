package com.partakith.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class FeedCommand implements CommandExecutor {

    private static final String SELF_PERM = "ossentials.command.feed";
    private static final String OTHERS_PERM = "ossentials.command.feed.others";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        
        // --- 1. Handle command with arguments: /feed <player> ---
        if (args.length > 0) {
            // Check for 'others' permission
            if (!sender.hasPermission(OTHERS_PERM)) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to feed other players.");
                return true;
            }

            // Find the target player
            Player target = Bukkit.getPlayer(args[0]);

            if (target == null || !target.isOnline()) {
                sender.sendMessage(ChatColor.RED + "Player '" + args[0] + "' is not online.");
                return true;
            }
            
            // Feed the target
            target.setFoodLevel(20);
            target.setSaturation(20.0f);

            // Notify sender and target
            sender.sendMessage(ChatColor.YELLOW + "You fed " + ChatColor.GOLD + target.getName() + ChatColor.YELLOW + ".");
            target.sendMessage(ChatColor.YELLOW + "Your hunger has been restored by " + sender.getName() + ".");

            return true;
        } 
        
        // --- 2. Handle command without arguments: /feed (self) ---
        
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Usage: /" + label + " <player>");
            return true;
        }

        Player player = (Player) sender;

        // Check for 'self' permission
        if (!player.hasPermission(SELF_PERM)) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use /" + label + ".");
            return true;
        }

        // Feed self
        player.setFoodLevel(20);
        player.setSaturation(20.0f);
        
        player.sendMessage(ChatColor.GREEN + "Your hunger has been restored!");

        return true;
    }
}