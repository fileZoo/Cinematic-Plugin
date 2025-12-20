package fr.westwood.cinematic;

import org.bukkit.entity.Player;

import fr.westwood.utils.CinematicItems;

public class CinematicEditMode {
    public static void giveEditItems(Player player) {
        player.getInventory().clear();
        player.getInventory().setItem(0, CinematicItems.buildCameraItem());
        player.getInventory().setItem(2, CinematicItems.buildSettingsItem());
        player.getInventory().setItem(4, CinematicItems.buildListItem());
        player.getInventory().setItem(6, CinematicItems.buildPlayItem());
        player.getInventory().setItem(8, CinematicItems.buildExitItem());
    }
}