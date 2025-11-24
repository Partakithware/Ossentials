package com.partakith.commands;

import com.partakith.managers.CooldownManager;
import com.partakith.util.ConfigUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class KitCommand implements CommandExecutor, TabCompleter {

    private final ConfigUtil configUtil;
    private final CooldownManager cooldownManager;
    private static final String BASE_PERM = "ossentials.command.kit";

    public KitCommand(ConfigUtil configUtil, CooldownManager cooldownManager) {
        this.configUtil = configUtil;
        this.cooldownManager = cooldownManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can claim kits.");
            return true;
        }

        Player player = (Player) sender;
        Set<String> allKits = configUtil.getKitNames();

        // 1. Handle command without arguments (List available kits)
        if (args.length == 0) {
            String kitList = allKits.stream()
                .filter(kit -> player.hasPermission(BASE_PERM + "." + kit) || player.hasPermission(BASE_PERM + ".*"))
                .sorted()
                .collect(Collectors.joining(ChatColor.GRAY + ", " + ChatColor.AQUA));
            
            if (kitList.isEmpty()) {
                player.sendMessage(ChatColor.RED + "There are no kits available for you to claim.");
            } else {
                player.sendMessage(ChatColor.YELLOW + "Available Kits: " + ChatColor.AQUA + kitList);
            }
            return true;
        }

        String kitName = args[0].toLowerCase();
        
        // 2. Validate Kit Existence
        String base64Contents = configUtil.loadKitContents(kitName);
        if (base64Contents == null) {
            player.sendMessage(ChatColor.RED + "Kit '" + ChatColor.GOLD + kitName + ChatColor.RED + "' not found.");
            return true;
        }

        // 3. Check Access Permission (ossentials.command.kit.<kitname> or ossentials.command.kit.*)
        if (!player.hasPermission(BASE_PERM + "." + kitName) && !player.hasPermission(BASE_PERM + ".*")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to claim the kit '" + ChatColor.GOLD + kitName + ChatColor.RED + "'.");
            return true;
        }

        // 4. Check Cooldown
        long delaySeconds = configUtil.loadKitCooldown(kitName);

        if (delaySeconds > 0 && !cooldownManager.isReady(player.getUniqueId(), kitName)) {
            long remaining = cooldownManager.getRemainingCooldown(player.getUniqueId(), kitName);
            long hours = remaining / 3600;
            long minutes = (remaining % 3600) / 60;
            long seconds = remaining % 60;

            String timeString = String.format("%dh %dm %ds", hours, minutes, seconds);
            
            player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.GOLD + timeString + ChatColor.RED + " before claiming this kit again.");
            return true;
        }

        // 5. Grant Kit Items
        ItemStack[] items = ConfigUtil.inventoryFromBase64(base64Contents);

        // FIX: Filter out null items before attempting to add them to the inventory.
        ItemStack[] nonNullItems = java.util.Arrays.stream(items)
                                                    .filter(java.util.Objects::nonNull)
                                                    .toArray(ItemStack[]::new);

        if (nonNullItems.length > 0) {
            // Give items and drop any that don't fit
            player.getInventory().addItem(nonNullItems).values().forEach(
                item -> player.getWorld().dropItemNaturally(player.getLocation(), item)
            );
        }

        // 6. Set Cooldown
        if (delaySeconds > 0) {
            cooldownManager.setCooldown(player.getUniqueId(), kitName, delaySeconds);
        }

        player.sendMessage(ChatColor.GREEN + "You have successfully claimed the kit: " + ChatColor.GOLD + kitName + ChatColor.GREEN + "!");

        return true;
    }

    // --- Tab Completer Implementation ---
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player)) {
            return Collections.emptyList();
        }
        
        Player player = (Player) sender;
        
        if (args.length == 1) {
            String partialName = args[0].toLowerCase();

            // Suggest only kits the player has permission to use
            return configUtil.getKitNames().stream()
                        .filter(kit -> kit.startsWith(partialName))
                        .filter(kit -> player.hasPermission(BASE_PERM + "." + kit) || player.hasPermission(BASE_PERM + ".*"))
                        .sorted()
                        .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }
}