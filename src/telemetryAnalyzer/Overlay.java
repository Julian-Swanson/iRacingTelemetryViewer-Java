package telemetryAnalyzer;

import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.JWindow;

import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import telemetryParser.IBTVariable;

public class Overlay extends JWindow {

    AnalysisGraphPanel panel;
    private IBTVariable variable;

    public Overlay(IBTVariable variable) {

        this.variable = variable;

        this.setSize(500, 500);
        this.setLocation(100, 100);

        this.setAlwaysOnTop(true);
        this.setFocusableWindowState(false);

        this.setLayout(new GridLayout(0, 1));

        this.setBackground(new Color(0, 0, 0, 128));

        typeGraphSelected();

        this.addMouseListener(dragListener);
        this.addMouseMotionListener(dragListener);

        this.setVisible(true);

    }

    MouseAdapter dragListener = new MouseAdapter() {

        private Point clickPoint;

        @Override
        public void mousePressed(MouseEvent e) {
            clickPoint = e.getPoint();
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            setLocation(
                    e.getXOnScreen() - clickPoint.x,
                    e.getYOnScreen() - clickPoint.y);
        }
    };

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
