package telemetryAnalyzer;

import java.awt.Window;

import javax.swing.*;

import Main.MainSource;

public class ButtonPanel extends JPanel {

    public ButtonPanel() {

        this.setSize(500, 500);

        JButton selectIBTFiles = new JButton("Select IBT Files");
        selectIBTFiles.addActionListener(e -> {
            new FileSelectorFrame();
        });

        JButton selectLaps = new JButton("Select Laps");
        selectLaps.addActionListener(e -> selectLapsButtonPressed());

        JButton selectVariables = new JButton("Select Variables");
        selectVariables.addActionListener(e -> selectVariablesButtonPressed());

        JButton lapSettings = new JButton("Lap Settings");
        lapSettings.addActionListener(e -> selectLapSettings());

        JButton overlaySettings = new JButton("Overlay Settings");
        overlaySettings.addActionListener(e -> overlaySettings());

        this.add(selectIBTFiles);
        this.add(selectLaps);
        this.add(selectVariables);
        this.add(lapSettings);
        this.add(overlaySettings);

    }

    private void overlaySettings() {

        MainSource.guiContainer.setOverlayStatus();
        MainSource.guiContainer.setRevisionCounter();

        for (Window window : Window.getWindows()) {
            if (window instanceof AnalysisGraphFrame) {
                ((AnalysisGraphFrame)window).OverlayMode();
            }
        }

    }

    private void selectLapSettings() {
        new LapSettingsFrame();
    }

    private void selectLapsButtonPressed() {
        new LapsFrame();
    }

    private void selectVariablesButtonPressed() {
        new VariablesFrame();
    }

}
