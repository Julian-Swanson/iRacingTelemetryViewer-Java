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

    public LapSettingsFrame() {

        ArrayList<Lap> laps = MainSource.lapsContainer.getLaps();

        this.setSize(700, 700);
        this.setTitle("Laps");
        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setSize(700, 700);
        mainPanel.setLayout(new GridLayout(0, 1));

        for (Lap lap : laps) {

            System.out.println("got here");

            JButton button = new JButton("Color");
            JPanel colorPreview = new JPanel();

            button.addActionListener(e -> {
                Color chosenColor = JColorChooser.showDialog(mainPanel, "Choose a Color", colorPreview.getBackground());

                lap.setColor(chosenColor);

                if (chosenColor != null) {
                    colorPreview.setBackground(lap.getColor());
                }
                
            });

            colorPreview.setBackground(lap.getColor());

            mainPanel.add(button);
            mainPanel.add(colorPreview);
        }
        
        this.add(mainPanel);
        this.setVisible(true);

    }

}
