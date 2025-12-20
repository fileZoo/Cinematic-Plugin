package fr.westwood.listeners;

import fr.westwood.CinematicPlugin;
import fr.westwood.cinematic.IntroductionCinematics;
import fr.westwood.mode.ModeManager;
import fr.westwood.mode.ModeService;
import fr.westwood.ui.ItemsInteract;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

public class PlayerListener implements Listener {

    private void clearCursor(Player p) {
        p.setItemOnCursor(new ItemStack(Material.AIR));
        p.updateInventory();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        // PLAYBACK: on bloque tout
        if (ModeManager.isPlayback(player)) {
            event.setCancelled(true);
            return;
        }

        // EDIT only
        if (!ModeManager.isEdit(player))
            return;

        event.setCancelled(true);

        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();
        if (item == null || item.getType() == Material.AIR || meta == null)
            return;

        String tag = meta.getPersistentDataContainer().get(
                CinematicPlugin.CINEMATIC_ITEM_KEY,
                PersistentDataType.STRING);
        if (tag == null)
            return;

        int slot = player.getInventory().getHeldItemSlot();
        boolean ok = (slot == 0 && tag.equals("camera")) ||
                (slot == 2 && tag.equals("settings")) ||
                (slot == 4 && tag.equals("list")) ||
                (slot == 6 && tag.equals("play")) ||
                (slot == 8 && tag.equals("exit"));

        if (!ok)
            return;

        switch (tag) {
            case "camera" -> ItemsInteract.cameraAction(player);
            case "settings" -> ItemsInteract.settingsAction(player);
            case "list" -> ItemsInteract.listAction(player);
            case "play" -> ItemsInteract.playAction(player);
            case "exit" -> ItemsInteract.exitEditAction(player);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var p = event.getPlayer();

        new BukkitRunnable() {
            @Override
            public void run() {
                IntroductionCinematics.tryPlayIntroOnJoin(p);
            }
        }.runTaskLater(CinematicPlugin.instance, 1L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        ModeService.forceRestoreOnQuit(event.getPlayer());
        ModeManager.clear(event.getPlayer());
    }

    // EDIT: lock inventaire
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player p))
            return;

        if (ModeManager.isPlayback(p)) {
            event.setCancelled(true);
            clearCursor(p);
            return;
        }

        if (!ModeManager.isEdit(p))
            return;

        if (event.getView().getTitle().equals("§6Liste des Cinématiques")) {
            event.setCancelled(true);
            ItemsInteract.selectCinematicAction(event);
            clearCursor(p);
            return;
        }

        event.setCancelled(true);
        clearCursor(p);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player p))
            return;
        if (!ModeManager.isEdit(p) && !ModeManager.isPlayback(p))
            return;

        event.setCancelled(true);
        clearCursor(p);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        Player p = event.getPlayer();
        if (!ModeManager.isEdit(p) && !ModeManager.isPlayback(p))
            return;
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player p))
            return;
        if (!ModeManager.isEdit(p) && !ModeManager.isPlayback(p))
            return;
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Player p = event.getPlayer();
        if (!ModeManager.isEdit(p) && !ModeManager.isPlayback(p))
            return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player p = event.getPlayer();
        if (!ModeManager.isPlayback(p))
            return;
        event.setCancelled(true);
    }
}
