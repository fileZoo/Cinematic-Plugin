package fr.westwood.mode;

import fr.westwood.utils.PlayerSnapshot;

public class PlayerState {

    private PlayerMode mode = PlayerMode.NORMAL;
    private PlayerSnapshot snapshot;
    private Integer selectedCinematicIndex;
    private PlayerMode returnModeAfterPlayback = PlayerMode.NORMAL;

    // ✅ utilisé uniquement quand on veut "track" une lecture naturelle
    private Runnable onPlaybackFinish;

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

    public Runnable getOnPlaybackFinish() {
        return onPlaybackFinish;
    }

    public void setOnPlaybackFinish(Runnable onPlaybackFinish) {
        this.onPlaybackFinish = onPlaybackFinish;
    }
}
