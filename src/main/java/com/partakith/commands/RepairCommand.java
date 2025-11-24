package com.partakith.commands;

import com.partakith.oCore;
import com.partakith.util.CooldownUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class RepairCommand implements CommandExecutor {

    private final oCore plugin;
    private final CooldownUtil cooldownUtil;
    
    private static final String REPAIR_PERMISSION = "ossentials.command.repair";
    private static final String REPAIR_ALL_PERMISSION = "ossentials.command.repairall";
    private static final String BYPASS_PERMISSION = "ossentials.cooldown.bypass";

    // Set of Material types that are repairable and not armor/weapons (e.g., tools, shields, Elytra)
    private static final Set<Material> REPAIRABLE_MATERIALS = new HashSet<>(Arrays.asList(
        Material.WOODEN_AXE, Material.WOODEN_HOE, Material.WOODEN_PICKAXE, Material.WOODEN_SHOVEL, Material.WOODEN_SWORD,
        Material.STONE_AXE, Material.STONE_HOE, Material.STONE_PICKAXE, Material.STONE_SHOVEL, Material.STONE_SWORD,
        Material.IRON_AXE, Material.IRON_HOE, Material.IRON_PICKAXE, Material.IRON_SHOVEL, Material.IRON_SWORD,
        Material.GOLDEN_AXE, Material.GOLDEN_HOE, Material.GOLDEN_PICKAXE, Material.GOLDEN_SHOVEL, Material.GOLDEN_SWORD,
        Material.DIAMOND_AXE, Material.DIAMOND_HOE, Material.DIAMOND_PICKAXE, Material.DIAMOND_SHOVEL, Material.DIAMOND_SWORD,
        Material.NETHERITE_AXE, Material.NETHERITE_HOE, Material.NETHERITE_PICKAXE, Material.NETHERITE_SHOVEL, Material.NETHERITE_SWORD,
        Material.FISHING_ROD, Material.SHEARS, Material.FLINT_AND_STEEL, Material.BOW, Material.CROSSBOW, Material.TRIDENT,
        Material.SHIELD, Material.ELYTRA
    ));

    public RepairCommand(oCore plugin, CooldownUtil cooldownUtil) {
        this.plugin = plugin;
        this.cooldownUtil = cooldownUtil;
        
        // Add all armor materials dynamically for completeness
        addArmorMaterials();
    }
    
    private void addArmorMaterials() {
        // Helmets
        REPAIRABLE_MATERIALS.add(Material.LEATHER_HELMET); REPAIRABLE_MATERIALS.add(Material.CHAINMAIL_HELMET);
        REPAIRABLE_MATERIALS.add(Material.IRON_HELMET); REPAIRABLE_MATERIALS.add(Material.GOLDEN_HELMET);
        REPAIRABLE_MATERIALS.add(Material.DIAMOND_HELMET); REPAIRABLE_MATERIALS.add(Material.NETHERITE_HELMET);
        // Chestplates
        REPAIRABLE_MATERIALS.add(Material.LEATHER_CHESTPLATE); REPAIRABLE_MATERIALS.add(Material.CHAINMAIL_CHESTPLATE);
        REPAIRABLE_MATERIALS.add(Material.IRON_CHESTPLATE); REPAIRABLE_MATERIALS.add(Material.GOLDEN_CHESTPLATE);
        REPAIRABLE_MATERIALS.add(Material.DIAMOND_CHESTPLATE); REPAIRABLE_MATERIALS.add(Material.NETHERITE_CHESTPLATE);
        // Leggings
        REPAIRABLE_MATERIALS.add(Material.LEATHER_LEGGINGS); REPAIRABLE_MATERIALS.add(Material.CHAINMAIL_LEGGINGS);
        REPAIRABLE_MATERIALS.add(Material.IRON_LEGGINGS); REPAIRABLE_MATERIALS.add(Material.GOLDEN_LEGGINGS);
        REPAIRABLE_MATERIALS.add(Material.DIAMOND_LEGGINGS); REPAIRABLE_MATERIALS.add(Material.NETHERITE_LEGGINGS);
        // Boots
        REPAIRABLE_MATERIALS.add(Material.LEATHER_BOOTS); REPAIRABLE_MATERIALS.add(Material.CHAINMAIL_BOOTS);
        REPAIRABLE_MATERIALS.add(Material.IRON_BOOTS); REPAIRABLE_MATERIALS.add(Material.GOLDEN_BOOTS);
        REPAIRABLE_MATERIALS.add(Material.DIAMOND_BOOTS); REPAIRABLE_MATERIALS.add(Material.NETHERITE_BOOTS);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;
        String cmdName = command.getName().toLowerCase();

        switch (cmdName) {
            case "repair":
            case "fix":
                return handleRepair(player, false); // Single item repair
            case "repairall":
            case "fixall":
                return handleRepair(player, true); // All items repair
            default:
                // This shouldn't happen if registered correctly
                return false; 
        }
    }
    
    private boolean handleRepair(Player player, boolean repairAll) {
        final String permission = repairAll ? REPAIR_ALL_PERMISSION : REPAIR_PERMISSION;
        final String configKey = repairAll ? "repairall-cooldown-seconds" : "repair-cooldown-seconds";
        final String cooldownKey = repairAll ? "repairall-cooldown" : "repair-cooldown";
        
        // 1. Permission Check
        if (!player.hasPermission(permission)) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use /" + (repairAll ? "repairall" : "repair") + ".");
            return true;
        }
        
        // 2. Cooldown Check
        long cooldown = plugin.getConfig().getLong(configKey, repairAll ? 3600L : 600L); // Default 1hr or 10min
        if (cooldown > 0 && !player.hasPermission(BYPASS_PERMISSION)) {
            if (!cooldownUtil.checkCooldown(player.getUniqueId(), cooldownKey, cooldown)) {
                long remaining = cooldownUtil.getRemainingCooldown(player.getUniqueId(), cooldownKey, cooldown);
                player.sendMessage(ChatColor.RED + "You must wait " + remaining + " seconds before using this command again.");
                return true;
            }
        }
        
        int repairedCount = 0;
        
        if (repairAll) {
            // --- Repair All Logic ---
            for (ItemStack item : player.getInventory().getContents()) {
                if (attemptRepair(item)) {
                    repairedCount++;
                }
            }
            // Check armor slots
            for (ItemStack item : player.getInventory().getArmorContents()) {
                if (attemptRepair(item)) {
                    repairedCount++;
                }
            }
            
            if (repairedCount > 0) {
                player.sendMessage(ChatColor.GREEN + "Successfully repaired " + repairedCount + " damaged item(s) in your inventory and armor slots.");
                // Set cooldown only if successful
                cooldownUtil.setCooldown(player.getUniqueId(), cooldownKey);
            } else {
                player.sendMessage(ChatColor.YELLOW + "No damaged, repairable items found in your inventory or armor slots.");
            }
            
        } else {
            // --- Single Repair Logic ---
            ItemStack item = player.getInventory().getItemInMainHand();
            
            if (item == null || item.getType() == Material.AIR) {
                player.sendMessage(ChatColor.RED + "You must hold an item to repair.");
                return false;
            }
            
            if (attemptRepair(item)) {
                player.sendMessage(ChatColor.GREEN + "Successfully repaired the " + item.getType().name().toLowerCase().replace('_', ' ') + " you were holding.");
                // Set cooldown only if successful
                cooldownUtil.setCooldown(player.getUniqueId(), cooldownKey);
            } else {
                player.sendMessage(ChatColor.YELLOW + "The item you are holding is either not damaged, or cannot be repaired.");
            }
        }

        return true;
    }

    /**
     * Attempts to repair a single ItemStack if it is damaged and repairable.
     * @param item The ItemStack to repair.
     * @return true if the item was repaired, false otherwise.
     */
    private boolean attemptRepair(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !REPAIRABLE_MATERIALS.contains(item.getType())) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta instanceof Damageable) {
            Damageable damageable = (Damageable) meta;
            if (damageable.hasDamage()) {
                // Remove damage
                damageable.setDamage(0);
                
                // If Mending enchantment is present, we should remove it 
                // as full repair bypasses the need for Mending.
                // NOTE: This step is optional and depends on your server philosophy. 
                // Keeping it here for now to simulate a clean repair.
                // item.removeEnchantment(Enchantment.MENDING); 

                item.setItemMeta(meta);
                return true;
            }
        }
        return false;
    }
}