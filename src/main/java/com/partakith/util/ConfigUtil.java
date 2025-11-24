package com.partakith.util;

import com.partakith.oCore;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

import org.bukkit.Bukkit;

public class ConfigUtil {

    private final oCore plugin;
    private final FileConfiguration config;
    
    // --- NEW NICKNAME FILE FIELDS ---
    private FileConfiguration nicknameConfig;
    private File nicknameFile;
    // ---------------------------------
    
    // New: Reference to the chatcolors.yml file
    private FileConfiguration playerDataConfig = null;
    private File playerDataFile = null;
    private File chatColorsFile = null;
    private FileConfiguration chatColorsConfig = null;

    public ConfigUtil(oCore plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        
        // --- NEW FILE SETUP CALL ---
        setupNicknamesConfig(); 
        setupChatColors(); // NEW: Initialize chat colors file
        setupPlayerData(); // <<< CRITICAL FIX: Initialize player data file configuration here
        // ---------------------------
    }

    /**
     * Saves the server spawn location to the config.yml.
     * @param location The Location to save.
     */
    public void saveSpawn(Location location) {
        config.set("spawn.world", location.getWorld().getName());
        config.set("spawn.x", location.getX());
        config.set("spawn.y", location.getY());
        config.set("spawn.z", location.getZ());
        config.set("spawn.yaw", location.getYaw());
        config.set("spawn.pitch", location.getPitch());
        plugin.saveConfig(); // Save changes to disk
    }

    /**
     * Loads the server spawn location from the config.yml.
     * @return The loaded Location, or null if not set or world is not loaded.
     */
    public Location loadSpawn() {
        if (!config.contains("spawn.world")) {
            return null; // Spawn not set
        }

        try {
            String worldName = config.getString("spawn.world");
            World world = Bukkit.getWorld(worldName);

            if (world == null) {
                plugin.getLogger().warning("Spawn world '" + worldName + "' is not loaded! Cannot load spawn location.");
                return null;
            }

            double x = config.getDouble("spawn.x");
            double y = config.getDouble("spawn.y");
            double z = config.getDouble("spawn.z");
            float yaw = (float) config.getDouble("spawn.yaw");
            float pitch = (float) config.getDouble("spawn.pitch");

            return new Location(world, x, y, z, yaw, pitch);
        } catch (Exception e) {
            plugin.getLogger().severe("Error loading spawn location from config: " + e.getMessage());
            return null;
        }
    }
    
 // --- WARP METHODS (NEW) ---

    /**
     * Creates or updates a warp location in the config.
     */
    public void saveWarp(String warpName, Location location) {
        // Use lowercase for consistency in configuration keys
        String key = "warps." + warpName.toLowerCase();
        
        config.set(key + ".world", location.getWorld().getName());
        config.set(key + ".x", location.getX());
        config.set(key + ".y", location.getY());
        config.set(key + ".z", location.getZ());
        config.set(key + ".yaw", location.getYaw());
        config.set(key + ".pitch", location.getPitch());
        plugin.saveConfig();
    }
    
    /**
     * Deletes a warp location from the config.
     * @return true if a warp was deleted, false otherwise.
     */
    public boolean deleteWarp(String warpName) {
        String key = "warps." + warpName.toLowerCase();
        if (config.contains(key)) {
            config.set(key, null); // Remove the entire section
            plugin.saveConfig();
            return true;
        }
        return false;
    }
    
    /**
     * Loads a specific warp location from the config.
     * @param warpName The name of the warp.
     * @return The Location, or null if not found or world is unloaded.
     */
    public Location loadWarp(String warpName) {
        ConfigurationSection section = config.getConfigurationSection("warps." + warpName.toLowerCase());
        
        if (section == null) {
            return null;
        }

        try {
            String worldName = section.getString("world");
            World world = Bukkit.getWorld(worldName);

            if (world == null) {
                plugin.getLogger().warning("Warp world '" + worldName + "' is not loaded! Cannot load warp '" + warpName + "'.");
                return null;
            }

            double x = section.getDouble("x");
            double y = section.getDouble("y");
            double z = section.getDouble("z");
            float yaw = (float) section.getDouble("yaw");
            float pitch = (float) section.getDouble("pitch");

            return new Location(world, x, y, z, yaw, pitch);
        } catch (Exception e) {
            plugin.getLogger().severe("Error loading warp '" + warpName + "' from config: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Gets a list of all currently set warp names.
     */
    public Set<String> getWarpNames() {
        ConfigurationSection warpsSection = config.getConfigurationSection("warps");
        if (warpsSection == null) {
            return new HashMap<String, Location>().keySet(); // Return empty set
        }
        return warpsSection.getKeys(false); // false means only get direct keys (the warp names)
    }
   
 // --- KIT METHODS (NEW) ---

    /**
     * Saves a kit (inventory contents and cooldown) to the config.
     * @param kitName The name of the kit.
     * @param inventory The Inventory whose contents should be saved.
     * @param cooldownSeconds The cooldown duration in seconds (0 for no cooldown).
     */
    public void saveKit(String kitName, Inventory inventory, long cooldownSeconds) {
        String key = "kits." + kitName.toLowerCase();
        
        // 1. Serialize Inventory to Base64
        String base64Contents = inventoryToBase64(inventory);
        
        // 2. Save data
        config.set(key + ".contents", base64Contents);
        config.set(key + ".cooldown", cooldownSeconds);
        plugin.saveConfig();
    }
    
    /**
     * Deletes a kit from the config.
     * @return true if a kit was deleted, false otherwise.
     */
    public boolean deleteKit(String kitName) {
        String key = "kits." + kitName.toLowerCase();
        if (config.contains(key)) {
            config.set(key, null); 
            plugin.saveConfig();
            return true;
        }
        return false;
    }
    
    /**
     * Loads the contents of a kit (Base64 string).
     * @param kitName The name of the kit.
     * @return The Base64 string, or null if the kit doesn't exist.
     */
    public String loadKitContents(String kitName) {
        ConfigurationSection section = config.getConfigurationSection("kits." + kitName.toLowerCase());
        return section != null ? section.getString("contents") : null;
    }
    
    /**
     * Loads the cooldown for a kit.
     * @param kitName The name of the kit.
     * @return The cooldown in seconds, or -1 if the kit doesn't exist.
     */
    public long loadKitCooldown(String kitName) {
        ConfigurationSection section = config.getConfigurationSection("kits." + kitName.toLowerCase());
        // Default to 0 seconds if key exists but cooldown isn't set
        return section != null ? section.getLong("cooldown", 0) : -1;
    }
    
    /**
     * Gets a set of all currently set kit names.
     */
    public Set<String> getKitNames() {
        ConfigurationSection kitsSection = config.getConfigurationSection("kits");
        if (kitsSection == null) {
            return new HashMap<String, Location>().keySet(); // Return empty set
        }
        return kitsSection.getKeys(false);
    }
    
    // --- UTILITY METHODS FOR SERIALIZATION ---
    
    /**
     * Converts an Inventory to a Base64 encoded string.
     */
    public static String inventoryToBase64(Inventory inventory) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {
            
            dataOutput.writeInt(inventory.getSize());
            for (int i = 0; i < inventory.getSize(); i++) {
                dataOutput.writeObject(inventory.getItem(i));
            }
            return Base64Coder.encodeLines(outputStream.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save inventory contents.", e);
        }
    }
    
    /**
     * Converts a Base64 encoded string back into an array of ItemStacks.
     * FIX: Added exception handling to log errors and return an empty array on failure,
     * preventing crashes if data is corrupted or nulls are misread.
     */
    public static ItemStack[] inventoryFromBase64(String data) {
        if (data == null || data.isEmpty()) {
            return new ItemStack[0];
        }
        
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64Coder.decodeLines(data));
             BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream)) {
            
            int size = dataInput.readInt();
            ItemStack[] items = new ItemStack[size];
            for (int i = 0; i < size; i++) {
                // Read the object. It might be null for an empty slot.
                Object obj = dataInput.readObject();
                // We cast and store it. If obj is null, items[i] becomes null.
                items[i] = (ItemStack) obj; 
            }
            return items;
        } catch (IOException | ClassNotFoundException e) {
            // Log the error instead of crashing the server thread
            oCore.getPlugin(oCore.class).getLogger().log(
                Level.SEVERE, 
                "Failed to deserialize kit inventory from Base64: " + e.getMessage() + ". Returning empty kit.", 
                e
            );
            return new ItemStack[0]; // Return empty array on failure
        }
    }
    
 // --- NEW NICKNAME FILE SETUP ---

    /**
     * Initializes the nicknames.yml file and loads its configuration object.
     */
    private void setupNicknamesConfig() {
        nicknameFile = new File(plugin.getDataFolder(), "nicknames.yml");
        
        if (!nicknameFile.exists()) {
            try {
                // Ensure the file exists in the data folder
                nicknameFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not create nicknames.yml!", e);
            }
        }
        // Load the configuration from the file
        nicknameConfig = YamlConfiguration.loadConfiguration(nicknameFile);
    }

    /**
     * Saves the nicknames configuration to disk.
     */
    private void saveNicknamesConfig() {
        try {
            nicknameConfig.save(nicknameFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save nicknames.yml!", e);
        }
    }

    // --- NEW NICKNAME METHODS ---

    /**
     * Saves a player's nickname to the nicknames.yml file.
     */
    public void saveNickname(UUID playerUUID, String nickname) {
        // Use the player's UUID as the key for reliable persistence
        nicknameConfig.set(playerUUID.toString(), nickname);
        saveNicknamesConfig();
    }

    /**
     * Loads a player's nickname from the nicknames.yml file.
     */
    public String loadNickname(UUID playerUUID) {
        return nicknameConfig.getString(playerUUID.toString());
    }

    /**
     * Removes a player's nickname from the nicknames.yml file.
     */
    public void removeNickname(UUID playerUUID) {
        nicknameConfig.set(playerUUID.toString(), null);
        saveNicknamesConfig();
    }
    
    // --- Player Data Configuration Setup ---
    
    private void setupPlayerData() {
        playerDataFile = new File(plugin.getDataFolder(), "playerdata.yml");
        if (!playerDataFile.exists()) {
            try {
                playerDataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create playerdata.yml!");
                e.printStackTrace();
            }
        }
        playerDataConfig = YamlConfiguration.loadConfiguration(playerDataFile);
    }
    
    private void savePlayerData() {
        try {
            playerDataConfig.save(playerDataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save playerdata.yml!");
            e.printStackTrace();
        }
    }
    
   // --- New: Chat Colors Configuration Setup ---
    
    private void setupChatColors() {
        chatColorsFile = new File(plugin.getDataFolder(), "chatcolors.yml");
        if (!chatColorsFile.exists()) {
            // This case should be covered in oCore.java, but here for safety.
            plugin.saveResource("chatcolors.yml", false);
        }
        chatColorsConfig = YamlConfiguration.loadConfiguration(chatColorsFile);
    }
    
    /**
     * Loads the map of color names to MiniMessage tags from chatcolors.yml.
     * @return Map of color names (keys) to MiniMessage tags (values).
     */
    public Map<String, String> getChatColors() {
        if (chatColorsConfig == null) {
            setupChatColors();
            if (chatColorsConfig == null) return Collections.emptyMap();
        }
        
        // The path is 'chatcolors' in the YAML file
        Set<String> keys = chatColorsConfig.getConfigurationSection("chatcolors").getKeys(false);
        Map<String, String> colorMap = new HashMap<>();
        
        for (String key : keys) {
            colorMap.put(key.toLowerCase(), chatColorsConfig.getString("chatcolors." + key));
        }
        
        return colorMap;
    }
    
    // --- New: Chat Color Persistence Methods ---
    
    /**
     * Saves the player's chosen chat color name (key from chatcolors.yml).
     * @param uuid The player's UUID string.
     * @param colorName The name of the color (e.g., 'redblue').
     */
    public void savePlayerChatColor(String uuid, String colorName) {
        playerDataConfig.set(uuid + ".chatcolor", colorName.toLowerCase());
        savePlayerData();
    }

    /**
     * Loads the player's chosen chat color name.
     * @param uuid The player's UUID string.
     * @return The color name string, or "default" if not set.
     */
    public String loadPlayerChatColorName(String uuid) {
        // Defaults to 'default' if the key doesn't exist
        return playerDataConfig.getString(uuid + ".chatcolor", "default");
    }
    
    /**
     * Saves a player's cooldown timestamp for a command.
     * Cooldowns are stored as Unix timestamps (milliseconds).
     * @param uuid The player's UUID string.
     * @param key The command key (e.g., "repair-cooldown").
     * @param timestamp The current time in milliseconds.
     */
    public void saveCooldown(String uuid, String key, long timestamp) {
        if (playerDataConfig == null) { setupPlayerData(); if (playerDataConfig == null) return; }
        playerDataConfig.set(uuid + "." + key, timestamp);
        savePlayerData();
    }

    /**
     * Loads a player's cooldown timestamp for a command.
     * @param uuid The player's UUID string.
     * @param key The command key.
     * @return The saved timestamp (milliseconds), or 0 if not set.
     */
    public long loadCooldown(String uuid, String key) {
        if (playerDataConfig == null) { 
            plugin.getLogger().warning("playerDataConfig was null during cooldown load. Attempting re-initialization.");
            setupPlayerData();
            if (playerDataConfig == null) return 0; // Return 0 if re-init failed
        }
        // Defaults to 0 (meaning no cooldown has been set)
        return playerDataConfig.getLong(uuid + "." + key, 0);
    }
}