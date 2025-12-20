package fr.westwood.listeners;

import fr.westwood.cinematic.ExplorationCinematics;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.raidstone.wgevents.events.RegionEnteredEvent;

public class WorldGuardListener implements Listener {

    @EventHandler
    public void onRegionEnter(RegionEnteredEvent e) {
        Player player = e.getPlayer();
        ProtectedRegion region = e.getRegion();

        String regionId = region.getId();

        // Lance la cinematic exploration liée à cette région si pas vue
        ExplorationCinematics.tryPlayExplorationRegion(player, regionId);
    }
}
