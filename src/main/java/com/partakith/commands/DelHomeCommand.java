package com.partakith.commands;

import com.partakith.data.Home;
import com.partakith.util.HomeDataUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.Map;

public class DelHomeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can delete homes.");
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("ossentials.command.delhome")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use /" + label + ".");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /delhome <name>");
            return true;
        }

        String homeName = args[0].toLowerCase();
        Map<String, Home> homes = HomeDataUtil.loadHomes(player);

        // 1. Check if the home exists
        if (!homes.containsKey(homeName)) {
            player.sendMessage(ChatColor.RED + "Home '" + ChatColor.GOLD + homeName + ChatColor.RED + "' does not exist.");
            return true;
        }

        // 2. Remove the home
        homes.remove(homeName);

        // 3. Save the updated map
        HomeDataUtil.saveHomes(player, homes);

        player.sendMessage(ChatColor.GREEN + "Home '" + ChatColor.GOLD + homeName + ChatColor.GREEN + "' has been successfully deleted.");

        return true;
    }
}