package Main;

public class GUIContainer {

    private int revisionCounter = 0;

    GUIContainer() {
    }

    public int getRevisionCounter() {
        return revisionCounter;
    }

    public void setRevisionCounter() {
        ++revisionCounter;
    }

}
