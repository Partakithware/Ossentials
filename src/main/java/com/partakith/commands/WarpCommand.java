package com.partakith.commands;

import com.partakith.util.ConfigUtil;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import java.util.*;
import java.util.stream.Collectors;

public class WarpCommand implements CommandExecutor, TabCompleter {

    private final ConfigUtil configUtil;
    private static final String BASE_PERM = "ossentials.command.warp";

    public WarpCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can warp.");
            return true;
        }

        Player player = (Player) sender;
        Set<String> allWarps = configUtil.getWarpNames();

        if (args.length == 0) {
            // List accessible warps
            String warpList = allWarps.stream()
                .filter(warp -> player.hasPermission(BASE_PERM + "." + warp) || player.hasPermission(BASE_PERM + ".*"))
                .sorted()
                .collect(Collectors.joining(ChatColor.GRAY + ", " + ChatColor.AQUA));
            
            if (warpList.isEmpty()) {
                player.sendMessage(ChatColor.RED + "There are no warps available for you to use.");
            } else {
                player.sendMessage(ChatColor.YELLOW + "Available Warps: " + ChatColor.AQUA + warpList);
            }
            return true;
        }

        String warpName = args[0].toLowerCase();
        
        // 1. Check access permission
        if (!player.hasPermission(BASE_PERM + "." + warpName) && !player.hasPermission(BASE_PERM + ".*")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to warp to '" + ChatColor.GOLD + warpName + ChatColor.RED + "'.");
            return true;
        }

        // 2. Load and validate location
        Location location = configUtil.loadWarp(warpName);

        if (location == null) {
            player.sendMessage(ChatColor.RED + "Warp '" + ChatColor.GOLD + warpName + ChatColor.RED + "' not found or world is unloaded.");
            return true;
        }

        // 3. Teleport
        player.teleport(location);
        player.sendMessage(ChatColor.GREEN + "Warped to: " + ChatColor.GOLD + warpName);

        return true;
    }

    // --- Tab Completer Implementation ---
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player) || args.length != 1) {
            return Collections.emptyList();
        }
        
        Player player = (Player) sender;
        String partialName = args[0].toLowerCase();

        // Get all set warps and filter them by permission and partial name
        return configUtil.getWarpNames().stream()
                    .filter(warp -> warp.startsWith(partialName))
                    .filter(warp -> player.hasPermission(BASE_PERM + "." + warp) || player.hasPermission(BASE_PERM + ".*"))
                    .sorted()
                    .collect(Collectors.toList());
    }
}