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
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.util.UUID;

public final class IntroductionCinematics {

    private static final int MAX_TRIES = 20;      // 20 essais
    private static final long TRY_EVERY_TICKS = 5; // toutes les 5 ticks

    private IntroductionCinematics() {}

    public static void tryPlayIntroOnJoin(Player player) {
        if (player == null) return;

        // On lance avec retry (beaucoup plus stable au join)
        new BukkitRunnable() {
            int tries = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }

                // Si déjà en playback, stop le retry
                if (ModeManager.isPlayback(player)) {
                    cancel();
                    return;
                }

                // Trop d'essais -> on abandonne
                if (tries++ >= MAX_TRIES) {
                    cancel();
                    return;
                }

                // Sécurité: parfois au join le joueur est dans un état instable (teleport interne).
                // On tente quand même, mais si le player n'a pas encore un world valide => wait.
                if (player.getWorld() == null) return;

                // Trouver l'intro non vue
                IntroPick pick = findIntroNotSeen(player);
                if (pick == null) {
                    cancel(); // rien à jouer
                    return;
                }

                // Charger le fichier cinematic
                File cineFile = new File(CinematicPlugin.instance.getDataFolder(), pick.path);
                if (!cineFile.exists()) return;

                Cinematic cine = Cinematic.loadFromFile(cineFile);
                if (cine == null || !cine.isValid()) return;

                // Poser callback "vu" UNIQUEMENT pour lecture naturelle (join)
                PlayerState st = ModeManager.state(player);
                st.setOnPlaybackFinish(() ->
                        CinematicsFile.addToPlayerListByIndex(pick.index, player.getUniqueId())
                );

                // Passer en playback et lancer
                ModeService.enterPlayback(player);

                boolean ok = cine.play(player);

                if (!ok) {
                    // Échec -> rollback + enlever callback, puis on réessaiera dans quelques ticks
                    st.setOnPlaybackFinish(null);
                    ModeService.finishPlayback(player);
                    return;
                }

                // ✅ Si play a réussi, on arrête le retry
                cancel();
            }
        }.runTaskTimer(CinematicPlugin.instance, 20L, TRY_EVERY_TICKS); // 20 ticks = 1 seconde après join
    }

    /** Petit conteneur interne pour éviter d'utiliser des classes externes */
    private static final class IntroPick {
        final int index;
        final String path;

        IntroPick(int index, String path) {
            this.index = index;
            this.path = path;
        }
    }

    private static IntroPick findIntroNotSeen(Player player) {
        JsonObject root = CinematicsFile.loadRoot();
        if (!root.has("cinematics") || !root.get("cinematics").isJsonArray()) return null;

        JsonArray arr = root.getAsJsonArray("cinematics");
        UUID uuid = player.getUniqueId();

        for (int i = 0; i < arr.size(); i++) {
            JsonElement el = arr.get(i);
            if (!el.isJsonObject()) continue;

            JsonObject obj = el.getAsJsonObject();
            if (!obj.has("category") || !obj.has("path")) continue;

            String cat = obj.get("category").getAsString();
            if (cat == null || !cat.equalsIgnoreCase("Introduction")) continue;

            // pas encore vu ?
            if (CinematicsFile.isInPlayerList(obj, uuid)) continue;

            String path = obj.get("path").getAsString();
            if (path == null || path.isBlank()) return null;

            return new IntroPick(i, path);
        }

        return null;
    }
}
