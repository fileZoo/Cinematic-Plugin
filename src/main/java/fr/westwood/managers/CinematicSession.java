package fr.westwood.managers;

public class CinematicSession {

    private Integer selectedCinematicIndex;
    public CinematicSession() {
        this.selectedCinematicIndex = null;
    }

    public Integer getSelectedCinematicIndex() {
        return selectedCinematicIndex;
    }

    public void setSelectedCinematicIndex(Integer index) {
        this.selectedCinematicIndex = index;
    }

    public boolean hasSelection() {
        return selectedCinematicIndex != null;
    }
}
