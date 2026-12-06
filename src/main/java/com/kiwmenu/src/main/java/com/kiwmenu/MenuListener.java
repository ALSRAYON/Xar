package com.kiwmenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class MenuListener implements Listener {

    private final KiwMenuPlugin plugin;
    private final Map<UUID, UUID> selectedAdminTarget = new HashMap<>();

    public MenuListener(KiwMenuPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.giveMenuCompass(event.getPlayer());
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (plugin.isMenuCompass(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (plugin.isMenuCompass(item)) {
            event.setCancelled(true);
            MenuGUI.openMemberMenu(event.getPlayer());
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (plugin.isMenuCompass(event.getCurrentItem()) || plugin.isMenuCompass(event.getCursor())) {
            event.setCancelled(true);
        }

        Component title = event.getView().title();
        if (!title.equals(MenuGUI.MEMBER_TITLE)
                && !title.equals(MenuGUI.TPA_TITLE)
                && !title.equals(MenuGUI.ADMIN_TITLE)
                && !title.equals(MenuGUI.ADMIN_PLAYERS_TITLE)
                && !title.equals(MenuGUI.ADMIN_ACTION_TITLE)) {
            return;
        }

        event.setCancelled(true);
        int slot = event.getRawSlot();
        ItemStack clicked = event.getCurrentItem();

        if (title.equals(MenuGUI.MEMBER_TITLE)) {
            switch (slot) {
                case 10 -> {
                    player.teleport(player.getWorld().getSpawnLocation());
                    player.sendMessage("§aTeleport ke Spawn!");
                    player.closeInventory();
                }
                case 11 -> {
                    int x = ThreadLocalRandom.current().nextInt(-1000, 1000);
                    int z = ThreadLocalRandom.current().nextInt(-1000, 1000);
                    int y = player.getWorld().getHighestBlockYAt(x, z) + 1;
                    player.teleport(new Location(player.getWorld(), x + 0.5, y, z + 0.5));
                    player.sendMessage("§bRTP ke X:" + x + " Y:" + y + " Z:" + z);
                    player.closeInventory();
                }
                case 12 -> MenuGUI.openTpaSelectMenu(player);
                case 13 -> {
                    if (event.getClick() == ClickType.RIGHT) {
                        plugin.getHomes().put(player.getUniqueId(), player.getLocation());
                        player.sendMessage("§eLokasi Home berhasil disimpan!");
                        player.closeInventory();
                    } else {
                        Location home = plugin.getHomes().get(player.getUniqueId());
                        if (home == null) {
                            player.sendMessage("§cKamu belum menyimpan Home! Klik kanan item Home untuk menyimpannya.");
                        } else {
                            player.teleport(home);
                            player.sendMessage("§eTeleport ke Home!");
                        }
                        player.closeInventory();
                    }
                }
                case 14 -> {
                    player.setHealth(20.0);
                    player.setFoodLevel(20);
                    player.sendMessage("§6Darah dan lapar dipulihkan!");
                    player.closeInventory();
                }
                case 15 -> player.openWorkbench(null, true);
                case 22 -> {
                    if (player.hasPermission("kiwmenu.admin")) {
                        MenuGUI.openAdminMenu(player);
                    } else {
                        player.sendMessage("§cKamu tidak punya izin untuk membuka Admin Menu!");
                        player.closeInventory();
                    }
                }
            }
            return;
        }

        if (title.equals(MenuGUI.TPA_TITLE)) {
            if (slot == 22) {
                MenuGUI.openMemberMenu(player);
                return;
            }
            Player target = extractTargetFromHead(clicked);
            if (target != null && target.isOnline()) {
                plugin.getTpaRequests().put(target.getUniqueId(), player.getUniqueId());
                player.sendMessage("§aPermintaan TPA dikirim ke §f" + target.getName() + "§a.");
                target.sendMessage("§e" + player.getName() + " ingin teleport ke lokasimu. Ketik §a/menu tpaccept §euntuk menerima.");
                player.closeInventory();
            }
            return;
        }

        if (title.equals(MenuGUI.ADMIN_TITLE)) {
            if (!player.hasPermission("kiwmenu.admin")) {
                player.closeInventory();
                player.sendMessage("§cAkses ditolak!");
                return;
            }
            switch (slot) {
                case 10 -> {
                    player.setGameMode(GameMode.CREATIVE);
                    player.sendMessage("§bGamemode diubah ke Creative.");
                    player.closeInventory();
                }
                case 11 -> {
                    player.setGameMode(GameMode.SURVIVAL);
                    player.sendMessage("§aGamemode diubah ke Survival.");
                    player.closeInventory();
                }
                case 12 -> MenuGUI.openAdminPlayerList(player);
                case 13 -> {
                    player.getWorld().setTime(1000L);
                    player.sendMessage("§6Waktu diatur ke siang hari.");
                    player.closeInventory();
                }
                case 14 -> {
                    player.getWorld().setStorm(false);
                    player.getWorld().setThundering(false);
                    player.sendMessage("§9Cuaca dicerahkan.");
                    player.closeInventory();
                }
                case 16 -> {
                    int count = 0;
                    for (Entity entity : player.getNearbyEntities(50, 50, 50)) {
                        if (entity instanceof Monster) {
                            entity.remove();
                            count++;
                        }
                    }
                    player.sendMessage("§cMenghapus " + count + " monster di sekitar.");
                    player.closeInventory();
                }
                case 22 -> MenuGUI.openMemberMenu(player);
            }
            return;
        }

        if (title.equals(MenuGUI.ADMIN_PLAYERS_TITLE)) {
            if (!player.hasPermission("kiwmenu.admin")) {
                player.closeInventory();
                return;
            }
            if (slot == 22) {
                MenuGUI.openAdminMenu(player);
                return;
            }
            Player target = extractTargetFromHead(clicked);
            if (target != null && target.isOnline()) {
                selectedAdminTarget.put(player.getUniqueId(), target.getUniqueId());
                MenuGUI.openAdminPlayerAction(player, target);
            }
            return;
        }

        if (title.equals(MenuGUI.ADMIN_ACTION_TITLE)) {
            if (!player.hasPermission("kiwmenu.admin")) {
                player.closeInventory();
                return;
            }
            if (slot == 22) {
                MenuGUI.openAdminPlayerList(player);
                return;
            }
            UUID targetUuid = selectedAdminTarget.get(player.getUniqueId());
            Player target = targetUuid != null ? Bukkit.getPlayer(targetUuid) : null;
            if (target == null || !target.isOnline()) {
                player.sendMessage("§cTarget sudah offline.");
                MenuGUI.openAdminPlayerList(player);
                return;
            }

            switch (slot) {
                case 11 -> {
                    target.setHealth(20.0);
                    target.setFoodLevel(20);
                    target.sendMessage("§aHP & lapar kamu dipulihkan oleh Admin.");
                    player.sendMessage("§aBerhasil heal §f" + target.getName());
                    player.closeInventory();
                }
                case 13 -> {
                    player.teleport(target.getLocation());
                    player.sendMessage("§bTeleport ke §f" + target.getName());
                    player.closeInventory();
                }
                case 15 -> {
                    String name = target.getName();
                    target.kick(Component.text("Dikeluarkan oleh Admin melalui KiwMenu.", net.kyori.adventure.text.format.NamedTextColor.RED));
                    player.sendMessage("§cBerhasil kick §f" + name);
                    MenuGUI.openAdminPlayerList(player);
                }
            }
        }
    }

    private Player extractTargetFromHead(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !(item.getItemMeta() instanceof SkullMeta meta)) {
            return null;
        }
        if (meta.getOwningPlayer() != null && meta.getOwningPlayer().getUniqueId() != null) {
            return Bukkit.getPlayer(meta.getOwningPlayer().getUniqueId());
        }
        if (meta.displayName() != null) {
            String plain = PlainTextComponentSerializer.plainText().serialize(meta.displayName()).trim();
            return Bukkit.getPlayerExact(plain);
        }
        return null;
    }
            }
                                       
