package telemetryAnalyzer;

import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import Main.MainSource;
import telemetryParser.Lap;

public class LapSettingsFrame extends JFrame {

    ArrayList<Lap> laps = new ArrayList<>();
    JPanel mainPanel;

    public LapSettingsFrame() {

        laps = MainSource.lapsContainer.getLaps();

        this.setSize(300, 300);
        this.setTitle("Laps");
        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        mainPanel = new JPanel();
        mainPanel.setSize(700, 700);
        mainPanel.setLayout(new GridLayout(0, 1));

        refreshPanel();

    }

    public void createButtons() {

        for (Lap lap : laps) {

            JButton colorButton = new JButton(lap.getLapTimeString());
            JPanel colorPreview = new JPanel();
            JButton referenceButton = new JButton("Set Reference Lap");

            colorButton.addActionListener(e -> {
                Color chosenColor = JColorChooser.showDialog(mainPanel, "Choose a Color", colorPreview.getBackground());

                lap.setColor(chosenColor);

                refreshPanel();

            });

            colorPreview.setBackground(lap.getColor());

            referenceButton.addActionListener(e -> {
                MainSource.lapsContainer.setReferenceLap(lap);
                refreshPanel();
            });

            referenceButton.setBackground(lap == MainSource.lapsContainer.getReferenceLap() ? lap.getColor() : Color.WHITE);

            mainPanel.add(colorButton);
            mainPanel.add(colorPreview);
            mainPanel.add(referenceButton);
        }

        this.add(mainPanel);
        this.setVisible(true);

    }

    public void refreshPanel() {

        mainPanel.removeAll();

        createButtons();

        mainPanel.revalidate();
        mainPanel.repaint();

        MainSource.guiContainer.setRevisionCounter();

    }

}