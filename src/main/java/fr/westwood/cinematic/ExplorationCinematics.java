package fr.westwood.cinematic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.westwood.CinematicPlugin;
import fr.westwood.mode.ModeManager;
import fr.westwood.mode.ModeService;
import fr.westwood.mode.PlayerState;
import fr.westwood.utils.CinematicsFile;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.UUID;

public final class ExplorationCinematics {

    private ExplorationCinematics() {}

    public static void tryPlayExplorationRegion(Player player, String regionId) {
        if (player == null || regionId == null || regionId.isBlank()) return;

        // Si déjà en edit ou playback, on ne lance pas
        if (ModeManager.isEdit(player) || ModeManager.isPlayback(player)) return;

        JsonObject root = CinematicsFile.loadRoot();
        if (!root.has("cinematics") || !root.get("cinematics").isJsonArray()) return;

        JsonArray arr = root.getAsJsonArray("cinematics");
        UUID uuid = player.getUniqueId();

        int pickIndex = -1;
        JsonObject pickEntry = null;

        for (int i = 0; i < arr.size(); i++) {
            JsonElement el = arr.get(i);
            if (!el.isJsonObject()) continue;

            JsonObject obj = el.getAsJsonObject();

            String category = CinematicsFile.getString(obj, "category");
            if (category == null || !category.equalsIgnoreCase("Exploration")) continue;

            String region = CinematicsFile.getString(obj, "region");
            if (region == null || !region.equalsIgnoreCase(regionId)) continue;

            if (CinematicsFile.isInPlayerList(obj, uuid)) continue;

            pickIndex = i;
            pickEntry = obj;
            break;
        }

        if (pickEntry == null) return;

        String path = CinematicsFile.getString(pickEntry, "path");
        if (path == null || path.isBlank()) return;

        File cineFile = new File(CinematicPlugin.instance.getDataFolder(), path);
        if (!cineFile.exists()) return;

        Cinematic cine = Cinematic.loadFromFile(cineFile);
        if (cine == null || !cine.isValid()) return;

        // ✅ Lecture naturelle => on track et on ajoute "vu" à la fin
        PlayerState st = ModeManager.state(player);
        int finalIndex = pickIndex;

        st.setOnPlaybackFinish(() ->
                CinematicsFile.addToPlayerListByIndex(finalIndex, player.getUniqueId())
        );

        ModeService.enterPlayback(player);

        boolean ok = cine.play(player);
        if (!ok) {
            st.setOnPlaybackFinish(null);
            ModeService.finishPlayback(player); // rollback
        }
    }
}
