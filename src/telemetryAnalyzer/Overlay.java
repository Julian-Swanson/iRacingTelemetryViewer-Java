package telemetryAnalyzer;

import javax.swing.JWindow;

public class Overlay extends JWindow {

    public Overlay() {

        this.setSize(500, 500);
        this.setLocation(100,100);

        this.setAlwaysOnTop(true);
        this.setFocusableWindowState(false);



    }


}
