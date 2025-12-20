package fr.westwood.commands;

import fr.westwood.mode.ModeManager;
import fr.westwood.mode.ModeService;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class CinematicCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        // toggle edit
        if (ModeManager.isEdit(player)) {
            ModeService.exitEdit(player);
            player.sendMessage("§cEdit mode OFF");
        } else {
            ModeService.enterEdit(player);
            player.sendMessage("§aEdit mode ON");
        }

        return true;
    }
}
