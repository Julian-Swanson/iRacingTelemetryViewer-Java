package telemetryAnalyzer;

import javax.swing.JFrame;

import telemetryParser.IBTVariable;

public class AnalysisGraphFrame extends JFrame {

    AnalysisGraphPanel panel;
    private IBTVariable variable;

    public AnalysisGraphFrame(IBTVariable variable) {

        this.variable = variable;

        this.setTitle(variable.getName());
        this.setSize(500,500);

        typeGraphSelected();
        
        this.setVisible(true);

    }

    private void typeGraphSelected() {

        System.out.println(variable.getName());

        if (variable.getName().equals("LapCurrentLapTime")) {

            System.out.println("got here");

            DeltaGraph deltaGraph = new DeltaGraph(variable);
            this.add(deltaGraph);

        } else {
            LineGraph lineGraphPanel = new LineGraph(variable);
            this.add(lineGraphPanel);
        }

    }

}
