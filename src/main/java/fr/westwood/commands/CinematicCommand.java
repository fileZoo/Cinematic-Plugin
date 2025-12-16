package fr.westwood.commands;

import java.util.UUID;

import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import fr.westwood.CinematicPlugin;
import fr.westwood.utils.CinematicItems;
import fr.westwood.utils.PlayerSnapshot;

public class CinematicCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            UUID id = player.getUniqueId();

            if (CinematicPlugin.cinematicModePlayers.containsKey(id)) {
                PlayerSnapshot snap = CinematicPlugin.cinematicModePlayers.remove(id);
                if (snap != null)
                    snap.restore(player);
                CinematicPlugin.selectedCinematic.put(player.getUniqueId(), null);
                player.playSound((Entity) player, Sound.ENTITY_ARROW_HIT_PLAYER, SoundCategory.MASTER, 0.3f, 1.0f);
                player.sendMessage("You have exited cinematic mode.");
            } else {
                CinematicPlugin.cinematicModePlayers.put(id, new PlayerSnapshot(player));
                CinematicPlugin.selectedCinematic.remove(player.getUniqueId());

                player.setGameMode(GameMode.CREATIVE);
                player.playSound((Entity) player, Sound.ENTITY_ARROW_HIT_PLAYER, SoundCategory.MASTER, 0.3f, 1.0f);
                player.sendMessage("You have entered cinematic mode.");
                addInventoryItems(player);
            }
            return true;
        }

        String subcommand = args[0].toLowerCase();

        switch (subcommand) {
            case "help":
                player.sendMessage("Available commands: help");
                return true;
            case "selected":
                player.sendMessage("Selected cinematic: " + CinematicPlugin.selectedCinematic.get(player.getUniqueId()));
                return true;
            default:
                player.sendMessage("Unknown subcommand. Use /cinematic help");
                return true;
        }
    }

    private void addInventoryItems(Player player) {
        player.getInventory().clear();
        
        player.getInventory().setItem(0, CinematicItems.buildCameraItem());
        player.getInventory().setItem(2, CinematicItems.buildSettingsItem());
        player.getInventory().setItem(4, CinematicItems.buildListItem());
        player.getInventory().setItem(6, CinematicItems.buildPlayItem());
        player.getInventory().setItem(8, CinematicItems.buildExitItem());
    }
}