package telemetryAnalyzer;

import java.util.ArrayList;

import Main.MainSource;
import javax.swing.Timer;
import java.awt.*;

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

    LineGraph(IBTVariable variable) {
        this.variable = variable;
        xPadding = 20;
        yPadding = 20;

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
        pointer();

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

        addLabelsXAxis();
        addLabelsYAxis();

        g2D.translate(mainPanel.getX(), mainPanel.getY());

        for (Lap lap : laps) {

            for (int i = lap.getLapStartFrame(); i < lap.getLapEndFrame(); i++) {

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

                double framePointOne = ((double) rawXCoordOne / (double) sizeXcoord) * mainWidth;
                double framePointTwo = ((double) rawXCoordTwo / (double) sizeXcoord) * mainWidth;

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

        double splitLabelsNum = sizeXcoord / splitsAmountX;

        for (int i = 0; i < splitsAmountX; i++) {
            g2D.drawString(String.format("%.2f %s", splitLabelsNum * i, "m"),
                    (int) Math.round(xPadding + splitOffsetX * i), mainPanelHeight + yPadding / 2);
        }

    }

    private void addLabelsYAxis() {

        xPadding = 70;

        double splitsLabelsNum = sizeYcoord / splitsAmountY;

        double multiplier = 1;

        String variableUnit = variable.getUnit();

        if (variable.getName().equals("Speed")) {
            multiplier = 3.6;
            variableUnit = "km/h";
        }

        int i = (int) Math.round((minYcoord / sizeYcoord) * splitsAmountY);

        while (i < splitsAmountY) {
            g2D.drawString(
                    String.format("%.2f %s", multiplier * maxYcoord - multiplier * splitsLabelsNum * i, variableUnit),
                    0, (int) Math.round(splitOffsetY * i));
            i++;
        }

    }

    private void pointer() {

        Point p = MouseInfo.getPointerInfo().getLocation();
        Point screenLocation = mainPanel.getLocationOnScreen();

        double scrX = screenLocation.getX();
        double scrY = screenLocation.getY();

        double cx = p.x - scrX;
        double cy = p.y - scrY;

        ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();

        if ((cx > 0 && cx < mainPanel.getWidth())
                && (cy > mainPanel.getY() && cy < mainPanel.getHeight())) {

            double distance = sizeXcoord * (cx / mainPanelWidth);

            g2D.setColor(Color.BLACK);
            g2D.drawLine((int) cx, mainPanel.getY(), (int) cx, mainPanel.getHeight());
            int i = 0;
            g2D.drawString(String.format("Distance: %.2fm", distance), (int) cx, (int) (cy + 45));
            for (Lap lap : laps) {
                g2D.drawString(
                        String.format("%s %s: %.2f", lap.getLapTime(), variable.getName(), 3.6 * findY(distance, lap)// ,
                                                                                                                     // variable.getUnit()
                        ), (int) cx, (int) cy - 45 * i);
                i++;
            }

            MainSource.pointerVariableInfo.setPointerPanel(this);

        } else if (MainSource.pointerVariableInfo.getPointerPanel() != this) {

            LineGraph pointerPanel = MainSource.pointerVariableInfo.getPointerPanel();

            cx = mainPanel.getWidth() * pointerPanel.getRelativeXPercent();
            cy = mainPanel.getHeight() * pointerPanel.getRelativeYPercent();

            double distance = sizeXcoord * (cx / mainPanelWidth);

            if (distance > 0 && pointerPanel.getRelativeYPercent() < 1 && cy > 0) {

                g2D.setColor(Color.BLACK);
                g2D.drawLine((int) cx, mainPanel.getY(), (int) cx, mainPanel.getHeight());
                int i = 0;
                g2D.drawString(String.format("Distance: %.2fm", distance), (int) cx, (int) (cy + 45));

                for (Lap lap : laps) {
                    g2D.drawString(
                            String.format("%s %s: %.2f", lap.getLapTime(), variable.getName(),
                                    3.6 * findY(distance, lap)// , variable.getUnit()
                            ), (int) cx, (int) cy - 45 * i);
                    i++;
                }

            }
        }

    }

    private double getRelativeYPercent() {

        Point p = MouseInfo.getPointerInfo().getLocation();
        Point screenLocation = mainPanel.getLocationOnScreen();
        double scrY = screenLocation.getY();
        double cy = p.y - scrY;

        return cy / mainPanelHeight;

    }

    public double findY(double distance, Lap lap) {

        IBTInterface ibtLapVar = lap.getIbtInterface();
        IBTVariable lapDistVar = ibtLapVar.getIBTVariablesHashMap().get("LapDist");

        for (int i = lap.getLapStartFrame(); i < lap.getLapEndFrame(); i++) {

            double frameDistance = (float) lap.getIbtInterface().getVariableValueAtFrame(i, lapDistVar);
            double frameDistanceTwo = (float) lap.getIbtInterface().getVariableValueAtFrame(i + 1, lapDistVar);

            if (frameDistance <= distance && distance < frameDistanceTwo) {
                pointerFrame = i;
                return ((float) ibtLapVar.getVariableValueAtFrame(i, variable)
                        + (float) ibtLapVar.getVariableValueAtFrame(i, variable)) / 2;
            }

        }

        return 0;

    }

    public double findYSort(double distance, Lap lap) {

        IBTInterface ibtLapVar = lap.getIbtInterface();
        IBTVariable lapDistVar = ibtLapVar.getIBTVariablesHashMap().get("LapDist");

        int left = lap.getLapStartFrame();
        int right = lap.getLapEndFrame();

        while (left <= right) {
            
            int mid = (left + right)/2;

            double frameDistanceOne = (float) lap.getIbtInterface().getVariableValueAtFrame(mid, lapDistVar);
            double frameDistanceTwo = (float) lap.getIbtInterface().getVariableValueAtFrame(mid+1, lapDistVar);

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
/* 
        for (int i = lap.getLapStartFrame(); i < lap.getLapEndFrame(); i++) {

            double frameDistance = (float) lap.getIbtInterface().getVariableValueAtFrame(i, lapDistVar);
            double frameDistanceTwo = (float) lap.getIbtInterface().getVariableValueAtFrame(i + 1, lapDistVar);

            if (frameDistance <= distance && distance < frameDistanceTwo) {
                pointerFrame = i;
                return ((float) ibtLapVar.getVariableValueAtFrame(i, variable)
                        + (float) ibtLapVar.getVariableValueAtFrame(i, variable)) / 2;
            }

        }
*/
        return 0;

    }

    public double getFrame() {

        return pointerFrame;

    }

    public double getRelativeXPercent() {

        Point p = MouseInfo.getPointerInfo().getLocation();
        Point screenLocation = mainPanel.getLocationOnScreen();
        double scrX = screenLocation.getX();
        double cx = p.x - scrX;

        return cx / mainPanelWidth;

    }

}
