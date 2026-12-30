package telemetryAnalyzer;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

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
        
        this.setVisible(true);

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

}
