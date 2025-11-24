package com.partakith.commands;

import com.partakith.util.ConfigUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpawnCommand implements CommandExecutor {

    private final ConfigUtil configUtil;

    public SpawnCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use the spawn command.");
            return true;
        }

        Player player = (Player) sender;
        // Basic permission check (can be optional for public commands)
        if (!player.hasPermission("ossentials.command.spawn")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use /" + label + ".");
            return true;
        }

        Location spawnLocation = configUtil.loadSpawn();

        if (spawnLocation == null) {
            player.sendMessage(ChatColor.RED + "The server spawn has not been set! Ask an admin to use /setspawn.");
            return true;
        }

        // Teleport the player
        player.teleport(spawnLocation);
        player.sendMessage(ChatColor.GREEN + "Teleporting to spawn..");

        return true;
    }
}