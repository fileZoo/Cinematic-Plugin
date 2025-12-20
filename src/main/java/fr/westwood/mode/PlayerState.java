package fr.westwood.mode;

import fr.westwood.utils.PlayerSnapshot;

public class PlayerState {

    private PlayerMode mode = PlayerMode.NORMAL;

    // Sauvegarde si on est entré en EDIT depuis NORMAL
    private PlayerSnapshot snapshot;

    // Sélection cinématique (index dans cinematics.json)
    private Integer selectedCinematicIndex;

    // Pour savoir où revenir après PLAYBACK
    private PlayerMode returnModeAfterPlayback = PlayerMode.NORMAL;

    public PlayerMode getMode() {
        return mode;
    }

    public void setMode(PlayerMode mode) {
        this.mode = mode;
    }

    public PlayerSnapshot getSnapshot() {
        return snapshot;
    }

    public void setSnapshot(PlayerSnapshot snapshot) {
        this.snapshot = snapshot;
    }

    public Integer getSelectedCinematicIndex() {
        return selectedCinematicIndex;
    }

    public void setSelectedCinematicIndex(Integer selectedCinematicIndex) {
        this.selectedCinematicIndex = selectedCinematicIndex;
    }

    public PlayerMode getReturnModeAfterPlayback() {
        return returnModeAfterPlayback;
    }

    public void setReturnModeAfterPlayback(PlayerMode returnModeAfterPlayback) {
        this.returnModeAfterPlayback = returnModeAfterPlayback;
    }
}
