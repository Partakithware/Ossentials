package com.partakith;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;
import java.util.logging.Logger;
import org.bukkit.command.PluginCommand; // Import for setting TabCompleter
import com.partakith.commands.FlyCommand;
import com.partakith.commands.FeedCommand;
import com.partakith.commands.SetHomeCommand; // New Import
import com.partakith.commands.SetSpawnCommand;
import com.partakith.commands.SpawnCommand;
import com.partakith.commands.HomeCommand; // New Import
import com.partakith.commands.KitCommand;
import com.partakith.commands.KitCreateCommand;
import com.partakith.commands.KitDelayCommand;
import com.partakith.commands.KitEditCommand;   // New Import
import com.partakith.commands.NickCommand;
import com.partakith.commands.KitDeleteCommand; // New Import
import com.partakith.commands.DelHomeCommand; // New Import
import com.partakith.commands.FlySpeedCommand;
import com.partakith.commands.WarpCreateCommand; // New Import
import com.partakith.commands.WarpCommand; // New Import
import com.partakith.commands.WarpDelCommand; // New Import
import com.partakith.commands.TpaCommand; // New Import
import com.partakith.commands.TpAcceptCommand; // New Import
import com.partakith.commands.TpDenyCommand; // New Import
import com.partakith.commands.UtilityGuiCommand; // New Import
import com.partakith.commands.ChatColorCommand;
import com.partakith.commands.ChatColorTabCompleter;
import com.partakith.commands.RepairCommand;
import com.partakith.commands.EnderChestCommand;
import com.partakith.util.ConfigUtil; // New Import
import com.partakith.util.CooldownUtil;
import com.partakith.listeners.PlayerListener; // New Import
import com.partakith.listeners.ChatListener; // New Import
import com.partakith.listeners.PermissionUpdateListener; // NEW IMPORT
import com.partakith.managers.CooldownManager; // New Import
import com.partakith.managers.TeleportManager; // New Import





public class oCore extends JavaPlugin {

    // Get the logger instance for the plugin
    private static final Logger LOGGER = Logger.getLogger("Ossentials");
    private ConfigUtil configUtil; // Instance of the utility class
    private CooldownManager cooldownManager; // New Field
    private TeleportManager teleportManager; // New Field
    private CooldownUtil cooldownUtil;
    /**
     * Called when the plugin is enabled (loaded by the server).
     */
    @Override
    public void onEnable() {
        // Log a message to the console indicating the plugin has started
        LOGGER.info("*******************************************");
        LOGGER.info("  Ossentials Core - Version 1.0.0 Enabled!  ");
        LOGGER.info("  Author: Partakith                             ");
        LOGGER.info("*******************************************");

        // 1. Initialize Configuration
        this.saveDefaultConfig(); // Creates config.yml if it doesn't exist
        this.configUtil = new ConfigUtil(this);
        
        // 1. Initialize Managers
        this.cooldownManager = new CooldownManager(); // New initialization
        this.teleportManager = new TeleportManager(this); // New initialization
        // Initialize Cooldown Utility
        cooldownUtil = new CooldownUtil(this, configUtil);
        
        // TODO: Register commands and event listeners here
        // --- Register Commands ---
        // --- Register Listeners (The missing step!) ---
        // We pass the instance of PlayerListener and 'this' (the plugin instance)
        getServer().getPluginManager().registerEvents(new PlayerListener(configUtil), this);
        
        // This is the line that ensures new players are teleported on first join.
        
        // Register the NEW ChatListener
        getServer().getPluginManager().registerEvents(new ChatListener(this, configUtil), this);
        
        getServer().getPluginManager().registerEvents(new PermissionUpdateListener(this, configUtil), this); // NEW LISTENER
        
        // Spawn Commands
        getCommand("spawn").setExecutor(new SpawnCommand(configUtil)); // Requires ConfigUtil
        getCommand("setspawn").setExecutor(new SetSpawnCommand(configUtil)); // Requires ConfigUtil
        
        // Basic Commands
        getCommand("fly").setExecutor(new FlyCommand());
        getCommand("feed").setExecutor(new FeedCommand());
        
        // Fly Speed Command (with TabCompleter)
        FlySpeedCommand flySpeedExecutor = new FlySpeedCommand();
        PluginCommand flySpeedCommand = getCommand("flyspeed");
        flySpeedCommand.setExecutor(flySpeedExecutor);
        flySpeedCommand.setTabCompleter(flySpeedExecutor);
        
        // Home System Commands
        getCommand("sethome").setExecutor(new SetHomeCommand());
        
        // Home command needs both the Executor and the TabCompleter
        HomeCommand homeCommandExecutor = new HomeCommand();
        PluginCommand homePluginCommand = getCommand("home");
        homePluginCommand.setExecutor(homeCommandExecutor);
        homePluginCommand.setTabCompleter(homeCommandExecutor);

        getCommand("delhome").setExecutor(new DelHomeCommand());
        
        // --- Warp System Commands ---
        getCommand("warpcreate").setExecutor(new WarpCreateCommand(configUtil));
        getCommand("warpdel").setExecutor(new WarpDelCommand(configUtil));

        // Warp command needs both the Executor and the TabCompleter
        WarpCommand warpCommandExecutor = new WarpCommand(configUtil);
        PluginCommand warpPluginCommand = getCommand("warp");
        warpPluginCommand.setExecutor(warpCommandExecutor);
        warpPluginCommand.setTabCompleter(warpCommandExecutor);
        
        // --- Kit System Commands ---
        // KitCreate and KitEdit need the configUtil for saving/loading
        getCommand("kitcreate").setExecutor(new KitCreateCommand(configUtil));
        getCommand("kitedit").setExecutor(new KitEditCommand(configUtil));
        getCommand("kitdelete").setExecutor(new KitDeleteCommand(configUtil));
        getCommand("kitdelay").setExecutor(new KitDelayCommand(configUtil));
        
        // Kit command needs both configUtil and cooldownManager
        KitCommand kitExecutor = new KitCommand(configUtil, cooldownManager);
        PluginCommand kitPluginCommand = getCommand("kit");
        kitPluginCommand.setExecutor(kitExecutor);
        kitPluginCommand.setTabCompleter(kitExecutor);
        
        // --- Portable Utility GUIs ---
        UtilityGuiCommand utilityGuiExecutor = new UtilityGuiCommand();
        
        getCommand("craft").setExecutor(utilityGuiExecutor);
        getCommand("anvil").setExecutor(utilityGuiExecutor);
        getCommand("stonecutter").setExecutor(utilityGuiExecutor);
        getCommand("furnace").setExecutor(utilityGuiExecutor);
        getCommand("enchant").setExecutor(utilityGuiExecutor);
        getCommand("loom").setExecutor(utilityGuiExecutor);
        getCommand("grindstone").setExecutor(utilityGuiExecutor);
        getCommand("smoker").setExecutor(utilityGuiExecutor);
        getCommand("smithingtable").setExecutor(utilityGuiExecutor);
        getCommand("cartography").setExecutor(utilityGuiExecutor);
        getCommand("blastfurnace").setExecutor(utilityGuiExecutor);
        
        // --- Teleport Request Commands ---
        TpaCommand tpaExecutor = new TpaCommand(teleportManager);
        getCommand("tpa").setExecutor(tpaExecutor);
        getCommand("tpahere").setExecutor(tpaExecutor); // Tpa and Tpahere share the same executor
        getCommand("tpaccept").setExecutor(new TpAcceptCommand(teleportManager));
        getCommand("tpdeny").setExecutor(new TpDenyCommand(teleportManager));
        
        // --- Nickname Command ---
        PluginCommand nickCommand = getCommand("nick");
        NickCommand nickExecutor = new NickCommand(configUtil);
        nickCommand.setExecutor(nickExecutor);
        nickCommand.setAliases(java.util.List.of("nickname")); // Alias registration
        
        // Register ChatColor Command
        getCommand("chatcolor").setExecutor(new ChatColorCommand(this, configUtil));
        getCommand("chatcolor").setTabCompleter(new ChatColorTabCompleter(configUtil)); // <-- This is the new line
        
        // Register Repair Command (handles /repair and /repairall)
        RepairCommand repairCommand = new RepairCommand(this, cooldownUtil);
        getCommand("repair").setExecutor(repairCommand);
        getCommand("repairall").setExecutor(repairCommand);
        
        // 2. Define and load the config key
        final String CONFIG_KEY = "enable-multi-page-enderchest";
        
        // Ensure the default exists if the config is brand new
        if (!getConfig().isSet(CONFIG_KEY)) {
            getConfig().set(CONFIG_KEY, true); // Default to true (enabled)
            saveConfig();
        }
        
        boolean isMultiPageEnabled = getConfig().getBoolean(CONFIG_KEY, true);
        
        // 3. Register Ender Chest Commands and Listener
        // NOTE: The constructor now takes the boolean flag.
        EnderChestCommand enderChestCommand = new EnderChestCommand(this, isMultiPageEnabled); 
        
        // Register commands
        Objects.requireNonNull(getCommand("ec")).setExecutor(enderChestCommand);
        Objects.requireNonNull(getCommand("enderchest")).setExecutor(enderChestCommand);
        Objects.requireNonNull(getCommand("ecopen")).setExecutor(enderChestCommand);
        
        // Register listener (needed whether or not multi-page is enabled, to handle events if enabled)
        getServer().getPluginManager().registerEvents(enderChestCommand, this);
        
        LOGGER.info("All essential commands registered successfully!");
        
    }

    /**
     * Called when the plugin is disabled (unloaded by the server).
     */
    @Override
    public void onDisable() {
        // Log a message to the console indicating the plugin is shutting down
        LOGGER.info("Ossentials Core - Version 1.0.0 Disabled. Goodbye!");

        // TODO: Save any necessary data here
    }
}