package com.partakith.commands;

import com.partakith.util.ConfigUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WarpCreateCommand implements CommandExecutor {

    private final ConfigUtil configUtil;
    private static final String BASE_PERM = "ossentials.command.warp";

    public WarpCreateCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can create warps.");
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("ossentials.command.warpcreate")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to create warps.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /warpcreate <name>");
            return true;
        }

        String warpName = args[0].toLowerCase(); // Store lowercase
        
        // Save the warp location
        configUtil.saveWarp(warpName, player.getLocation());
        
        // Dynamic permission for accessing the warp
        String accessPerm = BASE_PERM + "." + warpName; 

        player.sendMessage(ChatColor.GREEN + "Warp '" + ChatColor.GOLD + warpName + ChatColor.GREEN + "' created successfully!");
        player.sendMessage(ChatColor.YELLOW + "Access Permission: " + ChatColor.AQUA + accessPerm);
        
        return true;
    }
}
