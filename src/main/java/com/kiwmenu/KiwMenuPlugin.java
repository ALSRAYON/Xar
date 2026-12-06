package com.kiwmenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class KiwMenuPlugin extends JavaPlugin {

    private static KiwMenuPlugin instance;
    private NamespacedKey menuCompassKey;
    private final Map<UUID, Location> homes = new HashMap<>();
    private final Map<UUID, UUID> tpaRequests = new HashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        this.menuCompassKey = new NamespacedKey(this, "menu_compass");

        getCommand("menu").setExecutor(new MenuCommand());
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);

        for (Player online : Bukkit.getOnlinePlayers()) {
            giveMenuCompass(online);
        }

        getLogger().info("KiwMenuPaper All-in-One aktif!");
    }

    public static KiwMenuPlugin getInstance() {
        return instance;
    }

    public NamespacedKey getMenuCompassKey() {
        return menuCompassKey;
    }

    public Map<UUID, Location> getHomes() {
        return homes;
    }

    public Map<UUID, UUID> getTpaRequests() {
        return tpaRequests;
    }

    public void giveMenuCompass(Player player) {
        ItemStack compass = new ItemStack(Material.COMPASS);
        ItemMeta meta = compass.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Kiw Menu", NamedTextColor.AQUA, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(
                    Component.text("Klik kanan untuk membuka menu.", NamedTextColor.GRAY)
                            .decoration(TextDecoration.ITALIC, false)
            ));
            meta.getPersistentDataContainer().set(menuCompassKey, PersistentDataType.BYTE, (byte) 1);
            compass.setItemMeta(meta);
        }
        player.getInventory().setItem(8, compass);
    }

    public boolean isMenuCompass(ItemStack item) {
        if (item == null || item.getType() != Material.COMPASS || !item.hasItemMeta()) return false;
        Byte val = item.getItemMeta().getPersistentDataContainer().get(menuCompassKey, PersistentDataType.BYTE);
        return val != null && val == (byte) 1;
    }
          }
            
