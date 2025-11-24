package com.partakith.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

import java.util.Locale;

public class UtilityGuiCommand implements CommandExecutor {

    private static final String BASE_PERM = "ossentials.command.";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can open utility GUIs.");
            return true;
        }

        Player player = (Player) sender;
        String commandLabel = label.toLowerCase(Locale.ROOT);
        String permission = BASE_PERM + commandLabel;

        // 1. Permission Check
        if (!player.hasPermission(permission)) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use /" + label + ".");
            return true;
        }

        // 2. Open the functional GUI using Player methods (where available)
        boolean success = true;
        String guiName = "";

        switch (commandLabel) {
            case "craft":
                // Functional Workbench
                player.openWorkbench(null, true); 
                guiName = "Workbench";
                break;
            case "anvil":
                // Functional Anvil
                player.openAnvil(null, true);
                guiName = "Anvil";
                break;
            case "enchant":
                // Functional Enchanting Table
                player.openEnchanting(null, true);
                guiName = "Enchanting Table";
                break;
            case "cartography":
                // Functional Cartography Table (Requires Paper/modern Spigot)
                player.openCartographyTable(null, true);
                guiName = "Cartography Table";
                break;
            case "loom":
                // Functional Loom
                player.openLoom(null, true);
                guiName = "Loom";
                break;
            case "grindstone":
                // Functional Grindstone
                player.openGrindstone(null, true);
                guiName = "Grindstone";
                break;
            case "smithingtable":
                // Functional Smithing Table
                player.openSmithingTable(null, true);
                guiName = "Smithing Table";
                break;
            case "stonecutter":
                // Functional Stonecutter
                player.openStonecutter(null, true);
                guiName = "Stonecutter";
                break;

            // --- Inventory Types Without direct Functional Player Methods ---
            // These still require a block entity to be spoofed or a custom container
            case "furnace":
            case "smoker":
            case "blastfurnace":
                // For containers that require processing (fuel/cook time), a simple Bukkit.createInventory is insufficient
                // We will open the visual container for now, but inform the user of the limitation.
                InventoryType type = InventoryType.valueOf(commandLabel.toUpperCase(Locale.ROOT));
                Inventory gui = player.getServer().createInventory(null, type, ChatColor.GOLD + "Portable " + commandLabel);
                player.openInventory(gui);
                
                player.sendMessage(ChatColor.YELLOW + "Opened portable " + commandLabel + ChatColor.YELLOW + ". Note: This GUI does not actively cook or consume fuel.");
                return true;
                
            default:
                success = false;
                break;
        }
        
        // 3. Send Success Message for Functional GUIs
        if (success) {
            player.sendMessage(ChatColor.GREEN + "Opened portable " + ChatColor.AQUA + guiName + ChatColor.GREEN + ".");
            return true;
        } else {
            player.sendMessage(ChatColor.RED + "Error: Unknown utility command or command not supported.");
            return true;
        }
    }
}