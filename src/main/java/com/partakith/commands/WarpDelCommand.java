package com.partakith.commands;

import com.partakith.util.ConfigUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WarpDelCommand implements CommandExecutor {

    private final ConfigUtil configUtil;

    public WarpDelCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can delete warps.");
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("ossentials.command.warpdel")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to delete warps.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /warpdel <name>");
            return true;
        }

        String warpName = args[0].toLowerCase(); 

        // Delete the warp
        if (configUtil.deleteWarp(warpName)) {
            player.sendMessage(ChatColor.GREEN + "Warp '" + ChatColor.GOLD + warpName + ChatColor.GREEN + "' has been successfully deleted.");
        } else {
            player.sendMessage(ChatColor.RED + "Warp '" + ChatColor.GOLD + warpName + ChatColor.RED + "' was not found.");
        }
        
        return true;
    }
}