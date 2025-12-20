package fr.westwood.mode;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;

public class ModeManager {
    private static final Map<UUID, PlayerState> STATES = new HashMap<>();

    public static PlayerState state(Player p) {
        return STATES.computeIfAbsent(p.getUniqueId(), k -> new PlayerState());
    }

    public static PlayerMode mode(Player p) {
        return state(p).getMode();
    }

    public static void clear(Player p) {
        if (p != null)
            STATES.remove(p.getUniqueId());
    }

    public static boolean isEdit(Player p) {
        return mode(p) == PlayerMode.EDIT;
    }

    public static boolean isPlayback(Player p) {
        return mode(p) == PlayerMode.PLAYBACK;
    }
}