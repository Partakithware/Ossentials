package com.partakith.listeners;

import com.partakith.oCore;
import com.partakith.util.ConfigUtil;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.permissions.Permission;

import java.util.Arrays;
import java.util.List;

public class PermissionUpdateListener implements Listener {

    private final oCore plugin;
    private final ConfigUtil configUtil;

    // List of common permission commands that require a name update
    private static final List<String> PERMISSION_COMMANDS = Arrays.asList(
            "/pex", "/permissions", "/lp", "/luckperms", "/grant" // Add more as needed
    );

    public PermissionUpdateListener(oCore plugin, ConfigUtil configUtil) {
        this.plugin = plugin;
        this.configUtil = configUtil;
    }

    @EventHandler
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage().toLowerCase();
        
        // Check if the command starts with one of the known permission commands
        boolean isPermissionCommand = PERMISSION_COMMANDS.stream()
            .anyMatch(message::startsWith);
            
        if (isPermissionCommand) {
            // Permission commands often modify a player's group/permissions.
            
            // Schedule a task for the next server tick (1 tick later)
            // This allows the permission plugin to process the command completely.
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                
                // FIX: Use event.getPlayer() instead of event.getSender() for direct Player access,
                // which resolves the reported error and simplifies the code.
                Player sender = event.getPlayer();
                
                // Force the player's permission attachments to reload, ensuring the latest prefix/suffix data is available.
                sender.recalculatePermissions(); 
                
                // Reapply the display name immediately.
                PlayerListener.applyDisplayNames(sender, configUtil);
                
                // NOTE: This only updates the name of the player who ran the command (the admin).
                // If the command targets another player (e.g., /lp user <target>), that player 
                // will still need to manually refresh (e.g., run /nick) or rejoin.
                
            }, 1L); 
        }
    }
}