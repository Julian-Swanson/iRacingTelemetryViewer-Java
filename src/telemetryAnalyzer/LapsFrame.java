package telemetryAnalyzer;

import javax.swing.*;

import Main.MainSource;
import telemetryParser.Lap;
import java.awt.*;
import java.io.File;

public class LapsFrame extends JFrame {

    private File file = null;
    JPanel mainPanel;

    LapsFrame() {

        this.setSize(300, 300);
        this.setTitle("Laps");
        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        mainPanel = new JPanel();
        mainPanel.setSize(300, 300);
        mainPanel.setLayout(new GridLayout(0, 1));

        JScrollPane scrollPane = new JScrollPane(mainPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);

        createButtons();

        this.add(scrollPane);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

    }

    private void createButtons() {

        for (int i = 0; i < MainSource.ibtContainer.getIBTFiles().size(); i++) {
            int fileNumber = i;

            mainPanel.add(new JCheckBox(String.format("%s", MainSource.ibtContainer.getIBTFile(i).getPath())) {
                {
                    this.setSize(mainPanel.getWidth(), 40);

                    addActionListener(e -> {

                        if (!this.isSelected()) {
                            mainPanel.removeAll();
                            createButtons();
                            mainPanel.revalidate();
                            mainPanel.repaint();
                            return;
                        }

                        mainPanel.updateUI();

                        file = MainSource.ibtContainer.getIBTFile(fileNumber);
                        for (int j = 0; j < MainSource.ibtContainer.getIBTInterface(file).getLaps().size(); j++) {
                            Lap currentLapSelected = MainSource.ibtContainer.getIBTInterface(file).getLaps().get(j);

                            boolean selected;
                            if (MainSource.lapsContainer.getLaps().contains(currentLapSelected)) {
                                selected = true;
                            } else {
                                selected = false;
                            }

                            mainPanel.add(
                                    new JCheckBox(String.format(
                                            "Lap: %s Time: %s Valid: %s Lap Start Frame: %s Lap End Frame: %s",
                                            currentLapSelected.getNum(),
                                            currentLapSelected.getLapTimeString(), currentLapSelected.getValid(),
                                            currentLapSelected.getLapStartFrame(),
                                            currentLapSelected.getLapEndFrame())) {
                                        {
                                            setSelected(selected);

                                            addActionListener(e -> {

                                                if (isSelected()) {
                                                    if (true != MainSource.lapsContainer.getLaps()
                                                            .contains(currentLapSelected)) {
                                                        MainSource.lapsContainer.addLap(currentLapSelected);
                                                    }
                                                } else {
                                                    MainSource.lapsContainer.removeLap(currentLapSelected);
                                                }
                                                MainSource.guiContainer.setRevisionCounter();
                                            });
                                        }
                                    });
                        }
                    });
                }
            });
        }

    }

}
