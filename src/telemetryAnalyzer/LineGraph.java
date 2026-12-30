package telemetryAnalyzer;

import java.util.ArrayList;

import Main.MainSource;
import java.awt.*;
import java.awt.event.MouseWheelEvent;

import telemetryParser.IBTInterface;
import telemetryParser.IBTVariable;
import telemetryParser.Lap;

public class LineGraph extends AnalysisGraphPanel {

    protected IBTVariable variable;
    protected double sizeYcoord;
    protected double sizeXcoord;
    protected double maxYcoord;
    protected double minYcoord;
    protected double maxXcoord;
    protected double minXcoord;
    protected int pointerFrame;

    protected boolean controlPressed = false;
    protected boolean shiftPressed = false;

    LineGraph(IBTVariable variable) {

        this.variable = variable;
        xPadding = 70;
        yPadding = 20;

        mainPanel.addMouseWheelListener(e -> {
            zoomFunction(e);
        });

        MainSource.guiContainer.setRevisionCounter();
    }

    /*
     * @Override
     * public void paint(Graphics g) {
     * 
     * super.paint(g);
     * 
     * g2D = (Graphics2D) g;
     * 
     * xAxisPanel.setBounds(xPadding, this.getHeight() - yPadding, this.getWidth() -
     * xPadding, yPadding);
     * mainPanel.setBounds(xPadding, 0, this.getWidth() - xPadding, this.getHeight()
     * - yPadding);
     * yAxisPanel.setBounds(0, 0, xPadding, this.getHeight());
     * 
     * if (MainSource.guiContainer.getNeedsRepainting()) {
     * 
     * configureXAxisPanel();
     * configureYAxisPanel();
     * configureMainPanel();
     * 
     * MainSource.guiContainer.setNeedsRepainting(false);
     * 
     * }
     * 
     * p = MouseInfo.getPointerInfo().getLocation();
     * screenLocation = mainPanel.getLocationOnScreen();
     * 
     * scrX = screenLocation.getX();
     * scrY = screenLocation.getY();
     * 
     * cx = p.x - scrX;
     * cy = p.y - scrY;
     * 
     * pointer();
     * 
     * }
     */
    @Override
    protected void configureMainPanel() {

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
                rawYCoordOne = ((Float) lap.getIbtInterface().getVariableValueAtFrame(i, variable));

                if (rawXCoordOne > maxXcoord) {
                    maxXcoord = rawXCoordOne;
                }

                if (rawXCoordOne < minXcoord) {
                    minXcoord = rawXCoordOne;
                }

                sizeXcoord = maxXcoord - minXcoord;

                if (rawYCoordOne > maxYcoord) {
                    maxYcoord = rawYCoordOne;
                }

                if (minYcoord > rawYCoordOne) {
                    minYcoord = rawYCoordOne;
                }

                sizeYcoord = maxYcoord - minYcoord;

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

    protected void addLabelsXAxis() {

        double splitLabelsNum = ((sizeXcoord) / splitsAmountX);

        for (int i = 0; i < splitsAmountX; i++) {
            g2D.drawString(String.format("%.2f %s", minXcoord + splitLabelsNum * i, "m"),
                    (int) Math.round(xPadding + splitOffsetX * (i)), mainPanelHeight + yPadding / 2);
        }

    }

    protected void addLabelsYAxis() {

        double splitsLabelsNum = ((sizeYcoord) / splitsAmountY);

        double multiplier = 1;

        String variableUnit = variable.getUnit();

        if (variable.getName().equals("Speed")) {
            multiplier = 3.6;
            variableUnit = "km/h";
        }

        g2D.drawString(
                String.format("%.2f %s", multiplier * maxYcoord - multiplier * splitsLabelsNum * 0, variableUnit),
                0, 10);

        for (int i = 1; i <= splitsAmountY; i++) {

            g2D.drawString(
                    String.format("%.2f %s", multiplier * maxYcoord - multiplier * splitsLabelsNum * i,
                            variableUnit),
                    0, (int) Math.round(splitOffsetY * i));

        }

    }

    @Override
    protected void pointer() {

        ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();

        double multiplier = 1;

        if (variable.getName().equals("Speed")) {
            multiplier = 3.6;
        }

        if ((cx > 0 && cx < mainPanel.getWidth())
                && (cy > mainPanel.getY() && cy < mainPanel.getHeight())) {

            double distance = minXcoord + (sizeXcoord * (cx / mainPanelWidth));

            g2D.setColor(Color.BLACK);
            g2D.drawLine((int) cx, mainPanel.getY(), (int) cx, mainPanel.getHeight());
            int i = 0;
            g2D.drawString(String.format("Distance: %.2fm", distance), (int) cx, (int) (cy + 45));
            for (Lap lap : laps) {
                g2D.drawString(
                        String.format("%s %s: %.2f", lap.getLapTimeString(), variable.getName(),
                                multiplier * findYSort(distance, lap)// ,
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
                            String.format("%s %s: %.2f", lap.getLapTimeString(), variable.getName(),
                                    multiplier * findYSort(distance, lap)),
                            (int) altx, (int) alty - 45 * i);
                    i++;
                }

            }
        }

    }

    protected double getRelativeYPercent() {

        return cy / mainPanelHeight;

    }

    protected double findYSort(double distance, Lap lap) {

        IBTInterface ibtLapVar = lap.getIbtInterface();
        IBTVariable lapDistVar = ibtLapVar.getIBTVariablesHashMap().get("LapDist");

        int left = lap.getLapZoomedStartFrame();
        int right = lap.getLapZoomedEndFrame();

        while (left <= right) {

            int mid = (left + right) / 2;

            double frameDistanceOne = (float) lap.getIbtInterface().getVariableValueAtFrame(mid, lapDistVar);
            double frameDistanceTwo = (float) lap.getIbtInterface().getVariableValueAtFrame(mid + 1, lapDistVar);

            if (frameDistanceOne <= distance && distance < frameDistanceTwo) {
                pointerFrame = mid;
                return (float) ibtLapVar.getVariableValueAtFrame(mid, variable);
            } else if (frameDistanceOne < distance) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }

        }

        return 0;

    }

    protected double getFrame() {

        return pointerFrame;

    }

    protected double getRelativeXPercent() {

        return cx / mainPanelWidth;

    }

    protected int findFrameAtX(Lap lap, double distance) {

        IBTInterface ibtLapVar = lap.getIbtInterface();
        IBTVariable lapDistVar = ibtLapVar.getIBTVariablesHashMap().get("LapDist");

        int left = lap.getLapStartFrame();
        int right = lap.getLapEndFrame();

        if (distance > lap.getMaxDistance()) {
            return right;
        }

        if (distance < 0) {
            return left;
        }

        while (left <= right) {

            int mid = (left + right) / 2;

            double frameDistanceOne = (float) lap.getIbtInterface().getVariableValueAtFrame(mid, lapDistVar);
            double frameDistanceTwo = (float) lap.getIbtInterface().getVariableValueAtFrame(mid + 1, lapDistVar);

            if (frameDistanceOne <= distance && distance < frameDistanceTwo) {
                pointerFrame = mid;
                return pointerFrame;
            } else if (frameDistanceOne < distance) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }

        }

        return 0;

    }

    protected void zoomFunction(MouseWheelEvent e) {

        MainSource.guiContainer.setRevisionCounter();

        int notches = e.getWheelRotation();
        int units = e.getUnitsToScroll();

        System.out.println(units);

        double xPercent = getRelativeXPercent();

        ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();

        int multiplier = 1;
        int multiplierTwo = 1;

        if (e.isControlDown()) {
            multiplier = 100;
        }

        if (e.isShiftDown()) {
            multiplierTwo = 10;
        }

        if (xPercent > 0 && xPercent < 1) {

            double altXPercent = 1 - xPercent;

            int startDistanceChange = (int) Math.round(multiplierTwo * multiplier * 6 * xPercent);
            int endDistanceChange = (int) Math.round(multiplierTwo * multiplier * 6 * altXPercent);

            if (notches < 0) {

                for (Lap lap : laps) {

                    double startDistance = (float) lap.getIbtInterface().getVariableValueAtFrame(
                            lap.getLapZoomedStartFrame(),
                            lap.getIbtInterface().getIBTVariablesHashMap().get("LapDist"));
                    double endDistance = (float) lap.getIbtInterface().getVariableValueAtFrame(
                            lap.getLapZoomedEndFrame(), lap.getIbtInterface().getIBTVariablesHashMap().get("LapDist"));

                    System.out.println("distances");

                    System.out.println(startDistance);
                    System.out.println(endDistance);

                    System.out.println("changes");

                    System.out.println(startDistanceChange);
                    System.out.println(endDistanceChange);

                    double newStartDistance = startDistance + startDistanceChange;
                    double newEndDistance = endDistance - endDistanceChange;

                    int startFrameChange = findFrameAtX(lap, newStartDistance);
                    int endFrameChange = findFrameAtX(lap, newEndDistance);

                    System.out.println("frames");

                    System.out.println(startFrameChange);
                    System.out.println(endFrameChange);

                    System.out.println(" ");

                    lap.setLapZoomedStartFrame(startFrameChange);
                    lap.setLapZoomedEndFrame(endFrameChange);
                }

            } else if (notches > 0) {

                for (Lap lap : laps) {

                    double startDistance = (float) lap.getIbtInterface().getVariableValueAtFrame(
                            lap.getLapZoomedStartFrame(),
                            lap.getIbtInterface().getIBTVariablesHashMap().get("LapDist"));
                    double endDistance = (float) lap.getIbtInterface().getVariableValueAtFrame(
                            lap.getLapZoomedEndFrame(), lap.getIbtInterface().getIBTVariablesHashMap().get("LapDist"));

                    System.out.println("distances");

                    System.out.println(startDistance);
                    System.out.println(endDistance);

                    double newStartDistance = startDistance - startDistanceChange;
                    double newEndDistance = endDistance + endDistanceChange;

                    int startFrameChange = findFrameAtX(lap, newStartDistance);
                    int endFrameChange = findFrameAtX(lap, newEndDistance);

                    System.out.println("frames");

                    System.out.println(startFrameChange);
                    System.out.println(endFrameChange);

                    System.out.println(" ");

                    lap.setLapZoomedStartFrame(startFrameChange);
                    lap.setLapZoomedEndFrame(endFrameChange);
                }

            }

        }

    }

}
