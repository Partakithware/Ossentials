package com.partakith.listeners;

import com.partakith.util.ConfigUtil;
import com.partakith.util.PermissionUtil;

import org.bukkit.ChatColor;
import com.partakith.util.ColorUtil; // NEW IMPORT
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerListener implements Listener {

    private final ConfigUtil configUtil;

    public PlayerListener(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }
    
    public static void applyDisplayNames(Player player, ConfigUtil configUtil) {
        String uuid = player.getUniqueId().toString();

        // 1. Load Nickname (if available)
        String nickname = configUtil.loadNickname(player.getUniqueId());
        if (nickname == null) {
            nickname = player.getName(); // Default to actual name if no nickname is set
        } else {
            // Apply color translation to the loaded nickname 
            // This ensures the nickname itself is colored/gradiented correctly.
            nickname = ColorUtil.translate(nickname);
        }

        // 2. Load Prefix and Suffix based on permissions
        String prefix = PermissionUtil.getPermissionValue(player, "prefix");
        String suffix = PermissionUtil.getPermissionValue(player, "suffix");

        // 3. Assemble Final Display Name
        // The nickname variable already contains the raw §-codes for color/gradient.
        String finalDisplayName = prefix + nickname + suffix;

        // 4. Set Names
        // Apply the assembled name to both chat and player list, ensuring a reset is appended.
        player.setDisplayName(finalDisplayName + ChatColor.RESET);
        player.setPlayerListName(finalDisplayName + ChatColor.RESET);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String uuid = player.getUniqueId().toString();

        // Check if the player is joining for the first time
        if (!player.hasPlayedBefore()) {
            Location spawnLocation = configUtil.loadSpawn();

            if (spawnLocation != null) {
                // Teleport the player to the configured spawn
                player.teleport(spawnLocation);
                //player.sendMessage(ChatColor.GOLD + "Welcome to the server! Teleporting you to the designated spawn point.");
            } else {
                // Fallback message if spawn isn't set
                player.sendMessage(ChatColor.YELLOW + "[Ossentials] The spawn location has not yet been configured.");
            }
        }
        // Delegate the core logic to the new static method
        applyDisplayNames(event.getPlayer(), this.configUtil);
        
    }
    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        // Load the configured spawn location using your utility method
        Location spawnLocation = configUtil.loadSpawn();
        
        // IMPORTANT: Check if the spawn location is valid (i.e., not null)
        if (spawnLocation != null) {
            // Set the respawn location using the event's dedicated method
            // This tells the server exactly where the player should wake up.
            event.setRespawnLocation(spawnLocation);
            
            // NOTE: Do NOT use player.teleport(spawnLocation) here.
            // The setRespawnLocation method handles the teleportation internally at the correct time.
        } 
        // If spawnLocation is null, it means no spawn was set, 
        // and the player will respawn at the default world spawn point.
    }  
}