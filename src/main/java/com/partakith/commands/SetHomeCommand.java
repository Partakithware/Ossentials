package com.partakith.commands;

import com.partakith.data.Home;
import com.partakith.util.HomeDataUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;
import java.util.Map;

public class SetHomeCommand implements CommandExecutor {

    private static final int MAX_HOME_NAME_LENGTH = 16;
    private static final int DEFAULT_HOME_LIMIT = 1; // Base limit if no specific permission is found
    private static final String BASE_PERM = "ossentials.command.sethome";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can set homes.");
            return true;
        }

        Player player = (Player) sender;
        
        // 1. Initial Permission Check (Checks for the base permission)
        if (!player.hasPermission(BASE_PERM)) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use /" + label + ".");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /sethome <name>");
            return true;
        }

        String homeName = args[0].toLowerCase();

        // 2. Basic input validation
        if (homeName.length() > MAX_HOME_NAME_LENGTH) {
            player.sendMessage(ChatColor.RED + "Home name cannot exceed " + MAX_HOME_NAME_LENGTH + " characters.");
            return true;
        }
        
        // 3. Load existing homes
        Map<String, Home> homes = HomeDataUtil.loadHomes(player);
        
        // 4. CHECK HOME LIMIT
        int maxHomes = getMaxHomes(player);
        
        // Only check the limit if the home is *not* overwriting an existing one
        if (!homes.containsKey(homeName) && homes.size() >= maxHomes) {
            player.sendMessage(ChatColor.RED + "You have reached your home limit of " + ChatColor.GOLD + maxHomes + ChatColor.RED + " homes.");
            player.sendMessage(ChatColor.YELLOW + "You can delete an old home using " + ChatColor.GOLD + "/delhome <name>" + ChatColor.YELLOW + ".");
            return true;
        }
        
        // 5. Create and save the new home
        Home newHome = new Home(homeName, player.getLocation());

        if (homes.containsKey(homeName)) {
            player.sendMessage(ChatColor.YELLOW + "Overwriting existing home: " + ChatColor.GOLD + homeName);
        }
        homes.put(homeName, newHome);

        HomeDataUtil.saveHomes(player, homes);

        player.sendMessage(ChatColor.GREEN + "Home '" + ChatColor.GOLD + homeName + ChatColor.GREEN + "' has been set!");
        player.sendMessage(ChatColor.AQUA + "World: " + newHome.toLocation().getWorld().getName());

        return true;
    }
    
    /**
     * Finds the highest allowed home limit based on permissions like ossentials.command.sethome.5.
     * @param player The player to check.
     * @return The maximum number of homes the player is allowed.
     */
    private int getMaxHomes(Player player) {
        int max = DEFAULT_HOME_LIMIT; // Start with the base limit
        
        // Check for an unlimited permission
        if (player.hasPermission(BASE_PERM + ".unlimited")) {
            return Integer.MAX_VALUE;
        }
        
        // Iterate through all permissions the player has
        for (PermissionAttachmentInfo pai : player.getEffectivePermissions()) {
            String perm = pai.getPermission();
            
            // Check if the permission starts with our base key and has a number suffix
            if (perm.startsWith(BASE_PERM + ".") && !perm.equals(BASE_PERM + ".unlimited")) {
                try {
                    // Extract the number part of the permission (e.g., from ".5")
                    String numberPart = perm.substring(BASE_PERM.length() + 1);
                    int limit = Integer.parseInt(numberPart);
                    
                    // Keep the highest limit found
                    if (limit > max) {
                        max = limit;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore permissions that don't end in a valid number
                }
            }
        }
        
        return max;
    }
}