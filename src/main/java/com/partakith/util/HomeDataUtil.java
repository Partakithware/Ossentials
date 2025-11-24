package com.partakith.util;

import com.partakith.oCore;
import com.partakith.data.Home;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import java.lang.reflect.Type;
import java.util.*;

public class HomeDataUtil {

    // Key used to store and retrieve the data in the PDC
    private static final NamespacedKey HOMES_KEY = new NamespacedKey(oCore.getPlugin(oCore.class), "player_homes");
    
    // Gson instance is thread-safe and should be reused
    private static final Gson GSON = new Gson(); 
    
    // Define the exact type we are serializing: Map<String, Home>
    private static final Type HOME_MAP_TYPE = new TypeToken<Map<String, Home>>() {}.getType();

    /**
     * Loads the list of homes for a player from the PDC and deserializes them using Gson.
     * @param player The player whose homes to load.
     * @return A mutable map of home name (lowercase) to Home object.
     */
    public static Map<String, Home> loadHomes(Player player) {
        PersistentDataContainer container = player.getPersistentDataContainer();
        
        // 1. Get the JSON string from the container. Default to '[]' if no data is found.
        String homesJson = container.getOrDefault(HOMES_KEY, PersistentDataType.STRING, "{}");

        try {
            // 2. Use Gson to deserialize the JSON string into the Map<String, Home> type
            Map<String, Home> homes = GSON.fromJson(homesJson, HOME_MAP_TYPE);
            
            // Ensure we never return null if deserialization fails slightly
            return homes != null ? homes : new HashMap<>(); 
        } catch (Exception e) {
            oCore.getPlugin(oCore.class).getLogger().warning(
                "Failed to deserialize homes for player " + player.getName() + ": " + e.getMessage());
            return new HashMap<>();
        }
    }

    /**
     * Saves the list of homes for a player to the PDC by serializing them using Gson.
     * @param player The player whose homes to save.
     * @param homes The map of homes to save.
     */
    public static void saveHomes(Player player, Map<String, Home> homes) {
        PersistentDataContainer container = player.getPersistentDataContainer();
        
        // 1. Use Gson to serialize the Map<String, Home> into a JSON string
        String homesJson = GSON.toJson(homes);

        // 2. Store the JSON string in the PDC under the HOMES_KEY
        container.set(HOMES_KEY, PersistentDataType.STRING, homesJson);
    }
}