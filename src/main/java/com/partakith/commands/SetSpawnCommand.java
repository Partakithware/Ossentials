package com.partakith.commands;

import com.partakith.util.ConfigUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetSpawnCommand implements CommandExecutor {

    private final ConfigUtil configUtil;

    public SetSpawnCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can set the spawn location.");
            return true;
        }

        Player player = (Player) sender;
        // Standard admin permission
        if (!player.hasPermission("ossentials.command.setspawn")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to set the server spawn.");
            return true;
        }

        // Save the player's current location
        configUtil.saveSpawn(player.getLocation());

        player.sendMessage(ChatColor.GREEN + "Server spawn location has been set!");
        player.sendMessage(ChatColor.YELLOW + "World: " + player.getWorld().getName() + ChatColor.GRAY + 
                           " | Coordinates: " + (int)player.getX() + ", " + (int)player.getY() + ", " + (int)player.getZ());
        
        return true;
    }
}