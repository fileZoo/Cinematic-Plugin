package fr.westwood.listeners;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.google.gson.JsonArray;

import fr.westwood.CinematicPlugin;
import fr.westwood.utils.JsonUtils;
import fr.westwood.utils.PlayerSnapshot;

public class ItemsInteract {

    public static void CameraAction(Player player) {
        player.sendMessage("§a[CAMERA] détecté");
    }

    public static void SettingsAction(Player player) {
        player.sendMessage("§b[SETTINGS] détecté");
    }

    public static void ListAction(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, "§6Liste des Cinématiques");

        JsonArray arr = JsonUtils.readJson("cinematics.json", "cinematics").getAsJsonArray();
        int count = arr.size();

        for (int i = 0; i <= count; i++) {
            if (i == count) {
                ItemStack newCinematicItem = new ItemStack(Material.OAK_SIGN, 1);
                ItemMeta newCinematicMeta = newCinematicItem.getItemMeta();
                newCinematicMeta.setDisplayName("§r§aCréer une nouvelle cinématique");
                newCinematicItem.setItemMeta(newCinematicMeta);
                inv.setItem(i, newCinematicItem);
            } else {
                ItemStack cinematicItem = new ItemStack(Material.PAPER, 1);
                ItemMeta cinematicMeta = cinematicItem.getItemMeta();

                Integer selected = CinematicPlugin.selectedCinematic.get(player.getUniqueId());

                boolean isSelected = (selected != null && selected == i);

                if (!isSelected) {
                    cinematicMeta.setDisplayName(
                            "§r" + JsonUtils.readJson("cinematics.json", "cinematics[" + i + "].name").getAsString());
                } else {
                    cinematicMeta.setDisplayName("§r§2§l"
                            + JsonUtils.readJson("cinematics.json", "cinematics[" + i + "].name").getAsString());
                    cinematicMeta.addEnchant(Enchantment.DURABILITY, 2, false);
                    cinematicMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                }

                cinematicMeta.setLore(java.util.Arrays.asList(
                        JsonUtils.readJson("cinematics.json", "cinematics[" + i + "].description").getAsString()));
                cinematicItem.setItemMeta(cinematicMeta);
                inv.setItem(i, cinematicItem);
            }
        }

        player.playSound((Entity) player, Sound.BLOCK_BAMBOO_HIT, SoundCategory.MASTER, 0.5f, 1.0f);
        player.openInventory(inv);
    }

    public static void playAction(Player player) {
        player.sendMessage("§d[PLAY] détecté");
    }

    public static void exitAction(Player player) {
        PlayerSnapshot snap = CinematicPlugin.cinematicModePlayers.remove(player.getUniqueId());
        CinematicPlugin.selectedCinematic.remove(player.getUniqueId());

        if (snap != null)
            snap.restore(player);
        player.playSound((Entity) player, Sound.ENTITY_ARROW_HIT_PLAYER, SoundCategory.MASTER, 0.3f, 1.0f);
        player.sendMessage("You have exited cinematic mode.");
    }

    public static void SelectCinematicAction(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inv = event.getInventory();
        ItemStack clickedItem = event.getCurrentItem();
        int slot = event.getSlot();

        JsonArray arr = JsonUtils.readJson("cinematics.json", "cinematics").getAsJsonArray();
        int count = arr.size();

        if (slot > count)
            return;

        if (slot == count) {
            player.sendMessage("§aCréation d'une nouvelle cinématique...");
            player.closeInventory();
            player.playSound(player, Sound.AMBIENT_NETHER_WASTES_MOOD, SoundCategory.MASTER, 0.5f, 1.0f);

        } else {
            if (event.getClick().isLeftClick()) {

                // sécurité
                if (clickedItem == null || clickedItem.getType() == Material.AIR)
                    return;

                UUID uuid = player.getUniqueId();

                // ancienne sélection (peut être null)
                Integer prev = CinematicPlugin.selectedCinematic.get(uuid);

                // 1) mettre à jour la map (nouvelle sélection)
                CinematicPlugin.selectedCinematic.put(uuid, slot);

                // 2) désélection visuelle de l’ancien slot
                if (prev != null && prev != slot && prev >= 0 && prev < count) {
                    ItemStack prevItem = inv.getItem(prev);
                    if (prevItem != null && prevItem.getType() != Material.AIR) {
                        ItemMeta prevMeta = prevItem.getItemMeta();
                        if (prevMeta != null) {
                            // enlever l’enchant visuel
                            prevMeta.removeEnchant(Enchantment.DURABILITY);
                            prevMeta.removeItemFlags(ItemFlag.HIDE_ENCHANTS);

                            // remettre le nom normal
                            String prevName = JsonUtils.readJson("cinematics.json", "cinematics[" + prev + "].name")
                                    .getAsString();
                            prevMeta.setDisplayName("§r" + prevName);

                            prevItem.setItemMeta(prevMeta);
                            inv.setItem(prev, prevItem);
                        }
                    }
                }

                // 3) sélection visuelle du nouveau slot
                ItemMeta clickedMeta = clickedItem.getItemMeta();
                if (clickedMeta != null) {
                    String cinematicName = JsonUtils.readJson("cinematics.json", "cinematics[" + slot + "].name")
                            .getAsString();

                    clickedMeta.setDisplayName("§r§2§l" + cinematicName);
                    clickedMeta.addEnchant(Enchantment.DURABILITY, 2, false);
                    clickedMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

                    clickedItem.setItemMeta(clickedMeta);
                    inv.setItem(slot, clickedItem);

                    player.sendMessage("§aVous avez sélectionné la cinématique: §r" + cinematicName);
                    player.playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.MASTER, 0.5f, 1.0f);
                }

                return;
            }

        }
    }

}
