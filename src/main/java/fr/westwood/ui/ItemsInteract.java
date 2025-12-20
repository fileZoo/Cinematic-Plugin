package fr.westwood.ui;

import com.google.gson.JsonArray;
import fr.westwood.CinematicPlugin;
import fr.westwood.cinematic.Cinematic;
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

import java.io.File;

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
            player.playSound(player, Sound.ENTITY_VILLAGER_NO, SoundCategory.MASTER, 0.6f, 1.0f);
            return;
        }

        String path = JsonUtils.readJson("cinematics.json", "cinematics[" + idx + "].path").getAsString();
        File file = new File(CinematicPlugin.instance.getDataFolder(), path);

        if (!file.exists()) {
            player.sendMessage("§cFichier introuvable: §f" + path);
            return;
        }

        Cinematic cine = Cinematic.loadFromFile(file);
        if (cine == null || !cine.isValid()) {
            player.sendMessage("§cCinematic invalide: §f" + path);
            return;
        }

        // passage en PLAYBACK
        ModeService.enterPlayback(player);
        cine.play(player);

        player.playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.MASTER, 0.5f, 1.2f);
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

        if (slot > count) return;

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
