package com.partakith.data;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import java.util.UUID; 

public class Home {
    
    // --- Fields for Gson Serialization (simple types only) ---
    private final String name;
    private final UUID worldUUID; // Stores the unique ID of the World
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;

    /**
     * Constructor: Creates a Home object from a user-defined name and the player's current Location.
     * @param name The name of the home (e.g., "base", "mine").
     * @param location The current location of the player.
     */
    public Home(String name, Location location) {
        // Store location data as primitives
        this.name = name.toLowerCase(); // Ensure names are case-insensitive
        this.worldUUID = location.getWorld().getUID();
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.yaw = location.getYaw();
        this.pitch = location.getPitch();
    }
    
    // --- Getters ---

    public String getName() {
        return name;
    }

    /**
     * Reconstructs the Bukkit Location object from the stored primitive data.
     * @return The Location object, or null if the world is no longer loaded/exists.
     */
    public Location toLocation() {
        // Use Bukkit to retrieve the World object using the stored UUID
        World world = Bukkit.getWorld(worldUUID); 
        
        if (world == null) {
            // This is crucial: if the world is unloaded or deleted, we cannot teleport the player.
            return null; 
        }
        
        // Return a new Location object
        return new Location(world, x, y, z, yaw, pitch);
    }

    // --- Utility Methods ---
    
    @Override
    public String toString() {
        // Note: We try to get the world name, but handle the case where the world might not be loaded.
        String worldName = (Bukkit.getWorld(worldUUID) != null) ? 
                           Bukkit.getWorld(worldUUID).getName() : 
                           "World-UNLOADED (" + worldUUID.toString().substring(0, 8) + ")";

        return ChatColor.YELLOW + name + 
               ChatColor.GRAY + " [" + 
               ChatColor.AQUA + worldName + 
               ChatColor.GRAY + ", x:" + (int)x + 
               ", y:" + (int)y + 
               ", z:" + (int)z + "]";
    }
}