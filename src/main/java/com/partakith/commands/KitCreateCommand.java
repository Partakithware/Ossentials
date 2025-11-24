package com.partakith.commands;

import com.partakith.oCore;
import com.partakith.util.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KitCreateCommand implements CommandExecutor, Listener {

    private final ConfigUtil configUtil;
    public final static Map<UUID, String> awaitingSave = new HashMap<>(); // Tracks which player has which kit open

    public KitCreateCommand(ConfigUtil configUtil) {
        this.configUtil = configUtil;
        // Register this class as a listener when it's initialized (in oCore.java)
        Bukkit.getPluginManager().registerEvents(this, oCore.getPlugin(oCore.class));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can create/edit kits.");
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("ossentials.command.kitcreate")) {
            player.sendMessage(ChatColor.RED + "You do not have permission to create kits.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /kitcreate <name>");
            return true;
        }

        String kitName = args[0].toLowerCase();

        // Check if the kit already exists (for /kitcreate)
        if (configUtil.loadKitContents(kitName) != null) {
            player.sendMessage(ChatColor.RED + "Kit '" + kitName + "' already exists. Use /kitedit to change it.");
            return true;
        }
        
        // 1. Create a new 9-slot inventory (chest GUI)
        Inventory inv = Bukkit.createInventory(null, 9, ChatColor.AQUA + "Create Kit: " + ChatColor.GOLD + kitName);
        
        // 2. Open the inventory
        player.openInventory(inv);
        
        // 3. Track the player for saving upon close
        awaitingSave.put(player.getUniqueId(), kitName);
        
        player.sendMessage(ChatColor.YELLOW + "Place items into the chest. Items will save when you close the inventory.");
        player.sendMessage(ChatColor.YELLOW + "The kit will initially have a " + ChatColor.GOLD + "0 second" + ChatColor.YELLOW + " cooldown.");

        return true;
    }
    
    // --- LISTENER METHOD ---

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        UUID playerUUID = event.getPlayer().getUniqueId();
        
        // Check if this inventory close is relevant to a kit being created/edited
        if (awaitingSave.containsKey(playerUUID)) {
            String kitName = awaitingSave.remove(playerUUID);
            Inventory closedInv = event.getInventory();
            
            // Default to 0 seconds if creating, or load existing cooldown if editing
            long cooldown = configUtil.loadKitCooldown(kitName); 
            if (cooldown == -1) cooldown = 0; // If kit didn't exist, set to 0.

            // Save the inventory contents and the cooldown
            configUtil.saveKit(kitName, closedInv, cooldown);
            
            event.getPlayer().sendMessage(ChatColor.GREEN + "Kit '" + ChatColor.GOLD + kitName + ChatColor.GREEN + "' contents saved!");
        }
    }
}