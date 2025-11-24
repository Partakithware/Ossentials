package com.partakith.commands;

import com.partakith.oCore;
import com.partakith.util.ColorUtil;
import com.partakith.util.ConfigUtil;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ChatColorCommand implements CommandExecutor, TabCompleter {

    private final oCore plugin;
    private final ConfigUtil configUtil;

    public ChatColorCommand(oCore plugin, ConfigUtil configUtil) {
        this.plugin = plugin;
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ColorUtil.translate("<red>Only players can use this command."));
            return true;
        }

        Player player = (Player) sender;
        String uuid = player.getUniqueId().toString();

        if (args.length == 0) {
            player.sendMessage(ColorUtil.translate("<red>Usage: /chatcolor <colorname>"));
            player.sendMessage(ColorUtil.translate("<yellow>Available colors: </yellow>" + getAvailableColorNames(player)));
            return true;
        }

        String colorName = args[0].toLowerCase();
        Map<String, String> chatColors = configUtil.getChatColors();

        // 1. Check if the requested color name exists
        if (!chatColors.containsKey(colorName)) {
            player.sendMessage(ColorUtil.translate("<red>Error: Color '<color>" + colorName + "</color>' does not exist."));
            return true;
        }

        // 2. Check Permission: ossentials.chatcolor.<colorname>
        if (!player.hasPermission("ossentials.chatcolor." + colorName)) {
            player.sendMessage(ColorUtil.translate("<red>You do not have permission to use the color '<color>" + colorName + "</color>'."));
            return true;
        }
        
        // 3. Save the color choice to player data
        configUtil.savePlayerChatColor(uuid, colorName);
        
        // 4. Confirmation message
        String colorCode = chatColors.get(colorName);
        player.sendMessage(ColorUtil.translate("<green>Your chat color has been set to: </green>" + colorCode + colorName));

        return true;
    }
    
    /**
     * Helper method to generate the list of available color names for display.
     */
    private String getAvailableColorNames(Player player) {
        Map<String, String> chatColors = configUtil.getChatColors();
        List<String> displayList = new ArrayList<>();
        
        for (String name : chatColors.keySet()) {
            if (player.hasPermission("ossentials.chatcolor." + name)) {
                String colorCode = chatColors.get(name);
                displayList.add(ColorUtil.translate(colorCode + name));
            }
        }
        
        return String.join("<gray>, </gray>", displayList);
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return Collections.emptyList();
        }
        
        Player player = (Player) sender;
        if (args.length == 1) {
            String partialName = args[0].toLowerCase();
            List<String> completions = new ArrayList<>();
            Map<String, String> chatColors = configUtil.getChatColors();
            
            for (String colorName : chatColors.keySet()) {
                // Check permission and match the partial input
                if (player.hasPermission("ossentials.chatcolor." + colorName) && 
                    StringUtil.startsWithIgnoreCase(colorName, partialName)) {
                    completions.add(colorName);
                }
            }
            
            Collections.sort(completions);
            return completions;
        }
        
        return Collections.emptyList();
    }
}