package com.partakith.commands;

import com.partakith.oCore;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.persistence.PersistentDataType;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles the /ec and /enderchest commands, and the multi-page Ender Chest logic,
 * including storage via Persistent Data Containers (PDC) and GUI navigation.
 */
public class EnderChestCommand implements CommandExecutor, Listener {

    private final oCore plugin;
    private final boolean isMultiPageEnabled; // NEW FIELD for config setting
    private static final String ENDERCHEST_PERMISSION = "ossentials.command.enderchest";
    private static final String ADMIN_PERMISSION = "ossentials.command.enderchest.admin";
    private static final String PAGES_PERMISSION_PREFIX = "ossentials.enderchest.pages.";

    public EnderChestCommand(oCore plugin, boolean isMultiPageEnabled) { // UPDATED CONSTRUCTOR
        this.plugin = plugin;
        this.isMultiPageEnabled = isMultiPageEnabled; // Store config value
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command is for players only!");
            return true;
        }

        Player player = (Player) sender;
        String command = cmd.getName().toLowerCase(Locale.ROOT);
        Player target = player; // Default to player for /ec

        if (command.equals("ec") || command.equals("enderchest")) {
            if (!player.hasPermission(ENDERCHEST_PERMISSION)) {
                player.sendMessage(ChatColor.RED + "You don't have permission to use this.");
                return true;
            }

            if (isMultiPageEnabled) {
                this.openVault(player, 1); // Open custom vault
            } else {
                player.openInventory(player.getEnderChest()); // Open vanilla EC
            }
            return true;
        }

        if (command.equals("ecopen")) {
            if (!player.hasPermission(ADMIN_PERMISSION)) {
                player.sendMessage(ChatColor.RED + "You don't have permission to open other players' chests.");
                return true;
            }
            if (args.length < 1) {
                player.sendMessage(ChatColor.RED + "Usage: /ecopen <player>");
                return true;
            }
            
            target = Bukkit.getPlayerExact(args[0]);

            if (target == null) {
                player.sendMessage(ChatColor.RED + "Player not found: " + args[0]);
                return true;
            }
            
            if (isMultiPageEnabled) {
                this.openVault(target, 1); // Open custom vault
            } else {
                player.openInventory(target.getEnderChest()); // Open vanilla EC
            }
            
            player.sendMessage(ChatColor.GREEN + "Opened " + target.getName() + "'s Ender Chest.");
            return true;
        }
        return false;
    }

    /**
     * Opens the specified page of the multi-page Ender Chest vault.
     * This method is only called if isMultiPageEnabled is true.
     */
    private void openVault(Player player, int page) {
        int maxPages = this.getMaxPages(player);
        int size = this.getVaultSize(player, page, maxPages);
        
        TextComponent title = Component.text("Ender Chest - Page " + page, NamedTextColor.DARK_PURPLE);
        Inventory vault = Bukkit.createInventory(null, size, title);
        
        vault.setContents(this.loadFromStorage(player, page, size));
        this.addNavButtons(vault, page, maxPages);
        
        player.openInventory(vault);
    }

    /*
     * EVENT HANDLERS
     */

    /**
     * Prevents physical Ender Chest interaction and opens the virtual vault instead, 
     * but only if the multi-page system is enabled.
     */
    @EventHandler
    public void onEnderChestOpen(PlayerInteractEvent event) {
        // Only run if multi-page is enabled, otherwise, let vanilla behaviour handle it.
        if (!isMultiPageEnabled) {
            return;
        }
        
        if (event.getClickedBlock() == null || event.getClickedBlock().getType() != Material.ENDER_CHEST) {
            return;
        }
        
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);
            Player player = event.getPlayer();
            
            if (player.hasPermission(ENDERCHEST_PERMISSION)) {
            	this.openVault(player, 1);
            } else {
                // If they have the command enabled but lack permission, send message
            	this.openVault(player, 1);
            }
        }
    }

    /**
     * Saves inventory contents when the virtual vault is closed.
     * Only processes if multi-page is enabled.
     */
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!isMultiPageEnabled) return;

        String plainTitle = PlainTextComponentSerializer.plainText().serialize(event.getView().title());
        if (!plainTitle.startsWith("Ender Chest - Page ")) {
            return;
        }
        
        Player player = (Player) event.getPlayer();
        int page = this.getPageNumber(plainTitle);
        int maxPages = this.getMaxPages(player);
        
        int size = this.getVaultSize(player, page, maxPages); 
        
        this.saveToStorage(player, event.getInventory().getContents(), page, size);
    }

    /**
     * Handles navigation button clicks within the virtual vault.
     * Only processes if multi-page is enabled.
     */
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!isMultiPageEnabled) return;
        
        String plainTitle = PlainTextComponentSerializer.plainText().serialize(event.getView().title());
        if (!plainTitle.startsWith("Ender Chest - Page ")) {
            return;
        }
        // ... (rest of the navigation logic remains the same) ...
        
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null) {
            return;
        }
        
        Material type = clicked.getType();
        
        // Check if the clicked item is a navigation button
        if (type == Material.RED_STAINED_GLASS_PANE || type == Material.GREEN_STAINED_GLASS_PANE) {
            event.setCancelled(true);
            Player player = (Player) event.getWhoClicked();
            
            int currentPage = this.getPageNumber(plainTitle);
            int maxPages = this.getMaxPages(player);
            
            int targetPage;
            
            if (type == Material.RED_STAINED_GLASS_PANE) {
                targetPage = Math.max(1, currentPage - 1); // Previous Page
            } else {
                targetPage = Math.min(maxPages, currentPage + 1); // Next Page
            }
            
            // Save the current page before moving
            int size = this.getVaultSize(player, currentPage, maxPages);
            this.saveToStorage(player, event.getInventory().getContents(), currentPage, size);
            
            // Open the new page
            this.openVault(player, targetPage);
        }
    }
    
    /*
     * STORAGE UTILITIES (No change needed here as they only support the custom system)
     * saveToStorage, loadFromStorage, getKeyForPage, getPageNumber, getMaxPages, getVaultSize, addNavButtons
     */
    private void saveToStorage(Player player, ItemStack[] contents, int page, int size) {
        try {
            // Trim the contents to the allowed size (important for 27 vs 54 slot vaults)
            ItemStack[] trimmed = Arrays.copyOf(contents, size);
            
            // Serialize to byte array and then Base64 encode for string storage in PDC
            byte[] data = ItemStack.serializeItemsAsBytes(Arrays.asList(trimmed));
            String encoded = Base64.getEncoder().encodeToString(data);
            
            player.getPersistentDataContainer().set(this.getKeyForPage(page), PersistentDataType.STRING, encoded);
        }
        catch (Exception e) {
            plugin.getLogger().warning("Failed to save Ender Chest page " + page + " for " + player.getName() + ": " + e.getMessage());
        }
    }

    private ItemStack[] loadFromStorage(Player player, int page, int size) {
        NamespacedKey key = this.getKeyForPage(page);
        
        if (!player.getPersistentDataContainer().has(key, PersistentDataType.STRING)) {
            // Return an empty inventory if data doesn't exist
            return new ItemStack[size];
        }
        
        try {
            String encoded = player.getPersistentDataContainer().get(key, PersistentDataType.STRING);
            if (encoded == null || encoded.isEmpty()) {
                return new ItemStack[size];
            }
            
            byte[] data = Base64.getDecoder().decode(encoded);
            // Deserialize back into an array of ItemStacks
            ItemStack[] items = ItemStack.deserializeItemsFromBytes(data);
            
            // Copy loaded items into a new array of the correct size
            ItemStack[] array = new ItemStack[size];
            System.arraycopy(items, 0, array, 0, Math.min(array.length, items.length));
            
            return array;
        }
        catch (Exception e) {
            plugin.getLogger().warning("Failed to load Ender Chest page " + page + " for " + player.getName() + ": " + e.getMessage());
            return new ItemStack[size];
        }
    }

    private NamespacedKey getKeyForPage(int page) {
        return new NamespacedKey(plugin, "ender_vault_page_" + page);
    }

    private int getPageNumber(String title) {
        try {
            return Integer.parseInt(title.replace("Ender Chest - Page ", "").trim());
        }
        catch (NumberFormatException e) {
            return 1;
        }
    }

    private int getMaxPages(Player player) {
        int max = 0;
        Pattern pattern = Pattern.compile("^" + Pattern.quote(PAGES_PERMISSION_PREFIX) + "(\\d+)$");

        for (PermissionAttachmentInfo perm : player.getEffectivePermissions()) {
            Matcher m = pattern.matcher(perm.getPermission().toLowerCase(Locale.ROOT));
            if (m.matches()) {
                try {
                    int n = Integer.parseInt(m.group(1));
                    if (n > max) {
                        max = n;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore permissions with non-integer page numbers
                }
            }
        }
        return Math.max(max, 1);
    }

    private int getVaultSize(Player player, int page, int maxPages) {
        return maxPages > 1 || page > 1 || player.hasPermission(PAGES_PERMISSION_PREFIX + 1) ? 54 : 27;
    }

    private void addNavButtons(Inventory inv, int page, int maxPages) {
        int size = inv.getSize();
        
        if (size < 54) {
            return;
        }

        if (page > 1) {
            ItemStack red = new ItemStack(Material.RED_STAINED_GLASS_PANE);
            ItemMeta meta = red.getItemMeta();
            meta.displayName(Component.text("Previous Page", NamedTextColor.RED));
            red.setItemMeta(meta);
            inv.setItem(size - 9, red); 
        }

        if (page < maxPages) {
            ItemStack green = new ItemStack(Material.GREEN_STAINED_GLASS_PANE);
            ItemMeta meta = green.getItemMeta();
            meta.displayName(Component.text("Next Page", NamedTextColor.GREEN));
            green.setItemMeta(meta);
            inv.setItem(size - 1, green);
        }
    }
}