package com.partakith.commands;

import com.partakith.managers.TeleportManager;
import com.partakith.managers.TeleportRequest;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpAcceptCommand implements CommandExecutor {

    private final TeleportManager teleportManager;

    public TpAcceptCommand(TeleportManager teleportManager) {
        this.teleportManager = teleportManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can accept teleport requests.");
            return true;
        }

        Player target = (Player) sender;
        if (!target.hasPermission("ossentials.command.tpaccept")) {
            target.sendMessage(ChatColor.RED + "You do not have permission to accept requests.");
            return true;
        }

        // 1. Get the pending request addressed to the target (the sender)
        TeleportRequest request = teleportManager.getRequest(target.getUniqueId());

        if (request == null) {
            target.sendMessage(ChatColor.RED + "You have no pending teleport requests.");
            return true;
        }
        
        // 2. Resolve requester and final locations
        Player requester = Bukkit.getPlayer(request.getRequesterUUID());
        
        // Check if requester is still online
        if (requester == null || !requester.isOnline()) {
            target.sendMessage(ChatColor.RED + "The player who requested teleport is no longer online.");
            teleportManager.removeRequest(target.getUniqueId());
            return true;
        }

        Location requesterLoc = request.getOriginalLocation();
        Location targetLoc = target.getLocation();

        // 3. Perform Teleportation
        Location finalDestination;
        Player teleportee;
        
        if (request.isTpaHere()) {
            // TPAHERE: Requester comes to the target
            finalDestination = targetLoc;
            teleportee = requester;
        } else {
            // TPA: Requester goes to the target
            finalDestination = targetLoc;
            teleportee = requester;
        }

        teleportee.teleport(finalDestination);

        // 4. Send Confirmation Messages
        String actionVerb = request.isTpaHere() ? "came to you" : "teleported to them";
        requester.sendMessage(ChatColor.GREEN + "Your request was accepted! You have " + actionVerb + ".");
        target.sendMessage(ChatColor.GREEN + "You accepted " + ChatColor.GOLD + requester.getName() + ChatColor.GREEN + "'s request. They have " + actionVerb + ".");

        // 5. Clean up
        teleportManager.removeRequest(target.getUniqueId());

        return true;
    }
}