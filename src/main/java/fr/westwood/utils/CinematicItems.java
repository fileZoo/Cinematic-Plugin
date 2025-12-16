package fr.westwood.utils;

import java.util.Arrays;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import fr.westwood.CinematicPlugin;

public class CinematicItems {

    // ===================== CAMERA =====================
    private static String CAMERA_TEXTURE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNmNiNjExOGIxMWUwNTY0NjZhNWM2YzVkYzVlYjkyNmY3NGE1MGQ1Njk0OWIxYzIzNGFhZWMzOTlkMWE0OGRiMyJ9fX0=";

    private static void tag(ItemMeta meta, String id) {
        meta.getPersistentDataContainer().set(
                CinematicPlugin.CINEMATIC_ITEM_KEY,
                PersistentDataType.STRING,
                id);
    }

    public static ItemStack buildCameraItem() {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD, 1);
        SkullMeta meta = (SkullMeta) item.getItemMeta();

        Utils.applyBase64Texture(meta, CAMERA_TEXTURE);

        meta.setDisplayName("§aCinematic Camera");
        meta.setLore(Arrays.asList("§7Use it to add cinematic keyframes"));

        tag(meta, "camera");

        item.setItemMeta(meta);
        return item;
    }

    // ===================== SETTINGS =====================
    public static ItemStack buildSettingsItem() {
        ItemStack item = new ItemStack(Material.COMPARATOR, 1);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§aCinematic Settings");
        meta.setLore(Arrays.asList("§7Adjust cinematic parameters"));

        tag(meta, "settings");

        item.setItemMeta(meta);
        return item;
    }

    // ===================== LIST =====================
    public static ItemStack buildListItem() {
        ItemStack item = new ItemStack(Material.PAPER, 1);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§aCinematic List");
        meta.setLore(Arrays.asList("§7Select and manage your cinematics"));

        tag(meta, "list");

        item.setItemMeta(meta);
        return item;
    }

    // ===================== PLAY =====================
    public static ItemStack buildPlayItem() {
        ItemStack item = new ItemStack(Material.REDSTONE, 1);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§aPlay Cinematic");
        meta.setLore(Arrays.asList("§7Play the current cinematic"));

        tag(meta, "play");

        item.setItemMeta(meta);
        return item;
    }

    // ===================== EXIT =====================
    public static ItemStack buildExitItem() {
        ItemStack item = new ItemStack(Material.BARRIER, 1);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("§cExit Cinematic Mode");
        meta.setLore(Arrays.asList("§7Exit cinematic mode and restore your state"));

        tag(meta, "exit");

        item.setItemMeta(meta);
        return item;
    }

}
