package com.partakith.managers;

import com.partakith.oCore;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class TeleportManager {
    
    // Key: The UUID of the player who received the request (the target)
    // Value: The active request they need to accept/deny
    private final Map<UUID, TeleportRequest> pendingRequests = new ConcurrentHashMap<>();
    
    // Default request timeout: 60 seconds
    private static final long REQUEST_TIMEOUT_MILLIS = TimeUnit.SECONDS.toMillis(60);

    public TeleportManager(oCore plugin) {
        startCleanupTask(plugin);
    }

    /**
     * Creates and stores a new teleport request.
     */
    public void createRequest(Player requester, Player target, boolean isTpaHere) {
        TeleportRequest request = new TeleportRequest(requester, target, REQUEST_TIMEOUT_MILLIS, isTpaHere);
        pendingRequests.put(target.getUniqueId(), request);
    }
    
    /**
     * Retrieves a request pending for a target player.
     * @param targetUUID The UUID of the player who received the request.
     * @return The request object, or null if none exists.
     */
    public TeleportRequest getRequest(UUID targetUUID) {
        TeleportRequest request = pendingRequests.get(targetUUID);
        
        if (request != null && request.isExpired()) {
            // Automatically clean up expired requests when accessed
            removeRequest(targetUUID);
            return null;
        }
        return request;
    }
    
    /**
     * Removes an active request.
     */
    public void removeRequest(UUID targetUUID) {
        TeleportRequest request = pendingRequests.remove(targetUUID);
        
        // Notify the requester if the request timed out/was cancelled
        if (request != null && request.isExpired()) {
            Player requester = Bukkit.getPlayer(request.getRequesterUUID());
            if (requester != null) {
                requester.sendMessage(ChatColor.RED + "Your teleport request to " + Bukkit.getOfflinePlayer(targetUUID).getName() + " has expired.");
            }
        }
    }
    
    /**
     * Schedules a task to periodically clean up expired requests.
     */
    private void startCleanupTask(oCore plugin) {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Remove expired requests from the map
                pendingRequests.entrySet().removeIf(entry -> {
                    TeleportRequest request = entry.getValue();
                    if (request.isExpired()) {
                        // Send expiration message before removal
                        Player requester = Bukkit.getPlayer(request.getRequesterUUID());
                        if (requester != null) {
                            requester.sendMessage(ChatColor.RED + "Your teleport request to " + Bukkit.getOfflinePlayer(entry.getKey()).getName() + " has expired.");
                        }
                        return true; // Remove the entry
                    }
                    return false;
                });
            }
            // Run every 20 seconds
        }.runTaskTimerAsynchronously(plugin, 20 * 20L, 20 * 20L); 
    }
}