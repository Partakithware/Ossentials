package com.partakith.commands;

import com.partakith.util.ConfigUtil;
import com.partakith.util.ColorUtil; // NEW IMPORT
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NickCommand implements CommandExecutor {

    private final ConfigUtil configUtil;
    private static final String SELF_PERM = "ossentials.command.nick";
    private static final String OTHERS_PERM = "ossentials.command.nick.others";

    public NickCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player) && args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /nick <nickname> | /nick <player> <nickname>");
            return true;
        }

        // Determine target and nickname input
        Player target;
        String nickInput;

        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage: /nick <nickname> or /nick reset");
            return true;
        }

        if (args.length == 1) {
            // Self-nick or Self-reset: /nick <nickname> or /nick reset
            if (!(sender instanceof Player)) return true; // Already handled above
            
            target = (Player) sender;
            nickInput = args[0];

            if (!target.hasPermission(SELF_PERM)) {
                target.sendMessage(ChatColor.RED + "You do not have permission to set your own nickname.");
                return true;
            }

        } else { // args.length >= 2
            // Nick others: /nick <player> <nickname>
            if (!sender.hasPermission(OTHERS_PERM)) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to set others' nicknames.");
                return true;
            }

            target = Bukkit.getPlayer(args[0]);
            if (target == null || !target.isOnline()) {
                sender.sendMessage(ChatColor.RED + "Player '" + args[0] + "' is not online.");
                return true;
            }
            // Combine remaining args for multi-word nickname
            nickInput = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
        }

        // --- 1. Reset Nickname Logic ---
        if (nickInput.equalsIgnoreCase("reset")) {
            // Reset Display Name and Player List Name to true name
            target.setDisplayName(target.getName());
            target.setPlayerListName(target.getName());
            
            // Remove from config
            configUtil.removeNickname(target.getUniqueId());

            if (target.equals(sender)) {
                sender.sendMessage(ChatColor.YELLOW + "Your nickname has been " + ChatColor.RED + "reset.");
            } else {
                sender.sendMessage(ChatColor.YELLOW + "Reset nickname for " + ChatColor.GOLD + target.getName() + ChatColor.YELLOW + ".");
                target.sendMessage(ChatColor.YELLOW + "Your nickname was " + ChatColor.RED + "reset" + ChatColor.YELLOW + " by " + sender.getName() + ".");
            }
            return true;
        }

        // --- 2. Set Nickname Logic ---
        
        // ** FIX: Strip color codes and tags before checking length **
        String strippedNick = ColorUtil.stripColorCodes(nickInput);

        if (strippedNick.length() > 32) { 
            sender.sendMessage(ChatColor.RED + "Nickname cannot be longer than 32 characters (excluding color codes).");
            return true;
        }
        else if (strippedNick.length() < 3) { 
            sender.sendMessage(ChatColor.RED + "Nickname cannot be shorter than 3 characters (excluding color codes).");
            return true;
        }

        // Apply ALL colors and formatting using the ColorUtil utility
        String coloredNick = ColorUtil.translate(nickInput);
        
        // Update display name and player list name
        target.setDisplayName(coloredNick + ChatColor.RESET); // Reset ensures any suffix/prefix system works cleanly
        target.setPlayerListName(coloredNick + ChatColor.RESET);
        
        // Save to config (save the raw input)
        configUtil.saveNickname(target.getUniqueId(), nickInput);

        // 3. Send Confirmation
        if (target.equals(sender)) {
            sender.sendMessage(ChatColor.GREEN + "Nickname set to: " + coloredNick);
        } else {
            sender.sendMessage(ChatColor.GREEN + "Set nickname for " + ChatColor.GOLD + target.getName() + ChatColor.GREEN + " to: " + coloredNick);
            target.sendMessage(ChatColor.GREEN + "Your nickname was set to: " + coloredNick + ChatColor.GREEN + " by " + sender.getName());
        }

        return true;
    }
}