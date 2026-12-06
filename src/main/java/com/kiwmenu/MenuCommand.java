package com.kiwmenu;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class MenuCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Command ini hanya bisa dijalankan oleh player.");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("tpaccept")) {
            UUID requesterId = KiwMenuPlugin.getInstance().getTpaRequests().remove(player.getUniqueId());
            if (requesterId == null) {
                player.sendMessage("§cTidak ada permintaan TPA yang masuk.");
                return true;
            }
            Player requester = Bukkit.getPlayer(requesterId);
            if (requester == null || !requester.isOnline()) {
                player.sendMessage("§cPlayer pengirim TPA sudah offline.");
                return true;
            }
            requester.teleport(player.getLocation());
            requester.sendMessage("§a" + player.getName() + " menerima TPA kamu!");
            player.sendMessage("§aTPA dari " + requester.getName() + " diterima.");
            return true;
        }

        MenuGUI.openMemberMenu(player);
        return true;
    }
}
