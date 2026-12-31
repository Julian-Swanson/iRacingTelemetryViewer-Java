package telemetryAnalyzer;

import java.awt.Color;
import java.util.ArrayList;

import Main.MainSource;
import telemetryParser.IBTInterface;
import telemetryParser.IBTVariable;
import telemetryParser.Lap;

public class DeltaGraph extends LineGraph {

    protected Lap referenceLap = null;

    DeltaGraph(IBTVariable variable) {
        super(variable);
    }

    @Override
    protected void configureMainPanel() {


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

        double referenceLapYAtRawXOne;
        double referenceLapYAtRawXTwo;

        double deltaYOne;
        double deltaYTwo;

        int mainWidth = mainPanel.getWidth();
        int mainHeight = mainPanel.getHeight();

        double maxLapTime = 0;

        minXcoord = Double.POSITIVE_INFINITY;
        maxXcoord = Double.NEGATIVE_INFINITY;

        minYcoord = Double.POSITIVE_INFINITY;
        maxYcoord = Double.NEGATIVE_INFINITY;

        for (Lap lap : laps) {

            if (lap == MainSource.lapsContainer.getReferenceLap()) {
                referenceLap = lap;
            } else if (referenceLap == null) {
                if (maxLapTime < lap.getLapTime()) {
                    maxLapTime = lap.getLapTime();
                    referenceLap = lap;
                    MainSource.lapsContainer.setReferenceLap(referenceLap);
                }
            }

        }

        for (Lap lap : laps) {
            
            IBTVariable lapDistVar = lap.getIbtInterface().getIBTVariablesHashMap().get("LapDist");

            for (int i = lap.getLapZoomedStartFrame(); i < lap.getLapZoomedEndFrame(); i++) {

                rawXCoordOne = ((Float) lap.getIbtInterface().getVariableValueAtFrame(i, lapDistVar));

                if (rawXCoordOne > maxXcoord) {
                    maxXcoord = rawXCoordOne;
                }

                if (rawXCoordOne < minXcoord) {
                    minXcoord = rawXCoordOne;
                }

                sizeXcoord = maxXcoord - minXcoord;

                rawYCoordOne = (i - lap.getLapStartFrame()) / (double) lap.getTickRate();
                referenceLapYAtRawXOne = findYSort(rawXCoordOne, referenceLap);

                deltaYOne = rawYCoordOne - referenceLapYAtRawXOne;

                if (deltaYOne > maxYcoord) {
                    maxYcoord = deltaYOne;
                }

                if (minYcoord > deltaYOne) {
                    minYcoord = deltaYOne;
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

                rawYCoordOne = (i - lap.getLapStartFrame()) / (double) lap.getTickRate();
                rawYCoordTwo = (i + 1 - lap.getLapStartFrame()) / (double) lap.getTickRate();

                rawXCoordOne = ((Float) lap.getIbtInterface().getVariableValueAtFrame(i, lapDistVar));
                rawXCoordTwo = ((Float) lap.getIbtInterface().getVariableValueAtFrame(i + 1, lapDistVar));

                referenceLapYAtRawXOne = findYSort(rawXCoordOne, referenceLap);
                referenceLapYAtRawXTwo = findYSort(rawXCoordTwo, referenceLap);

                deltaYOne = rawYCoordOne - referenceLapYAtRawXOne;
                deltaYTwo = rawYCoordTwo - referenceLapYAtRawXTwo;

                double framePointOne = (rawXCoordOne - minXcoord) / sizeXcoord * mainWidth;
                double framePointTwo = (rawXCoordTwo - minXcoord) / sizeXcoord * mainWidth;

                double valuePointOne = mainHeight
                        - ((double) (deltaYOne - minYcoord) / (double) sizeYcoord) * mainHeight;
                double valuePointTwo = mainHeight
                        - ((double) (deltaYTwo - minYcoord) / (double) sizeYcoord) * mainHeight;

                g2D.setColor(lap.getColor());

                g2D.drawLine((int) framePointOne, (int) valuePointOne, (int) framePointTwo, (int) valuePointTwo);

            }

        }

    }

    @Override
    protected double findYSort(double distance, Lap lap) {

        IBTInterface ibtLapVar = lap.getIbtInterface();
        IBTVariable lapDistVar = ibtLapVar.getIBTVariablesHashMap().get("LapDist");

        int left = lap.getLapZoomedStartFrame();
        int right = lap.getLapZoomedEndFrame();

        if (distance >= lap.getIbtInterface().getVariableValueAtFrame(right, lapDistVar).doubleValue()) {
            return (lap.getLapZoomedEndFrame() - lap.getLapStartFrame()) / (double) lap.getTickRate();
        } else if (distance <= lap.getIbtInterface().getVariableValueAtFrame(left, lapDistVar).doubleValue()) {
            return (lap.getLapZoomedStartFrame() - lap.getLapStartFrame()) / (double) lap.getTickRate();
        }

        right--;

        while (left <= right) {

            int mid = (left + right) / 2;

            double frameDistanceOne = lap.getIbtInterface().getVariableValueAtFrame(mid, lapDistVar).doubleValue();
            double frameDistanceTwo = lap.getIbtInterface().getVariableValueAtFrame(mid + 1, lapDistVar).doubleValue();

            if (frameDistanceOne <= distance && distance < frameDistanceTwo) {
                double fraction = (distance - frameDistanceOne)
                        / (frameDistanceTwo - frameDistanceOne);

                return (mid + fraction - lap.getLapStartFrame()) / (double) lap.getTickRate();
            } else if (frameDistanceOne < distance) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }

        }

        return 0;

    }

    protected double findY(double distance, Lap lap) {

        if (referenceLap != null) {
            return findYSort(distance, lap) - findYSort(distance, referenceLap);
        }

        return 0;

    }

    @Override
    protected void pointer() {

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
                        String.format("%s %s: %.2f", lap.getLapTimeString(), variable.getName(),
                                findY(distance, lap)// ,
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

                g2D.setColor(Color.BLACK);
                g2D.drawLine((int) altx, mainPanel.getY(), (int) altx, mainPanel.getHeight());
                int i = 0;
                g2D.drawString(String.format("Distance: %.2fm", distance), (int) altx, (int) (alty + 45));

                for (Lap lap : laps) {
                    g2D.drawString(
                            String.format("%s %s: %.2f", lap.getLapTimeString(), variable.getName(),
                                    findY(distance, lap)),
                            (int) altx, (int) alty - 45 * i);
                    i++;
                }

            }
        }

    }

}
