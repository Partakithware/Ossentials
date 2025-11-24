package com.partakith.commands;

import com.partakith.util.ConfigUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class KitDeleteCommand implements CommandExecutor {

    private final ConfigUtil configUtil;

    public KitDeleteCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Admin permission check
        if (!sender.hasPermission("ossentials.command.kitdelete")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to delete kits.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage: /kitdelete <name>");
            return true;
        }

        String kitName = args[0].toLowerCase();
        
        // Delete the kit
        if (configUtil.deleteKit(kitName)) {
            sender.sendMessage(ChatColor.GREEN + "Kit '" + ChatColor.GOLD + kitName + ChatColor.GREEN + "' has been successfully deleted.");
        } else {
            sender.sendMessage(ChatColor.RED + "Kit '" + ChatColor.GOLD + kitName + ChatColor.RED + "' was not found.");
        }
        
        return true;
    }
}