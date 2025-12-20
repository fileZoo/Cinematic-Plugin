package fr.westwood.ui;

import com.google.gson.JsonArray;
import fr.westwood.cinematic.Cinematic;
import fr.westwood.cinematic.CinematicRegistry;
import fr.westwood.mode.ModeManager;
import fr.westwood.mode.ModeService;
import fr.westwood.mode.PlayerState;
import fr.westwood.utils.JsonUtils;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Optional;

public class ItemsInteract {

    public static void cameraAction(Player player) {
        player.sendMessage("§a[CAMERA] détecté");
    }

    public static void settingsAction(Player player) {
        player.sendMessage("§b[SETTINGS] détecté");
    }

    public static void listAction(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, "§6Liste des Cinématiques");

        JsonArray arr = JsonUtils.readJson("cinematics.json", "cinematics").getAsJsonArray();
        int count = arr.size();

        for (int i = 0; i <= count; i++) {
            if (i == count) {
                ItemStack newCinematicItem = new ItemStack(Material.OAK_SIGN, 1);
                ItemMeta meta = newCinematicItem.getItemMeta();
                meta.setDisplayName("§r§aCréer une nouvelle cinématique");
                newCinematicItem.setItemMeta(meta);
                inv.setItem(i, newCinematicItem);
            } else {
                ItemStack cinematicItem = new ItemStack(Material.PAPER, 1);
                ItemMeta meta = cinematicItem.getItemMeta();

                PlayerState st = ModeManager.state(player);
                Integer selected = st.getSelectedCinematicIndex();
                boolean isSelected = (selected != null && selected == i);

                String name = JsonUtils.readJson("cinematics.json", "cinematics[" + i + "].name").getAsString();
                String desc = JsonUtils.readJson("cinematics.json", "cinematics[" + i + "].description").getAsString();

                meta.setDisplayName(isSelected ? "§r§2§l" + name : "§r" + name);
                meta.setLore(java.util.Arrays.asList(desc));

                if (isSelected) {
                    meta.addEnchant(Enchantment.DURABILITY, 1, false);
                    meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS);
                }

                cinematicItem.setItemMeta(meta);
                inv.setItem(i, cinematicItem);
            }
        }

        player.playSound(player, Sound.BLOCK_BAMBOO_HIT, SoundCategory.MASTER, 0.5f, 1.0f);
        player.openInventory(inv);
    }

    public static void playAction(Player player) {
        PlayerState st = ModeManager.state(player);
        Integer idx = st.getSelectedCinematicIndex();

        if (idx == null) {
            player.sendMessage("§cAucune cinématique sélectionnée.");
            return;
        }

        Optional<Cinematic> opt = CinematicRegistry.loadByIndex(idx);
        if (opt.isEmpty()) {
            player.sendMessage("§cCinématique introuvable ou invalide (index: " + idx + ").");
            return;
        }

        ModeService.enterPlayback(player);

        boolean ok = opt.get().play(player);
        if (!ok) {
            player.sendMessage("§cImpossible de lancer la cinématique.");
            ModeService.finishPlayback(player); // rollback sécurité
            return;
        }

        String name = CinematicRegistry.nameByIndex(idx).orElse("cinematic #" + idx);
        player.sendMessage("§aLecture: §f" + name);
    }

    public static void exitEditAction(Player player) {
        // Exit = quitter EDIT (pas playback)
        ModeService.exitEdit(player);
        player.playSound(player, Sound.ENTITY_ARROW_HIT_PLAYER, SoundCategory.MASTER, 0.3f, 1.0f);
        player.sendMessage("§cEdit mode OFF");
    }

    public static void selectCinematicAction(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inv = event.getInventory();
        int slot = event.getSlot();

        JsonArray arr = JsonUtils.readJson("cinematics.json", "cinematics").getAsJsonArray();
        int count = arr.size();

        if (slot > count)
            return;

        if (slot == count) {
            player.sendMessage("§aCréation d'une nouvelle cinématique...");
            player.closeInventory();
            player.playSound(player, Sound.AMBIENT_NETHER_WASTES_MOOD, SoundCategory.MASTER, 0.5f, 1.0f);
            return;
        }

        // sélection
        PlayerState st = ModeManager.state(player);
        Integer prev = st.getSelectedCinematicIndex();
        st.setSelectedCinematicIndex(slot);

        // refresh visuel: on rerouvre juste la liste (simple et clean)
        player.closeInventory();
        listAction(player);
        player.playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.MASTER, 0.5f, 1.0f);
    }
}
