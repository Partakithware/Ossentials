package com.partakith.listeners;

import com.partakith.oCore;
import com.partakith.util.ConfigUtil;
import com.partakith.util.ColorUtil;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

// NEW ADVENTURE IMPORTS for sending the final message component
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.Map; // Import for chat color lookup

public class ChatListener implements Listener {

    private final oCore plugin;
    private final ConfigUtil configUtil; // We need this for color lookup

    // Serializer to convert our final §-coded string back into an Adventure Component
    private static final LegacyComponentSerializer SECTION_SERIALIZER = LegacyComponentSerializer.builder()
        .character('§')
        .hexColors() // Ensure hex colors (which use §x...) are processed
        .build();

    public ChatListener(oCore plugin, ConfigUtil configUtil) {
        this.plugin = plugin;
        this.configUtil = configUtil; // Initialize ConfigUtil
    }

    @EventHandler
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        // --- 1. Check Configuration Setting ---
        if (!plugin.getConfig().getBoolean("enable-chat-formatting")) {
            // If disabled, let the event proceed without interference.
            return;
        }

        Player player = event.getPlayer();
        String uuid = player.getUniqueId().toString();

        String rawMessage = event.getMessage(); // Use raw message input
        
        // Retrieve the default format string from the config. 
        String format = plugin.getConfig().getString("default-chat-format", "{displayname}: {message}");

        // --- NEW: Apply Custom Chat Color Tag ---
        
        // 1. Get the player's saved color name (e.g., 'redblue')
        String colorName = configUtil.loadPlayerChatColorName(uuid);
        
        // 2. Get the map of all defined colors
        Map<String, String> chatColors = configUtil.getChatColors();
        
        // 3. Lookup the MiniMessage tag for the chosen color. Fallback to default if not found.
        String colorTag = chatColors.getOrDefault(colorName, chatColors.getOrDefault("default", "<white>"));
        
        // 4. Prepend the MiniMessage color tag to the chat message
        String messageWithColor = colorTag + rawMessage;
        
        // --- 2. Translate Player Message ---
        // This translates the prefixed message (MiniMessage tags + user input) to § codes.
        String translatedMessage = ColorUtil.translate(messageWithColor);
        
        // --- 3. Build the Formatted Message ---
        
        // player.getDisplayName() is already a §-coded string from NickCommand/PlayerListener.
        String displayName = player.getDisplayName(); 
        
        // Replace placeholders.
        String finalString = format
            .replace("{displayname}", displayName)
            .replace("{message}", translatedMessage);
            
        // --- 4. Final Translation & Broadcast as Component ---
        
        // Translate any static '&' codes in the format string (e.g., in ": ") to '§' codes.
        finalString = ChatColor.translateAlternateColorCodes('&', finalString);

        // Convert the final §-coded string into an Adventure Component
        Component finalComponent = SECTION_SERIALIZER.deserialize(finalString);
        
        // Cancel the original event to prevent default chat handling
        event.setCancelled(true);
        
        // Broadcast the new formatted message as a Component. 
        // This bypasses the server's legacy chat formatting which was inserting the brackets.
        for (Player recipient : event.getRecipients()) {
            // Use the modern API to send the Component directly
            recipient.sendMessage(finalComponent);
        }
        
        // Also send to console for logging
        plugin.getServer().getConsoleSender().sendMessage(finalComponent);
    }
}