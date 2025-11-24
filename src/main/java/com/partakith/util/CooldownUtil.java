package com.partakith.util;

import com.partakith.oCore;

import java.util.UUID;

public class CooldownUtil {

    private final oCore plugin;
    private final ConfigUtil configUtil;

    public CooldownUtil(oCore plugin, ConfigUtil configUtil) {
        this.plugin = plugin;
        this.configUtil = configUtil;
    }

    /**
     * Checks if a player's cooldown for a specific command has expired.
     * @param playerUUID The player's UUID.
     * @param commandKey The key used in playerdata.yml (e.g., "repair-cooldown", "repairall-cooldown").
     * @param cooldownSeconds The required cooldown duration from config.yml in seconds.
     * @return True if the cooldown has expired or was never set, false otherwise.
     */
    public boolean checkCooldown(UUID playerUUID, String commandKey, long cooldownSeconds) {
        // Cooldowns are stored as Unix timestamps (milliseconds)
        long lastUsed = configUtil.loadCooldown(playerUUID.toString(), commandKey);
        
        if (lastUsed == 0) {
            // Cooldown never set (first use)
            return true;
        }

        long currentTime = System.currentTimeMillis();
        long requiredWaitTime = cooldownSeconds * 1000; // Convert seconds to milliseconds
        long nextUseTime = lastUsed + requiredWaitTime;

        return currentTime >= nextUseTime;
    }

    /**
     * Saves the current time as the last usage time for a command.
     * @param playerUUID The player's UUID.
     * @param commandKey The key used in playerdata.yml.
     */
    public void setCooldown(UUID playerUUID, String commandKey) {
        configUtil.saveCooldown(playerUUID.toString(), commandKey, System.currentTimeMillis());
    }

    /**
     * Calculates the remaining time on a cooldown in seconds.
     * @param playerUUID The player's UUID.
     * @param commandKey The key used in playerdata.yml.
     * @param cooldownSeconds The total required cooldown duration in seconds.
     * @return The remaining time in seconds (rounded up), or 0 if expired.
     */
    public long getRemainingCooldown(UUID playerUUID, String commandKey, long cooldownSeconds) {
        long lastUsed = configUtil.loadCooldown(playerUUID.toString(), commandKey);
        if (lastUsed == 0) {
            return 0;
        }

        long currentTime = System.currentTimeMillis();
        long requiredWaitTime = cooldownSeconds * 1000;
        long nextUseTime = lastUsed + requiredWaitTime;
        long remainingTime = nextUseTime - currentTime;

        if (remainingTime <= 0) {
            return 0;
        }

        // Return remaining time in seconds, rounded up
        return (long) Math.ceil((double) remainingTime / 1000);
    }
}