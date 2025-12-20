package fr.westwood.commands;

import fr.westwood.cinematic.Cinematic;
import fr.westwood.cinematic.CinematicRegistry;
import fr.westwood.mode.ModeManager;
import fr.westwood.mode.ModeService;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.Optional;

public class CinematicCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        // /cinematic
        if (args.length == 0) {
            toggleEdit(player);
            return true;
        }

        String sub = args[0].toLowerCase();

        // /cinematic edit
        if (sub.equals("edit")) {
            toggleEdit(player);
            return true;
        }

        // /cinematic play <name...>
        if (sub.equals("play")) {
            if (args.length < 2) {
                player.sendMessage("§cUsage: /cinematic play <nom>");
                return true;
            }

            String name = joinArgs(args, 1).trim();

            Optional<Cinematic> opt = CinematicRegistry.loadByName(name);
            if (opt.isEmpty()) {
                player.sendMessage("§cCinématique introuvable ou invalide: §f" + name);
                return true;
            }

            ModeService.enterPlayback(player);

            boolean ok = opt.get().play(player);
            if (!ok) {
                player.sendMessage("§cImpossible de lancer la cinématique.");
                ModeService.finishPlayback(player); // rollback sécurité
                return true;
            }

            player.sendMessage("§aLecture: §f" + name);
            player.playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.MASTER, 0.6f, 1.2f);
            return true;
        }

        player.sendMessage("§cCommandes: /cinematic, /cinematic edit, /cinematic play <nom>");
        return true;
    }

    private void toggleEdit(Player player) {
        if (ModeManager.isEdit(player)) {
            ModeService.exitEdit(player);
            player.sendMessage("§cEdit mode OFF");
        } else {
            ModeService.enterEdit(player);
            player.sendMessage("§aEdit mode ON");
        }
    }

    private static String joinArgs(String[] args, int start) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < args.length; i++) {
            if (i > start) sb.append(' ');
            sb.append(args[i]);
        }
        return sb.toString();
    }
}
