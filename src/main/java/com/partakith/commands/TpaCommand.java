package com.partakith.commands;

import com.partakith.managers.TeleportManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.Locale;

public class TpaCommand implements CommandExecutor {
    
    private final TeleportManager teleportManager;

    public TpaCommand(TeleportManager teleportManager) {
        this.teleportManager = teleportManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can send teleport requests.");
            return true;
        }

        Player requester = (Player) sender;
        boolean isTpaHere = label.toLowerCase(Locale.ROOT).equals("tpahere");
        
        // Permission Check (assuming a base permission for TPA)
        String perm = isTpaHere ? "ossentials.command.tpahere" : "ossentials.command.tpa";
        if (!requester.hasPermission(perm)) {
            requester.sendMessage(ChatColor.RED + "You do not have permission to use /" + label + ".");
            return true;
        }

        if (args.length == 0) {
            requester.sendMessage(ChatColor.RED + "Usage: /" + label + " <player>");
            return true;
        }
        
        // 1. Find the target player
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null || !target.isOnline()) {
            requester.sendMessage(ChatColor.RED + "Player '" + args[0] + "' is not online.");
            return true;
        }
        
        if (target.equals(requester)) {
            requester.sendMessage(ChatColor.RED + "You cannot teleport to yourself.");
            return true;
        }

        // 2. Check for an already pending request to the target
        if (teleportManager.getRequest(target.getUniqueId()) != null) {
            requester.sendMessage(ChatColor.YELLOW + target.getName() + " already has a pending teleport request.");
            return true;
        }

        // 3. Create and store the request
        teleportManager.createRequest(requester, target, isTpaHere);
        
        // 4. Send messages
        requester.sendMessage(ChatColor.GREEN + "Teleport request sent to " + ChatColor.GOLD + target.getName() + ChatColor.GREEN + "!");

        String targetAction = isTpaHere ? "teleport to you" : "teleport to them";
        
        target.sendMessage("-----------------------------------------------------");
        target.sendMessage(ChatColor.AQUA + requester.getName() + ChatColor.YELLOW + " is requesting you to " + targetAction + ".");
        target.sendMessage(ChatColor.GRAY + "Request expires in 60 seconds.");
        target.sendMessage(ChatColor.GREEN + "Click to Accept: " + ChatColor.AQUA + "/tpaccept");
        target.sendMessage(ChatColor.RED + "Click to Deny: " + ChatColor.AQUA + "/tpdeny");
        target.sendMessage("-----------------------------------------------------");

        return true;
    }
}