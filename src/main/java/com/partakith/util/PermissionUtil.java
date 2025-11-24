package com.partakith.util;

import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

/**
 * Utility class to extract prefix and suffix values from a player's permissions.
 * This supports two permission structures for flexibility:
 * 1. ossentials.<type>.<priority>.<value> (e.g., ossentials.prefix.100.value)
 * 2. <type>.<priority>.<value> (e.g., prefix.100.value)
 * * Priority is determined by the highest numeric value.
 */
public class PermissionUtil {

    // Ossentials specific bases (high priority)
    private static final String OSSENTIALS_PREFIX_BASE = "ossentials.prefix.";
    private static final String OSSENTIALS_SUFFIX_BASE = "ossentials.suffix.";

    // Generic bases (low priority, checked if ossentials base is not found)
    private static final String GENERIC_PREFIX_BASE = "prefix.";
    private static final String GENERIC_SUFFIX_BASE = "suffix.";

    /**
     * Finds the highest priority prefix or suffix permission value for a player.
     * Priority is determined by the highest numeric value immediately following the base type.
     *
     * @param player The player to check permissions for.
     * @param type The type of value to retrieve ("prefix" or "suffix").
     * @return The extracted prefix or suffix value, or an empty string if none is found.
     */
    public static String getPermissionValue(Player player, String type) {
        
        // Define all bases to check, ordered from most specific to least specific
        String[] bases;
        if (type.equalsIgnoreCase("prefix")) {
            bases = new String[]{OSSENTIALS_PREFIX_BASE, GENERIC_PREFIX_BASE};
        } else if (type.equalsIgnoreCase("suffix")) {
            bases = new String[]{OSSENTIALS_SUFFIX_BASE, GENERIC_SUFFIX_BASE};
        } else {
            return ""; // Invalid type
        }
        
        String bestMatchValue = "";
        int highestPriority = -1;
        
        // Iterate over all permission attachments the player has.
        for (PermissionAttachmentInfo info : player.getEffectivePermissions()) {
            String node = info.getPermission();
            String lowerNode = node.toLowerCase(); // Check with lowercase for case-insensitivity
            
            String matchedBase = null;

            // Check against all defined bases
            for (String base : bases) {
                if (lowerNode.startsWith(base)) {
                    matchedBase = base;
                    break; // Found the most specific base match, proceed with this node
                }
            }

            if (matchedBase != null) {
                // 1. Get the part of the original node after the base
                String remainder = node.substring(matchedBase.length()); 
                
                // 2. Split the remainder by the first dot to separate priority and value
                String[] parts = remainder.split("\\.", 2); 

                if (parts.length < 2) {
                    // Node is missing the priority or value segments
                    continue;
                }

                String priorityStr = parts[0]; 
                String value = parts[1];      

                try {
                    int currentPriority = Integer.parseInt(priorityStr);
                    
                    // We only care about the highest priority value overall, regardless of the base used
                    if (currentPriority > highestPriority) {
                        highestPriority = currentPriority;
                        bestMatchValue = value; 
                    }
                } catch (NumberFormatException e) {
                    // Ignore nodes where the priority segment is not a valid integer
                }
            }
        }
        
        // The original logic to capitalize and translate remains, ensuring the final string is colored.
        if (!bestMatchValue.isEmpty()) {
             // Force capitalization on the text itself (e.g., "owner" -> "OWNER") 
             // but keep MiniMessage tags (like <gradient>) intact, as they are case-insensitive.
             bestMatchValue = bestMatchValue.toUpperCase();
        }

        // Translate the final match using ColorUtil (MiniMessage/Hex/Legacy codes)
        return ColorUtil.translate(bestMatchValue);
    }
}