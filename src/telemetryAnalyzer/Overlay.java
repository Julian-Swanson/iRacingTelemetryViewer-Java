package telemetryAnalyzer;

import java.awt.GridLayout;

import javax.swing.JWindow;

public class Overlay extends JWindow {

    public Overlay() {

        this.setSize(500, 500);
        this.setLocation(100,100);

        this.setAlwaysOnTop(true);
        this.setFocusableWindowState(false);

        this.setLayout(new GridLayout(0, 1));

        this.setVisible(true);

    }


}
