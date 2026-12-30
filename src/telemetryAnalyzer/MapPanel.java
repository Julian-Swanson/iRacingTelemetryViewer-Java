package telemetryAnalyzer;

import java.awt.image.BufferedImage;
import java.util.ArrayList;

import Main.MainSource;
import telemetryParser.IBTVariable;
import telemetryParser.Lap;

import java.awt.*;
import java.awt.event.MouseWheelEvent;

public class MapPanel extends AnalysisGraphPanel {

    protected Point p;

    protected Point screenLocation;

    protected double scrX;

    protected double scrY;

    protected double cx;

    protected double cy;

    protected BufferedImage panelImage;

    protected int revisionCounter;

    private double minXcoord;

    private double maxXcoord;

    private double sizeXcoord;

    private double maxYcoord;

    private double minYcoord;

    private double sizeYcoord;

    private double xCorrection;

    private double scale;

    private ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();

    private IBTVariable xLocationVariable = laps.get(0).getIbtInterface().getIBTVariablesHashMap().get("Lon");
    private IBTVariable yLocationVariable = laps.get(0).getIbtInterface().getIBTVariablesHashMap().get("Lat");

    private double minDistanceCoord;

    private double maxDistanceCoord;

    private double sizeDistanceCoord;

    public MapPanel() {

        super(0, null);

        mainPanel.setBorder(null);

        mainPanel.addMouseWheelListener(e -> {
            zoomFunction(e);
        });

        MainSource.guiContainer.setRevisionCounter();

    }

    @Override
    protected void configureMap() {

        g2D.setColor(Color.BLACK);

        double rawYCoordOne;
        double rawYCoordTwo;
        double rawXCoordOne;
        double rawXCoordTwo;

        int mainWidth = mainPanel.getWidth();
        int mainHeight = mainPanel.getHeight();

        minXcoord = Double.POSITIVE_INFINITY;
        maxXcoord = Double.NEGATIVE_INFINITY;
        minYcoord = Double.POSITIVE_INFINITY;
        maxYcoord = Double.NEGATIVE_INFINITY;
        minDistanceCoord = Double.POSITIVE_INFINITY;
        maxDistanceCoord = Double.NEGATIVE_INFINITY;

        for (Lap lap : laps) {
            for (int i = lap.getLapZoomedStartFrame(); i < lap.getLapZoomedEndFrame(); i++) {

                rawXCoordOne = ((double) lap.getIbtInterface().getVariableValueAtFrame(i, xLocationVariable));
                rawYCoordOne = ((double) lap.getIbtInterface().getVariableValueAtFrame(i, yLocationVariable));
                double rawDistanceCoord = ((float) lap.getIbtInterface().getVariableValueAtFrame(i, laps.get(0).getIbtInterface().getIBTVariablesHashMap().get("LapDist")));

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

                if (rawDistanceCoord > maxDistanceCoord) {
                    maxDistanceCoord = rawDistanceCoord;
                }

                if (rawDistanceCoord < minDistanceCoord) {
                    minDistanceCoord = rawDistanceCoord;
                }

                sizeDistanceCoord = maxDistanceCoord - minDistanceCoord;

            }
        }

        xCorrection = Math.cos(Math.toRadians((maxYcoord + minYcoord) / 2));
        scale = Math.min(
                mainWidth / (sizeXcoord * xCorrection),
                mainHeight / sizeYcoord);

        g2D.translate(mainPanel.getX(), mainPanel.getY());

        for (Lap lap : laps) {

            for (int i = lap.getLapZoomedStartFrame(); i < lap.getLapZoomedEndFrame(); i++) {

                rawYCoordOne = ((double) lap.getIbtInterface().getVariableValueAtFrame(i, yLocationVariable));
                rawXCoordOne = ((double) lap.getIbtInterface().getVariableValueAtFrame(i, xLocationVariable));
                rawYCoordTwo = ((double) lap.getIbtInterface().getVariableValueAtFrame(i + 1, yLocationVariable));
                rawXCoordTwo = ((double) lap.getIbtInterface().getVariableValueAtFrame(i + 1, xLocationVariable));

                double xValueOne = (rawXCoordOne - minXcoord) * xCorrection * scale;
                double xValueTwo = (rawXCoordTwo - minXcoord) * xCorrection * scale;

                double yValueOne = mainHeight
                        - (rawYCoordOne - minYcoord) * scale;
                double yValueTwo = mainHeight
                        - (rawYCoordTwo - minYcoord) * scale;

                g2D.setColor(lap.getColor());

                g2D.drawLine((int) Math.round(xValueOne), (int) Math.round(yValueOne), (int) Math.round(xValueTwo),
                        (int) Math.round(yValueTwo));

            }

        }

    }

    @Override
    protected void configureXAxisPanel() {
    }

    @Override
    protected void configureYAxisPanel() {
    }

    @Override
    protected void pointer() {

        if (MainSource.pointerVariableInfo.getPointerPanel() != this
                && MainSource.pointerVariableInfo.getPointerPanel() != null) {

            AnalysisGraphPanel pointerPanel = MainSource.pointerVariableInfo.getPointerPanel();
            double altx = mainPanel.getWidth() * pointerPanel.getRelativeXPercent();
            double alty = mainPanel.getHeight() * pointerPanel.getRelativeYPercent();
            double distance = minDistanceCoord + (sizeDistanceCoord * (altx / mainPanelWidth));
            ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();

            if (distance > 0 && pointerPanel.getRelativeYPercent() < 1 && alty > 0) {

                g2D.setColor(Color.BLACK);

                for (Lap lap : laps) {

                    int frame = findFrameAtDistance(lap, distance);

                    double rawYCoord = ((double) lap.getIbtInterface().getVariableValueAtFrame(frame,
                            yLocationVariable));
                    double rawXCoord = ((double) lap.getIbtInterface().getVariableValueAtFrame(frame,
                            xLocationVariable));

                    int xValue = (int) Math.round((rawXCoord - minXcoord) * xCorrection * scale);

                    int yValue = (int) Math.round(mainPanel.getHeight()
                            - (rawYCoord - minYcoord) * scale);

                    g2D.setColor(lap.getColor());

                    g2D.fillOval(xValue - 5, yValue - 5, 10, 10);

                    g2D.drawString(String.format("Distance: %.2fm", distance), xValue, yValue);

                }

            }
        }

    }

    @Override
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

                    double newStartDistance = startDistance + startDistanceChange;
                    double newEndDistance = endDistance - endDistanceChange;

                    int startFrameChange = findFrameAtDistance(lap, newStartDistance);
                    int endFrameChange = findFrameAtDistance(lap, newEndDistance);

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

                    double newStartDistance = startDistance - startDistanceChange;
                    double newEndDistance = endDistance + endDistanceChange;

                    int startFrameChange = findFrameAtDistance(lap, newStartDistance);
                    int endFrameChange = findFrameAtDistance(lap, newEndDistance);

                    lap.setLapZoomedStartFrame(startFrameChange);
                    lap.setLapZoomedEndFrame(endFrameChange);
                }

            }

        }

    }

}
