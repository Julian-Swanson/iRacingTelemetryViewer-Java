package telemetryAnalyzer;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import javax.swing.Timer;

import Main.MainSource;

import java.awt.*;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import telemetryParser.IBTInterface;
import telemetryParser.IBTVariable;
import telemetryParser.Lap;

public class AnalysisGraphPanel extends JPanel implements ActionListener {

    protected Graphics2D g2D;

    protected JPanel mainPanel;
    protected JPanel xAxisPanel;
    protected JPanel yAxisPanel;

    private static final Timer timer = new Timer(1, null);

    protected int splitsAmountY;
    protected int splitsAmountX;
    protected double splitOffsetY;
    protected double splitOffsetX;
    protected int xPadding;
    protected int yPadding;

    protected int mainPanelWidth;

    protected int mainPanelHeight;

    protected Point p;

    protected Point screenLocation;

    protected double scrX;

    protected double scrY;

    protected double cx;

    protected double cy;

    protected BufferedImage panelImage;

    protected int revisionCounter;

    private int pointerFrame;

    AnalysisGraphPanel(int padding, IBTVariable variable) {

        this.setSize(500, 500);

        this.xPadding = padding;
        this.yPadding = padding;

        this.setBorder(BorderFactory.createLineBorder(
                MainSource.guiContainer.getOverlayStatus() ? Color.WHITE : Color.BLACK));

        yAxisPanel = new JPanel();
        yAxisPanel.setBounds(0, 0, padding, this.getHeight());

        xAxisPanel = new JPanel();
        xAxisPanel.setBounds(padding, this.getHeight() - padding, this.getWidth() - padding, padding);

        mainPanel = new JPanel();
        mainPanel.setBounds(padding, 0, this.getWidth() - padding, this.getHeight() - padding);
        mainPanel.setBorder(BorderFactory.createLineBorder(
                MainSource.guiContainer.getOverlayStatus() ? Color.WHITE : Color.BLACK));

        this.setLayout(null);

        this.add(yAxisPanel);
        this.add(xAxisPanel);
        this.add(mainPanel);

        this.setOpaque(false);
        mainPanel.setOpaque(false);
        xAxisPanel.setOpaque(false);
        yAxisPanel.setOpaque(false);

        this.setVisible(true);

        mainPanel.addMouseWheelListener(e -> {
            zoomFunction(e);
        });

        MainSource.guiContainer.setRevisionCounter();

    }

    AnalysisGraphPanel() {
        this(100, null);
    }

    @Override
    public void addNotify() {

        super.addNotify();

        timer.addActionListener(this);

        if (!timer.isRunning()) {
            timer.start();
        }

    }

    @Override
    public void removeNotify() {

        timer.removeActionListener(this);

        if (timer.getActionListeners().length == 0) {
            timer.stop();
        }

        super.removeNotify();

    }

    public void paint(Graphics g) {

        super.paint(g);

        g2D = (Graphics2D) g;

        xAxisPanel.setBounds(xPadding, this.getHeight() - yPadding, this.getWidth() - xPadding, yPadding);
        mainPanel.setBounds(xPadding, 0, this.getWidth() - xPadding, this.getHeight() - yPadding);
        yAxisPanel.setBounds(0, 0, xPadding, this.getHeight());

        this.setBorder(BorderFactory.createLineBorder(
                MainSource.guiContainer.getOverlayStatus() ? Color.WHITE : Color.BLACK));

        mainPanel.setBorder(BorderFactory.createLineBorder(
                MainSource.guiContainer.getOverlayStatus() ? Color.WHITE : Color.BLACK));

        mainPanelWidth = mainPanel.getWidth();
        mainPanelHeight = mainPanel.getHeight();

        if (MainSource.guiContainer.getRevisionCounter() != revisionCounter || panelImage == null
                || panelImage.getWidth() != getWidth()
                || panelImage.getHeight() != getHeight()) {

            panelImage = new BufferedImage(this.getWidth(), this.getHeight(), BufferedImage.TYPE_INT_ARGB);
            g2D = panelImage.createGraphics();

            try {
                configureXAxisPanel();
                configureYAxisPanel();
                configureMainPanel();
            } catch (UnsupportedOperationException e) {
                configureMap();
            } finally {
                g2D.dispose();
            }

            revisionCounter = MainSource.guiContainer.getRevisionCounter();

        }

        g.drawImage(panelImage, 0, 0, this);

        p = MouseInfo.getPointerInfo().getLocation();
        screenLocation = mainPanel.getLocationOnScreen();

        scrX = screenLocation.getX();
        scrY = screenLocation.getY();

        cx = p.x - scrX;
        cy = p.y - scrY;

        g2D = (Graphics2D) g.create();
        g2D.translate(mainPanel.getX(), mainPanel.getY());

        pointer();

        g2D.dispose();

    }

    protected void configureMap() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'configureMap'");
    }

    protected void configureMainPanel() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'configureMainPanel'");
    }

    protected void pointer() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'pointer'");
    }

    protected void configureYAxisPanel() {

        splitsAmountY = 10;
        splitOffsetY = mainPanelHeight / splitsAmountY;

        if (MainSource.guiContainer.getOverlayStatus()) {
            g2D.setColor(Color.WHITE);
        } else {
            g2D.setColor(Color.BLACK);
        }

        for (int i = 0; i < splitsAmountY; i++) {
            g2D.drawLine(xPadding, (int) Math.round(mainPanelHeight - splitOffsetY * i), 0,
                    (int) Math.round((mainPanelHeight - splitOffsetY * i)));
        }

    }

    protected void configureXAxisPanel() {

        splitsAmountX = 10;
        splitOffsetX = mainPanelWidth / 10;

        if (MainSource.guiContainer.getOverlayStatus()) {
            g2D.setColor(Color.WHITE);
        } else {
            g2D.setColor(Color.BLACK);
        }
        for (int i = 0; i < splitsAmountX; i++) {
            g2D.drawLine((int) (xPadding + splitOffsetX * i), mainPanelHeight, (int) (xPadding + splitOffsetX * i),
                    mainPanelHeight + yPadding);
        }
        /*
         * 
         * x axis should be constant amongst the variables, however, this gets
         * complicated with which
         * 
         * Similar idea, thought it gets more complicated with overlapping variables.
         * For bar graphs
         * there are two approaches, offset, or, overlap with color change and changing
         * opacity
         * 
         * Histograms are similar
         * 
         * Line graphs can just overlap straight
         * 
         * All graphs however should be somewhat transparent, and should be different
         * colors
         * 
         * something which should be highlighted is differences, for histograms for
         * example, put a number to the differences
         * with line graphs, the area should be calulated between and displayed
         * 
         * Graphs should be able to be zoomed in on changin the text size, or maybe
         * buttons in the areas which allow
         * for a text to show what is the difference.
         * 
         */

    }

    protected int findFrameAtDistance(Lap lap, double distance) {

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

    protected double getRelativeXPercent() {

        return cx / mainPanelWidth;

    }

    protected double getRelativeYPercent() {

        return cy / mainPanelHeight;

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

    @Override
    public void actionPerformed(ActionEvent e) {

        repaint();

    }

}
