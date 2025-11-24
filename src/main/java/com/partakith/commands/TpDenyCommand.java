package com.partakith.commands;

import com.partakith.managers.TeleportManager;
import com.partakith.managers.TeleportRequest;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpDenyCommand implements CommandExecutor {

    private final TeleportManager teleportManager;

    public TpDenyCommand(TeleportManager teleportManager) {
        this.teleportManager = teleportManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can deny teleport requests.");
            return true;
        }

        Player target = (Player) sender;
        if (!target.hasPermission("ossentials.command.tpdeny")) {
            target.sendMessage(ChatColor.RED + "You do not have permission to deny requests.");
            return true;
        }

        // 1. Get the pending request
        TeleportRequest request = teleportManager.getRequest(target.getUniqueId());

        if (request == null) {
            target.sendMessage(ChatColor.RED + "You have no pending teleport requests.");
            return true;
        }

        Player requester = Bukkit.getPlayer(request.getRequesterUUID());

        // 2. Notify players
        target.sendMessage(ChatColor.YELLOW + "Teleport request from " + ChatColor.GOLD + requester.getName() + ChatColor.YELLOW + " denied.");
        
        if (requester != null && requester.isOnline()) {
            requester.sendMessage(ChatColor.RED + target.getName() + " denied your teleport request.");
        }

        // 3. Clean up
        teleportManager.removeRequest(target.getUniqueId());

        return true;
    }
}