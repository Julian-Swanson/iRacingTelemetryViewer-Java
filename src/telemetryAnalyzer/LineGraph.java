package telemetryAnalyzer;

import java.util.ArrayList;

import Main.MainSource;
import java.awt.*;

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

        MainSource.guiContainer.setRevisionCounter();
    }

    @Override
    protected void configureMainPanel() {

        if (MainSource.lapsContainer.getLaps().isEmpty()) {
            return;
        }

        if (MainSource.guiContainer.getOverlayStatus()) {
            g2D.setColor(Color.WHITE);
        } else {
            g2D.setColor(Color.BLACK);
        }

        ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();

        double rawYCoordOne;
        double rawYCoordTwo;
        double rawXCoordOne;
        double rawXCoordTwo;

        int mainWidth = mainPanel.getWidth();
        int mainHeight = mainPanel.getHeight();

        minXcoord = Double.POSITIVE_INFINITY;
        maxXcoord = Double.NEGATIVE_INFINITY;

        for (Lap lap : laps) {

            IBTVariable lapDistVar = lap.getIbtInterface().getIBTVariablesHashMap().get("LapDist");

            for (int i = lap.getLapZoomedStartFrame(); i < lap.getLapZoomedEndFrame(); i++) {

                rawXCoordOne = (lap.getIbtInterface().getVariableValueAtFrame(i, lapDistVar)).doubleValue();
                rawYCoordOne = (lap.getIbtInterface().getVariableValueAtFrame(i, variable)).doubleValue();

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

            IBTVariable lapDistVar = lap.getIbtInterface().getIBTVariablesHashMap().get("LapDist");

            for (int i = lap.getLapZoomedStartFrame(); i < lap.getLapZoomedEndFrame(); i++) {

                rawYCoordOne = (lap.getIbtInterface().getVariableValueAtFrame(i, variable)).doubleValue();
                rawXCoordOne = (lap.getIbtInterface().getVariableValueAtFrame(i, lapDistVar)).doubleValue();
                rawYCoordTwo = (lap.getIbtInterface().getVariableValueAtFrame(i + 1, variable)).doubleValue();
                rawXCoordTwo = (lap.getIbtInterface().getVariableValueAtFrame(i + 1, lapDistVar)).doubleValue();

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

            if (MainSource.guiContainer.getOverlayStatus()) {
                g2D.setColor(Color.WHITE);
            } else {
                g2D.setColor(Color.BLACK);
            }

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

            AnalysisGraphPanel pointerPanel = MainSource.pointerVariableInfo.getPointerPanel();

            double altx = mainPanel.getWidth() * pointerPanel.getRelativeXPercent();
            double alty = mainPanel.getHeight() * pointerPanel.getRelativeYPercent();

            double distance = minXcoord + (sizeXcoord * (altx / mainPanelWidth));

            if (distance > 0 && pointerPanel.getRelativeYPercent() < 1 && alty > 0) {

                if (MainSource.guiContainer.getOverlayStatus()) {
                    g2D.setColor(Color.WHITE);
                } else {
                    g2D.setColor(Color.BLACK);
                }
                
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

    protected double findYSort(double distance, Lap lap) {

        IBTInterface ibtLapVar = lap.getIbtInterface();
        IBTVariable lapDistVar = ibtLapVar.getIBTVariablesHashMap().get("LapDist");

        int left = lap.getLapZoomedStartFrame();
        int right = lap.getLapZoomedEndFrame();

        while (left <= right) {

            int mid = (left + right) / 2;

            double frameDistanceOne = lap.getIbtInterface().getVariableValueAtFrame(mid, lapDistVar).doubleValue();
            double frameDistanceTwo = lap.getIbtInterface().getVariableValueAtFrame(mid + 1, lapDistVar).doubleValue();

            if (frameDistanceOne <= distance && distance < frameDistanceTwo) {
                pointerFrame = mid;
                return ibtLapVar.getVariableValueAtFrame(mid, variable).doubleValue();
            } else if (frameDistanceOne < distance) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }

        }

        return 0;

    }

}
