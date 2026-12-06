package com.kiwmenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

public class MenuGUI {

    public static final Component MEMBER_TITLE = Component.text("Kiw Menu - Member", NamedTextColor.DARK_AQUA, TextDecoration.BOLD);
    public static final Component TPA_TITLE = Component.text("Pilih Player TPA", NamedTextColor.AQUA, TextDecoration.BOLD);
    public static final Component ADMIN_TITLE = Component.text("Kiw Menu - Admin", NamedTextColor.DARK_RED, TextDecoration.BOLD);
    public static final Component ADMIN_PLAYERS_TITLE = Component.text("Admin - Pilih Player", NamedTextColor.RED, TextDecoration.BOLD);
    public static final Component ADMIN_ACTION_TITLE = Component.text("Admin - Aksi Player", NamedTextColor.GOLD, TextDecoration.BOLD);

    public static void openMemberMenu(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, MEMBER_TITLE);
        fillGlass(gui);

        gui.setItem(10, createItem(Material.RED_BED, "§aSpawn", List.of("§7Teleport ke titik spawn dunia.")));
        gui.setItem(11, createItem(Material.ENDER_PEARL, "§bRandom Teleport (RTP)", List.of("§7Teleport ke lokasi acak.")));
        gui.setItem(12, createItem(Material.COMPASS, "§3TPA ke Player", List.of("§7Kirim permintaan teleport ke player online.")));
        gui.setItem(13, createItem(Material.OAK_DOOR, "§eSetHome & Home", List.of(
                "§7Klik Kiri: Teleport ke Home",
                "§7Klik Kanan: Simpan lokasi Home saat ini"
        )));
        gui.setItem(14, createItem(Material.GOLDEN_APPLE, "§6Heal & Feed", List.of("§7Pulihkan darah dan rasa lapar.")));
        gui.setItem(15, createItem(Material.CRAFTING_TABLE, "§dWorkbench", List.of("§7Buka meja crafting portabel.")));

        if (player.hasPermission("kiwmenu.admin")) {
            gui.setItem(22, createItem(Material.COMMAND_BLOCK, "§c§lAdmin Menu", List.of(
                    "§7Buka panel kontrol admin.",
                    "§aStatus: Diizinkan"
            )));
        } else {
            gui.setItem(22, createItem(Material.BARRIER, "§8Admin Menu (Terkunci)", List.of(
                    "§7Khusus Admin / OP.",
                    "§cButuh izin kiwmenu.admin"
            )));
        }

        player.openInventory(gui);
    }

    public static void openTpaSelectMenu(Player player) {
        List<Player> targets = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!p.getUniqueId().equals(player.getUniqueId())) {
                targets.add(p);
            }
        }

        Inventory gui = Bukkit.createInventory(null, 27, TPA_TITLE);
        fillGlass(gui);

        int index = 0;
        for (Player target : targets) {
            if (index >= 18) break;
            gui.setItem(index++, createHead(target, List.of("§7Klik untuk kirim permintaan TPA")));
        }

        gui.setItem(22, createItem(Material.ARROW, "§e← Kembali", List.of("§7Kembali ke Member Menu")));
        player.openInventory(gui);
    }

    public static void openAdminMenu(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, ADMIN_TITLE);
        fillGlass(gui);

        gui.setItem(10, createItem(Material.DIAMOND_BLOCK, "§bGamemode Creative", List.of("§7Ubah mode ke Creative.")));
        gui.setItem(11, createItem(Material.GRASS_BLOCK, "§aGamemode Survival", List.of("§7Ubah mode ke Survival.")));
        gui.setItem(12, createItem(Material.PLAYER_HEAD, "§eKelola Player", List.of("§7Heal, TP, atau Kick player online.")));
        gui.setItem(13, createItem(Material.SUNFLOWER, "§6Set Siang Hari", List.of("§7Ubah waktu dunia menjadi siang.")));
        gui.setItem(14, createItem(Material.BUCKET, "§9Clear Weather", List.of("§7Hentikan hujan dan badai.")));
        gui.setItem(16, createItem(Material.BARRIER, "§cKill All Mobs", List.of("§7Bersihkan monster di radius 50 blok.")));

        gui.setItem(22, createItem(Material.ARROW, "§e← Kembali ke Member Menu", List.of("§7Kembali ke menu utama.")));
        player.openInventory(gui);
    }

    public static void openAdminPlayerList(Player admin) {
        Inventory gui = Bukkit.createInventory(null, 27, ADMIN_PLAYERS_TITLE);
        fillGlass(gui);

        int slot = 0;
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (slot >= 18) break;
            gui.setItem(slot++, createHead(target, List.of("§7Klik untuk memilih aksi untuk player ini")));
        }

        gui.setItem(22, createItem(Material.ARROW, "§e← Kembali ke Admin Menu", List.of("§7Kembali ke panel admin.")));
        admin.openInventory(gui);
    }

    public static void openAdminPlayerAction(Player admin, Player target) {
        Inventory gui = Bukkit.createInventory(null, 27, ADMIN_ACTION_TITLE);
        fillGlass(gui);

        gui.setItem(4, createHead(target, List.of("§7Target: §f" + target.getName())));
        gui.setItem(11, createItem(Material.GOLDEN_APPLE, "§aHeal & Feed Target", List.of("§7Pulihkan HP & lapar §f" + target.getName())));
        gui.setItem(13, createItem(Material.ENDER_PEARL, "§bTeleport ke Target", List.of("§7Pindah ke lokasi §f" + target.getName())));
        gui.setItem(15, createItem(Material.REDSTONE_BLOCK, "§cKick Target", List.of("§7Keluarkan §f" + target.getName() + " dari server")));

        gui.setItem(22, createItem(Material.ARROW, "§e← Kembali ke Daftar Player", List.of("§7Pilih player lain.")));
        admin.openInventory(gui);
    }

    private static ItemStack createHead(Player target, List<String> lore) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(target);
            meta.displayName(Component.text("§f" + target.getName()).decoration(TextDecoration.ITALIC, false));
            meta.lore(lore.stream().map(line -> Component.text(line).decoration(TextDecoration.ITALIC, false)).toList());
            head.setItemMeta(meta);
        }
        return head;
    }

    private static ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name).decoration(TextDecoration.ITALIC, false));
            meta.lore(lore.stream().map(line -> Component.text(line).decoration(TextDecoration.ITALIC, false)).toList());
            item.setItemMeta(meta);
        }
        return item;
    }

    private static void fillGlass(Inventory inv) {
        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, glass);
        }
    }
  }
                    
