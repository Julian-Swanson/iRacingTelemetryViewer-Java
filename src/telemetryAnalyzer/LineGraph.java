package telemetryAnalyzer;

import java.util.ArrayList;

import Main.MainSource;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseWheelEvent;

import telemetryParser.IBTInterface;
import telemetryParser.IBTVariable;
import telemetryParser.Lap;

public class LineGraph extends AnalysisGraphPanel {

    private IBTVariable variable;
    private double sizeYcoord;
    private double sizeXcoord;
    private double maxYcoord;
    private double minYcoord;
    private double maxXcoord;
    private double minXcoord;
    private int pointerFrame;

    private Point p;// = MouseInfo.getPointerInfo().getLocation();
    private Point screenLocation;// = mainPanel.getLocationOnScreen();

    private double scrX;// = screenLocation.getX();
    private double scrY;// = screenLocation.getY();

    private double cx;// = p.x - scrX;
    private double cy;// = p.y - scrY;

    private boolean controlPressed = false;
    private boolean shiftPressed = false;

    LineGraph(IBTVariable variable) {

        this.variable = variable;
        xPadding = 20;
        yPadding = 20;

        mainPanel.addMouseWheelListener(e -> {
            zoomFunction(e);
        });

        new Timer(10, this).start();

    }

    @Override
    public void paint(Graphics g) {

        super.paint(g);

        g2D = (Graphics2D) g;

        xAxisPanel.setBounds(xPadding, this.getHeight() - yPadding, this.getWidth() - xPadding, yPadding);
        mainPanel.setBounds(xPadding, 0, this.getWidth() - xPadding, this.getHeight() - yPadding);
        yAxisPanel.setBounds(0, 0, xPadding, this.getHeight());

        configureXAxisPanel();
        configureYAxisPanel();
        configureMainPanel();

        p = MouseInfo.getPointerInfo().getLocation();
        screenLocation = mainPanel.getLocationOnScreen();

        scrX = screenLocation.getX();
        scrY = screenLocation.getY();

        cx = p.x - scrX;
        cy = p.y - scrY;

        pointer();

        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(new KeyEventDispatcher() {
            @Override
            public boolean dispatchKeyEvent(KeyEvent e) {
                controlPressed = e.isControlDown();
                shiftPressed = e.isShiftDown();
                return false;
            }
        });

    }

    private void configureMainPanel() {

        g2D.setColor(Color.BLACK);

        ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();
        IBTVariable lapDistVar = laps.get(0).getIbtInterface().getIBTVariablesHashMap().get("LapDist");

        double rawYCoordOne;
        double rawYCoordTwo;
        double rawXCoordOne;
        double rawXCoordTwo;

        int mainWidth = mainPanel.getWidth();
        int mainHeight = mainPanel.getHeight();

        minXcoord = Double.POSITIVE_INFINITY;
        maxXcoord = Double.NEGATIVE_INFINITY;

        for (Lap lap : laps) {
            for (int i = lap.getLapZoomedStartFrame(); i < lap.getLapZoomedEndFrame(); i++) {

                rawXCoordOne = ((Float) lap.getIbtInterface().getVariableValueAtFrame(i, lapDistVar));

                if (rawXCoordOne > maxXcoord) {
                    maxXcoord = rawXCoordOne;
                }

                if (rawXCoordOne < minXcoord) {
                    minXcoord = rawXCoordOne;
                }

                sizeYcoord = maxYcoord - minYcoord;
                sizeXcoord = maxXcoord - minXcoord;

            }
        }

        addLabelsXAxis();
        addLabelsYAxis();

        g2D.translate(mainPanel.getX(), mainPanel.getY());

        for (Lap lap : laps) {

            for (int i = lap.getLapZoomedStartFrame(); i < lap.getLapZoomedEndFrame(); i++) {

                rawYCoordOne = ((Float) lap.getIbtInterface().getVariableValueAtFrame(i, variable));
                rawXCoordOne = ((Float) lap.getIbtInterface().getVariableValueAtFrame(i, lapDistVar));
                rawYCoordTwo = ((Float) lap.getIbtInterface().getVariableValueAtFrame(i + 1, variable));
                rawXCoordTwo = ((Float) lap.getIbtInterface().getVariableValueAtFrame(i + 1, lapDistVar));

                if (rawYCoordTwo > maxYcoord) {
                    maxYcoord = rawYCoordTwo;
                }

                if (minYcoord > rawYCoordTwo) {
                    minYcoord = rawYCoordTwo;
                }

                if (rawXCoordTwo > maxXcoord) {
                    maxXcoord = rawXCoordTwo;
                }

                if (rawXCoordTwo < minXcoord) {
                    minXcoord = rawXCoordTwo;
                }

                sizeYcoord = maxYcoord - minYcoord;
                sizeXcoord = maxXcoord - minXcoord;

                double framePointOne = (rawXCoordOne - minXcoord) / sizeXcoord * mainWidth;
                double framePointTwo = (rawXCoordTwo - minXcoord) / sizeXcoord * mainWidth;

                double valuePointOne = mainHeight
                        - ((double) (rawYCoordOne - minYcoord) / (double) sizeYcoord) * mainHeight;
                double valuePointTwo = mainHeight
                        - ((double) (rawYCoordTwo - minYcoord) / (double) sizeYcoord) * mainHeight;

                g2D.setColor(lap.getColor());

                g2D.drawLine((int) framePointOne, (int) valuePointOne, (int) framePointTwo, (int) valuePointTwo);

            }

        }
    }

    private void addLabelsXAxis() {

        double splitLabelsNum = ((minXcoord + sizeXcoord) / splitsAmountX);

        g2D.drawString(String.format("%.2f %s", minXcoord , "m"),
                    (int) Math.round(xPadding), mainPanelHeight + yPadding / 2);

        for (int i = 1; i < splitsAmountX; i++) {
            g2D.drawString(String.format("%.2f %s", splitLabelsNum * i, "m"),
                    (int) Math.round(xPadding + splitOffsetX * (i)), mainPanelHeight + yPadding / 2);
        }

    }

    private void addLabelsYAxis() {

        xPadding = 70;

        double splitsLabelsNum = ((minYcoord + sizeYcoord) / splitsAmountY);

        double multiplier = 1;

        String variableUnit = variable.getUnit();

        if (variable.getName().equals("Speed")) {
            multiplier = 3.6;
            variableUnit = "km/h";
        }

        g2D.drawString(String.format("%.2f %s", multiplier * maxYcoord - multiplier * splitsLabelsNum * 0, variableUnit),
                    0, 10);

        for (int i = 1; i <= splitsAmountY; i++) {
            g2D.drawString(String.format("%.2f %s", multiplier * maxYcoord - multiplier * splitsLabelsNum * i, variableUnit),
                    0, (int) Math.round(splitOffsetY * i));
        }

    }

    private void pointer() {

        ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();

        if ((cx > 0 && cx < mainPanel.getWidth())
                && (cy > mainPanel.getY() && cy < mainPanel.getHeight())) {

            double distance = minXcoord + (sizeXcoord * (cx / mainPanelWidth));

            g2D.setColor(Color.BLACK);
            g2D.drawLine((int) cx, mainPanel.getY(), (int) cx, mainPanel.getHeight());
            int i = 0;
            g2D.drawString(String.format("Distance: %.2fm", distance), (int) cx, (int) (cy + 45));
            for (Lap lap : laps) {
                g2D.drawString(
                        String.format("%s %s: %.2f", lap.getLapTime(), variable.getName(),
                                3.6 * findYSort(distance, lap)// ,
                        // variable.getUnit()
                        ), (int) cx, (int) cy - 45 * i);
                i++;
            }

            MainSource.pointerVariableInfo.setPointerPanel(this);

        } else if (MainSource.pointerVariableInfo.getPointerPanel() != this
                && MainSource.pointerVariableInfo.getPointerPanel() != null) {

            LineGraph pointerPanel = MainSource.pointerVariableInfo.getPointerPanel();

            double altx = mainPanel.getWidth() * pointerPanel.getRelativeXPercent();
            double alty = mainPanel.getHeight() * pointerPanel.getRelativeYPercent();

            double distance = minXcoord + (sizeXcoord * (altx / mainPanelWidth));

            if (distance > 0 && pointerPanel.getRelativeYPercent() < 1 && alty > 0) {

                g2D.setColor(Color.BLACK);
                g2D.drawLine((int) altx, mainPanel.getY(), (int) altx, mainPanel.getHeight());
                int i = 0;
                g2D.drawString(String.format("Distance: %.2fm", distance), (int) altx, (int) (alty + 45));

                for (Lap lap : laps) {
                    g2D.drawString(
                            String.format("%s %s: %.2f", lap.getLapTime(), variable.getName(),
                                    3.6 * findYSort(distance, lap)// , variable.getUnit()
                            ), (int) altx, (int) alty - 45 * i);
                    i++;
                }

            }
        }

    }

    private double getRelativeYPercent() {

        return cy / mainPanelHeight;

    }

    public double findYSort(double distance, Lap lap) {

        IBTInterface ibtLapVar = lap.getIbtInterface();
        IBTVariable lapDistVar = ibtLapVar.getIBTVariablesHashMap().get("LapDist");

        int left = lap.getLapZoomedStartFrame();
        int right = lap.getLapZoomedEndFrame();

        while (left <= right) {

            int mid = (left + right) / 2;

            double frameDistanceOne = (float) lap.getIbtInterface().getVariableValueAtFrame(mid, lapDistVar);
            double frameDistanceTwo = (float) lap.getIbtInterface().getVariableValueAtFrame(mid + 1, lapDistVar);

            if (frameDistanceOne <= distance && distance < frameDistanceTwo) {
                pointerFrame = left;
                return ((float) ibtLapVar.getVariableValueAtFrame(left, variable)
                        + (float) ibtLapVar.getVariableValueAtFrame(right, variable)) / 2;
            } else if (frameDistanceOne < distance) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }

        }

        return 0;

    }

    public double getFrame() {

        return pointerFrame;

    }

    public double getRelativeXPercent() {

        return cx / mainPanelWidth;

    }

    private void zoomFunction(MouseWheelEvent e) {

        int notches = e.getWheelRotation();
        int units = e.getUnitsToScroll();

        System.out.println(units);

        double xPercent = getRelativeXPercent();

        ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();

        int multiplier = 1;
        int multiplierTwo = 1;

        if (controlPressed == true) {
            multiplier = 100;
        }

        if (shiftPressed == true) {
            multiplierTwo = 10;
        }

        if (xPercent > 0 && xPercent < 1) {

            double altXPercent = 1 - xPercent;

            int startFrameChange = (int) Math.round(multiplierTwo * multiplier * 6 * xPercent);
            int endFrameChange = (int) Math.round(multiplierTwo * multiplier * 6 * altXPercent);

            if (notches < 0) {

                for (Lap lap : laps) {
                    lap.setLapZoomedStartFrame(startFrameChange);
                    lap.setLapZoomedEndFrame(-1 * endFrameChange);
                }

            } else if (notches > 0) {

                for (Lap lap : laps) {
                    lap.setLapZoomedStartFrame(-1 * startFrameChange);
                    lap.setLapZoomedEndFrame(endFrameChange);
                }

            }

        }

    }

}
