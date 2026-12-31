package Main;

public class GUIContainer {

    private int revisionCounter = 0;
    private boolean overlayStatus;

    GUIContainer() {
    }

    public int getRevisionCounter() {
        return revisionCounter;
    }

    public void setRevisionCounter() {
        ++revisionCounter;
    }

    public boolean getOverlayStatus() {
        return overlayStatus;
    }

    public void setOverlayStatus() {
        overlayStatus = !overlayStatus;
    }

}
