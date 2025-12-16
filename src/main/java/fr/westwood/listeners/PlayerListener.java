package fr.westwood.listeners;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import fr.westwood.CinematicPlugin;
import fr.westwood.utils.PlayerSnapshot;

public class PlayerListener implements Listener {

    // ======== 1) Helpers ========
    private boolean isCinematic(Player p) {
        return CinematicPlugin.cinematicModePlayers.containsKey(p.getUniqueId());
    }

    private void clearCursor(Player p) {
        p.setItemOnCursor(new ItemStack(Material.AIR));
        p.updateInventory();
    }

    // ======== 2) Interactions monde + détection item ========
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!isCinematic(player))
            return;

        // On bloque TOUJOURS l'interaction vanilla en cinematic
        event.setCancelled(true);

        // Filtre main principale (évite double trigger)
        if (event.getHand() != EquipmentSlot.HAND)
            return;

        Action action = event.getAction();

        // Empêche aussi la casse (left click) et tout le reste
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        // Récupère l'item de la main (plus fiable que event.getItem())
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType() == Material.AIR)
            return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null)
            return;

        String tag = meta.getPersistentDataContainer().get(
                CinematicPlugin.CINEMATIC_ITEM_KEY,
                PersistentDataType.STRING);
        if (tag == null)
            return;

        int slot = player.getInventory().getHeldItemSlot(); // 0..8

        // layout attendu
        boolean ok = (slot == 0 && tag.equals("camera")) ||
                (slot == 2 && tag.equals("settings")) ||
                (slot == 4 && tag.equals("list")) ||
                (slot == 6 && tag.equals("play")) ||
                (slot == 8 && tag.equals("exit"));

        if (!ok)
            return;

        switch (tag) {
            case "camera" -> ItemsInteract.CameraAction(player);
            case "settings" -> ItemsInteract.SettingsAction(player);
            case "list" -> ItemsInteract.ListAction(player);
            case "play" -> ItemsInteract.playAction(player);
            case "exit" -> ItemsInteract.exitAction(player);
        }
    }

    

    // ======== 3) Quit = restore ========
    @EventHandler
    public void onPlayerDisconnect(PlayerQuitEvent event) {
        PlayerSnapshot snap = CinematicPlugin.cinematicModePlayers.remove(event.getPlayer().getUniqueId());
        if (snap != null)
            snap.restore(event.getPlayer());
        CinematicPlugin.selectedCinematic.remove(event.getPlayer().getUniqueId());
    }

    // ======== 4) Lock inventaire ========
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player p))
            return;
        if (!isCinematic(p)) return;

        if(event.getView().getTitle().equals("§6Liste des Cinématiques")) {
            ItemsInteract.SelectCinematicAction(event);
        }

        event.setCancelled(true);
        clearCursor(p);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player p))
            return;
        if (!isCinematic(p))
            return;

        event.setCancelled(true);
        clearCursor(p);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player p))
            return;
        if (!isCinematic(p))
            return;
        clearCursor(p);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player p))
            return;
        if (!isCinematic(p))
            return;
        clearCursor(p);
    }

    // ======== 5) Lock autres actions ========
    @EventHandler(ignoreCancelled = true)
    public void onSwapHandItems(PlayerSwapHandItemsEvent event) {
        if (!isCinematic(event.getPlayer()))
            return;
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player p))
            return;
        if (!isCinematic(p))
            return;
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (!isCinematic(event.getPlayer()))
            return;
        event.setCancelled(true);
    }
}
