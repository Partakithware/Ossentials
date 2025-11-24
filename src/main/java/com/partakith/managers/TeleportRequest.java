package com.partakith.managers;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.UUID;

public class TeleportRequest {
    
    private final UUID requesterUUID;
    private final UUID targetUUID;
    private final Location originalLocation; // Requester's location when they sent TPA
    private final long expirationTime;
    private final boolean isTpaHere; // True if the request is /tpahere

    public TeleportRequest(Player requester, Player target, long timeoutMillis, boolean isTpaHere) {
        this.requesterUUID = requester.getUniqueId();
        this.targetUUID = target.getUniqueId();
        this.originalLocation = requester.getLocation();
        this.expirationTime = System.currentTimeMillis() + timeoutMillis;
        this.isTpaHere = isTpaHere;
    }

    // --- Getters ---
    public UUID getRequesterUUID() {
        return requesterUUID;
    }

    public UUID getTargetUUID() {
        return targetUUID;
    }

    public Location getOriginalLocation() {
        return originalLocation;
    }
    
    public boolean isExpired() {
        return System.currentTimeMillis() > expirationTime;
    }

    public boolean isTpaHere() {
        return isTpaHere;
    }
}