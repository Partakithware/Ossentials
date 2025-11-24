package com.partakith.commands;

import com.partakith.util.ConfigUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ChatColorTabCompleter implements TabCompleter {

    private final ConfigUtil configUtil;
    private static final String DEFAULT_COLOR_NAME = "default";

    public ChatColorTabCompleter(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        // Only provide completions if the sender has the permission
        if (!sender.hasPermission("ossentials.command.chatcolor")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            // Get all available color names from the configuration
            List<String> availableColors = new ArrayList<>(configUtil.getChatColors().keySet());
            
            // Always include the reset option
            availableColors.add(DEFAULT_COLOR_NAME); 

            // Filter the list based on what the user has typed (args[0])
            List<String> completions = availableColors.stream()
                .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                .sorted() // Sort alphabetically
                .collect(Collectors.toList());
            
            return completions;
        }

        // For more than 1 argument, don't provide completions
        return new ArrayList<>(); 
    }
}