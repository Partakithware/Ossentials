package com.partakith.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class FlyCommand implements CommandExecutor {

    private static final String SELF_PERM = "ossentials.command.fly";
    private static final String OTHERS_PERM = "ossentials.command.fly.others";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // --- 1. Handle command with arguments: /fly <player> ---
        if (args.length > 0) {
            // Check for 'others' permission
            if (!sender.hasPermission(OTHERS_PERM)) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to change other players' flight status.");
                return true;
            }

            // Find the target player
            Player target = Bukkit.getPlayer(args[0]);

            if (target == null || !target.isOnline()) {
                sender.sendMessage(ChatColor.RED + "Player '" + args[0] + "' is not online.");
                return true;
            }

            // Toggle flight for the target
            toggleFlight(target);

            // Notify sender and target
            String state = target.getAllowFlight() ? ChatColor.GREEN + "enabled" : ChatColor.RED + "disabled";
            sender.sendMessage(ChatColor.YELLOW + "Flight mode for " + ChatColor.GOLD + target.getName() + ChatColor.YELLOW + " " + state + ChatColor.YELLOW + ".");
            target.sendMessage(ChatColor.YELLOW + "Your flight mode was " + state + ChatColor.YELLOW + " by " + sender.getName() + ".");

            return true;
        } 
        
        // --- 2. Handle command without arguments: /fly (self) ---
        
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

        // Toggle flight for self
        toggleFlight(player);

        String state = player.getAllowFlight() ? ChatColor.GREEN + "enabled" : ChatColor.RED + "disabled";
        player.sendMessage(ChatColor.YELLOW + "Flight mode " + state + ChatColor.YELLOW + "!");

        return true;
    }
    
    /**
     * Toggles the flight state of a player.
     * @param p The player to affect.
     */
    private void toggleFlight(Player p) {
        if (p.getAllowFlight()) {
            p.setAllowFlight(false);
            p.setFlying(false); // Make sure they aren't currently flying when disabled
        } else {
            p.setAllowFlight(true);
            p.setFlying(true); // Automatically make them fly
        }
    }
}