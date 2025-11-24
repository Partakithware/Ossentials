package com.partakith.commands;

import com.partakith.util.ConfigUtil;

import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class KitEditCommand implements CommandExecutor {

    private final ConfigUtil configUtil;

    // Use the same tracking map as KitCreateCommand to handle saving on close
    private final Map<java.util.UUID, String> awaitingSave = KitCreateCommand.awaitingSave; 

    public KitEditCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can edit kits.");
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("ossentials.command.kitedit")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to edit kits.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /kitedit <name>");
            return true;
        }

        String kitName = args[0].toLowerCase();
        
        // 1. Load the kit contents (Base64 string)
        String base64Contents = configUtil.loadKitContents(kitName);
        
        // 2. Validate existence
        if (base64Contents == null) {
            player.sendMessage(ChatColor.RED + "Kit '" + kitName + "' does not exist. Use /kitcreate to make a new one.");
            return true;
        }

        // 3. Deserialize contents and create the GUI
        ItemStack[] items = ConfigUtil.inventoryFromBase64(base64Contents);
        Inventory inv = Bukkit.createInventory(null, 9, ChatColor.AQUA + "Edit Kit: " + ChatColor.GOLD + kitName);
        
        // Set the loaded items into the inventory
        inv.setContents(items);
        
        // 4. Track the player for saving upon close
        awaitingSave.put(player.getUniqueId(), kitName);
        
        player.openInventory(inv);
        
        player.sendMessage(ChatColor.YELLOW + "Editing Kit '" + ChatColor.GOLD + kitName + ChatColor.YELLOW + "'. Items will save when you close the inventory.");

        return true;
    }
}