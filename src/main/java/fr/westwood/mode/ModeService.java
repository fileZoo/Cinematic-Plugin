package fr.westwood.mode;

import fr.westwood.utils.CinematicEditMode;
import fr.westwood.utils.PlayerSnapshot;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

public class ModeService {

    public static void enterEdit(Player p) {
        PlayerState st = ModeManager.state(p);

        if (st.getMode() == PlayerMode.PLAYBACK)
            return;

        if (st.getMode() == PlayerMode.NORMAL) {
            st.setSnapshot(new PlayerSnapshot(p));
        }

        st.setMode(PlayerMode.EDIT);
        p.setGameMode(GameMode.CREATIVE);
        CinematicEditMode.giveEditItems(p);
    }

    public static void exitEdit(Player p) {
        PlayerState st = ModeManager.state(p);
        if (st.getMode() != PlayerMode.EDIT)
            return;

        st.setMode(PlayerMode.NORMAL);
        st.setSelectedCinematicIndex(null);

        PlayerSnapshot snap = st.getSnapshot();
        st.setSnapshot(null);

        if (snap != null)
            snap.restore(p);
    }

    // ✅ PLAYBACK : si on vient de NORMAL, on snapshot pour restore (tp etc.)
    public static void enterPlayback(Player p) {
        if (p == null)
            return;

        PlayerState st = ModeManager.state(p);

        if (st.getMode() == PlayerMode.NORMAL && st.getSnapshot() == null) {
            st.setSnapshot(new PlayerSnapshot(p));
        }

        st.setReturnModeAfterPlayback(st.getMode() == PlayerMode.EDIT ? PlayerMode.EDIT : PlayerMode.NORMAL);
        st.setMode(PlayerMode.PLAYBACK);
    }

    // ✅ FIN playback : restore snapshot si retour NORMAL, retour edit si besoin
    // ✅ exécute callback seulement s'il existe (donc uniquement lecture
    // "naturelle")
    public static void finishPlayback(Player p) {
        if (p == null)
            return;

        PlayerState st = ModeManager.state(p);
        PlayerMode back = st.getReturnModeAfterPlayback();

        st.setMode(back);

        if (back == PlayerMode.EDIT) {
            p.setGameMode(GameMode.CREATIVE);
            CinematicEditMode.giveEditItems(p);
            runFinishCallback(st);
            return;
        }

        PlayerSnapshot snap = st.getSnapshot();
        st.setSnapshot(null);
        st.setSelectedCinematicIndex(null);
        st.setReturnModeAfterPlayback(PlayerMode.NORMAL);

        if (snap != null)
            snap.restore(p);

        runFinishCallback(st);
    }

    private static void runFinishCallback(PlayerState st) {
        Runnable r = st.getOnPlaybackFinish();
        st.setOnPlaybackFinish(null);
        if (r != null) {
            try {
                r.run();
            } catch (Exception ignored) {
            }
        }
    }

    public static void forceRestoreOnQuit(Player p) {
        if (p == null)
            return;

        PlayerState st = ModeManager.state(p);

        // Si une cinématique tourne, stop d'abord (sécurité)
        // (si tu veux le faire proprement: Cinematic.stop(p); sinon tu peux ignorer)
        // fr.westwood.cinematic.Cinematic.stop(p);

        // Si on avait un snapshot, on restore quoi qu'il arrive
        PlayerSnapshot snap = st.getSnapshot();
        if (snap != null) {
            snap.restore(p);
            st.setSnapshot(null);
        }

        // Reset état
        st.setSelectedCinematicIndex(null);
        st.setReturnModeAfterPlayback(PlayerMode.NORMAL);
        st.setMode(PlayerMode.NORMAL);
    }
}
