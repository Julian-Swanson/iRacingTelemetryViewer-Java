
package telemetryAnalyzer;

import javax.swing.*;

import Main.MainSource;
import telemetryParser.IBTVariable;
import java.awt.*;
import java.util.ArrayList;

public class VariablesFrame extends JFrame {

    public VariablesFrame() {

        this.setSize(300, 600);
        this.setTitle("Variables");
        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setSize(300, 600);
        mainPanel.setLayout(new GridLayout(0, 1));

        if (MainSource.lapsContainer.getCommonVariables() != null) {
            int variableListSize = MainSource.lapsContainer.getVariablesSize();
            ArrayList<IBTVariable> variableList = MainSource.lapsContainer.getCommonVariables();
            for (int i = 0; i < variableListSize; i++) {

                int variableIndex = i;
                IBTVariable variable = variableList.get(i);

                mainPanel.add(new JButton(
                        String.format("%s", variableList.get(variableIndex).getName())) {
                    {
                        addActionListener(e -> {
                            if (MainSource.guiContainer.getOverlayStatus()) {
                                new Overlay(variable);
                            } else {
                                new AnalysisGraphFrame(variable);
                            }
                        });
                    }
                });
            }
        }

        JScrollPane scrollPane = new JScrollPane(mainPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);

        this.add(scrollPane);
        this.setLocationRelativeTo(null);
        this.setVisible(true);

    }

}
