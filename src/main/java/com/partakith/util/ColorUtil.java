package com.partakith.util;

// Import Adventure API Classes directly for MiniMessage and serialization
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
// java.lang.reflect.Method is no longer needed

public class ColorUtil {

    // Pattern for matching Hex color codes in the format &#RRGGBB
    // We keep this for backward compatibility if the user uses the & prefix instead of <#RRGGBB> tags.
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    
    // Pattern for simple MiniMessage tags (e.g., <red>, <gradient:#...>, </gradient>) - Used for stripping
    private static final Pattern TAG_PATTERN = Pattern.compile("<[^>]*>");
    
    // Pattern for legacy codes (&.) - Used for stripping
    private static final Pattern LEGACY_PATTERN = Pattern.compile("&[0-9a-fk-or]");
    
    // LegacyComponentSerializer for converting Adventure Components back to String
    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.builder()
        .hexColors() // Important: ensures hex colors (and gradients) are converted correctly
        .character(ChatColor.COLOR_CHAR) // Use the standard Minecraft color character '§'
        .build();
    
    // MiniMessage instance
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    // Check if the server version supports RGB colors (1.16+)
    private static final boolean SUPPORTS_HEX = checkHexSupport();

    // Removed SUPPORTS_ADVENTURE check as we assume Adventure is present (1.20+)

    /**
     * Translates all forms of color codes in the given text:
     * 1. MiniMessage tags (<red>, <gradient>, etc.) - Handled by Adventure.
     * 2. Legacy color codes (&a, &l, etc.) - Handled after Adventure serialization.
     *
     * @param text The string containing color codes.
     * @return The translated string.
     */
    public static String translate(String text) {
        String translated = text;
        
        // --- 1. Translate MiniMessage Tags (including gradients, hex colors, etc.) ---
        
        // Parse the MiniMessage string into an Adventure Component
        Component component = MINI_MESSAGE.deserialize(text);
        
        // Convert the Adventure Component back to a legacy color-coded string (using '§' codes)
        translated = LEGACY_SERIALIZER.serialize(component);


        // --- 2. Handle legacy Hex and & codes that were *not* part of MiniMessage tags ---
        
        // Handles legacy hex codes like &#RRGGBB, if used
        if (SUPPORTS_HEX) {
            translated = translateHexColorCodes(translated);
        } else {
            // For older versions, remove the hex code if not supported
            translated = translated.replaceAll(HEX_PATTERN.pattern(), "");
        }
        
        // Handles remaining legacy color codes (e.g., &c, &l) that weren't inside MiniMessage tags
        // This is necessary if users mix &c and <red> in their input.
        return ChatColor.translateAlternateColorCodes('&', translated);
    }
    
    /**
     * Strips all color, formatting, and MiniMessage-style tags from a string.
     * Used primarily for length checking to ensure only visible characters are counted.
     *
     * @param text The string containing codes/tags.
     * @return The string with all color codes/tags removed.
     */
    public static String stripColorCodes(String text) {
        if (text == null) return null;
        
        // 1. Remove MiniMessage-style tags (e.g., <red>, <gradient...>, </gradient>)
        String stripped = TAG_PATTERN.matcher(text).replaceAll("");
        
        // 2. Remove Hex color codes (&#RRGGBB)
        stripped = HEX_PATTERN.matcher(stripped).replaceAll("");
        
        // 3. Remove Legacy color codes (&c, &l, etc.)
        stripped = LEGACY_PATTERN.matcher(stripped).replaceAll("");
        
        // 4. Also remove the Bukkit/Spigot standard color section sign (§) 
        // that might have been introduced by a partial translation.
        // We use ChatColor.stripColor(String) which handles '§' codes.
        stripped = ChatColor.stripColor(stripped);

        return stripped;
    }

    // Removed checkAdventureSupport as it's no longer necessary with direct imports
    
    /**
     * Internal helper to determine if the server version supports Hex colors (1.16+).
     */
    private static boolean checkHexSupport() {
        // ... (implementation remains the same)
        String version = Bukkit.getVersion();
        return version.contains("1.16") || version.contains("1.17") || 
               version.contains("1.18") || version.contains("1.19") || 
               version.contains("1.20") || version.contains("1.21");
    }

    /**
     * Translates modern hex color codes (&#RRGGBB) into the Spigot RGB format: §x§R§R§G§G§B§B.
     */
    private static String translateHexColorCodes(String message) {
        // ... (implementation remains the same)
        Matcher matcher = HEX_PATTERN.matcher(message);
        StringBuffer buffer = new StringBuffer(message.length() + 4 * 8);

        while (matcher.find()) {
            String group = matcher.group(1);
            // Replace &#RRGGBB with the Spigot RGB format: §x§R§R§G§G§B§B
            String replacement = "§x";
            for (char character : group.toCharArray()) {
                replacement += "§" + character;
            }
            matcher.appendReplacement(buffer, replacement);
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }
}