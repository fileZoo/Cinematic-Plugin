package fr.westwood.mode;

import fr.westwood.utils.CinematicEditMode;
import fr.westwood.utils.PlayerSnapshot;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

public class ModeService {

    // EDIT MODE
    public static void enterEdit(Player p) {
        PlayerState st = ModeManager.state(p);

        if (st.getMode() == PlayerMode.PLAYBACK) return;

        if (st.getMode() == PlayerMode.NORMAL) {
            st.setSnapshot(new PlayerSnapshot(p));
        }

        st.setMode(PlayerMode.EDIT);
        p.setGameMode(GameMode.CREATIVE); // EDIT = créatif (recommandé)
        CinematicEditMode.giveEditItems(p);
    }

    public static void exitEdit(Player p) {
        PlayerState st = ModeManager.state(p);
        if (st.getMode() != PlayerMode.EDIT) return;

        st.setMode(PlayerMode.NORMAL);
        st.setSelectedCinematicIndex(null);

        PlayerSnapshot snap = st.getSnapshot();
        st.setSnapshot(null);

        if (snap != null) snap.restore(p);
    }

    // PLAYBACK MODE
    public static void enterPlayback(Player p) {
        PlayerState st = ModeManager.state(p);

        st.setReturnModeAfterPlayback(st.getMode() == PlayerMode.EDIT ? PlayerMode.EDIT : PlayerMode.NORMAL);
        st.setMode(PlayerMode.PLAYBACK);
    }

    public static void finishPlayback(Player p) {
        PlayerState st = ModeManager.state(p);
        PlayerMode back = st.getReturnModeAfterPlayback();

        st.setMode(back);

        if (back == PlayerMode.EDIT) {
            p.setGameMode(GameMode.CREATIVE);
            CinematicEditMode.giveEditItems(p);
            return;
        }

        // retour NORMAL
        st.setSelectedCinematicIndex(null);
        PlayerSnapshot snap = st.getSnapshot();
        st.setSnapshot(null);

        if (snap != null) snap.restore(p);
    }
}
