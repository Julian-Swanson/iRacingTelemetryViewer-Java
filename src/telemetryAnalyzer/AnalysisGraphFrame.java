package telemetryAnalyzer;

import java.awt.Color;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

import Main.MainSource;
import telemetryParser.IBTVariable;

public class AnalysisGraphFrame extends JFrame {

    AnalysisGraphPanel panel;
    private IBTVariable variable;

    public AnalysisGraphFrame(IBTVariable variable) {

        this.variable = variable;

        this.setTitle(variable.getName());
        this.setSize(500,500);

        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        typeGraphSelected();

        OverlayMode();

    }

    private void typeGraphSelected() {

        if (variable.getName().equals("LapCurrentLapTime")) {

            DeltaGraph deltaGraph = new DeltaGraph(variable);
            this.add(deltaGraph);

        } else if (variable.getName().equals("Lon") || variable.getName().equals("Lat")) {

            MapPanel mapPanel = new MapPanel();
            this.add(mapPanel);

        } else {
            LineGraph lineGraphPanel = new LineGraph(variable);
            this.add(lineGraphPanel);
        }

    }

    public void OverlayMode() {

        this.dispose();

        if (MainSource.guiContainer.getOverlayStatus()) {
            this.setUndecorated(true);
            this.setBackground(new Color(0, 0, 0, 128));  
            this.setAlwaysOnTop(true);
            this.setFocusableWindowState(false);
            this.setResizable(false);
        } else {
            this.setBackground(Color.WHITE);  
            this.setUndecorated(false);
            this.setAlwaysOnTop(false);
            this.setFocusableWindowState(true);
            this.setResizable(true);  
        }

        this.setVisible(true);

    }

}
