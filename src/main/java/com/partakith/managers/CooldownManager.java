package com.partakith.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class CooldownManager {
    
    // Map<UUID, Map<KitName, ExpirationTime>>
    private final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();

    /**
     * Checks if a player's cooldown for a specific kit has expired.
     * @param playerUUID The player's UUID.
     * @param kitName The name of the kit (lowercase).
     * @return true if the kit can be used, false otherwise.
     */
    public boolean isReady(UUID playerUUID, String kitName) {
        Map<String, Long> playerCooldowns = cooldowns.get(playerUUID);
        
        if (playerCooldowns == null || !playerCooldowns.containsKey(kitName)) {
            return true; // No cooldown found, ready to use
        }
        
        long expirationTime = playerCooldowns.get(kitName);
        return System.currentTimeMillis() >= expirationTime;
    }
    
    /**
     * Starts the cooldown for a player and a kit.
     * @param playerUUID The player's UUID.
     * @param kitName The name of the kit (lowercase).
     * @param durationSeconds The duration of the cooldown in seconds.
     */
    public void setCooldown(UUID playerUUID, String kitName, long durationSeconds) {
        long expirationTime = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(durationSeconds);
        
        cooldowns.computeIfAbsent(playerUUID, k -> new HashMap<>())
                 .put(kitName, expirationTime);
    }
    
    /**
     * Calculates the time remaining on a cooldown.
     * @return The remaining time in seconds, or 0 if ready.
     */
    public long getRemainingCooldown(UUID playerUUID, String kitName) {
        if (isReady(playerUUID, kitName)) {
            return 0;
        }
        
        long remainingMillis = cooldowns.get(playerUUID).get(kitName) - System.currentTimeMillis();
        return TimeUnit.MILLISECONDS.toSeconds(remainingMillis);
    }
}