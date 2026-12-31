package telemetryParser;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Random;

public class LapsContainer {

    private ArrayList<Lap> lapsArray;
    private ArrayList<IBTVariable> commonVariables;
    private Lap referenceLap;

    public LapsContainer() {
        lapsArray = new ArrayList<>();
        commonVariables = new ArrayList<>();
    }

    public void addLap(Lap lap) {
        
        Random rand = new Random();

        int r = (int) rand.nextInt(256);
        int g = (int) rand.nextInt(256);
        int b = (int) rand.nextInt(256);

        lap.setColor(new Color(r, g, b));
        lapsArray.add(lap);
        findCommonVariables();
    }

    public void removeLap(Lap lap) {
        lapsArray.remove(lap);
        findCommonVariables();
    }

    public ArrayList<Lap> getLaps() {
        return lapsArray;
    }


    public int getVariablesSize() {
        return commonVariables.size();
    }

    public ArrayList<IBTVariable> getCommonVariables() {
        return commonVariables;
    }

    private void findCommonVariables() {

        commonVariables.clear();

        if (lapsArray.isEmpty()) {
            return;
        }

        for (IBTVariable variable : lapsArray.get(0).getIbtInterface().getIbtVariablesArrayList()) {
            
            boolean common = true;

            for (Lap lap : lapsArray) {
                if (!lap.getIbtInterface().getIBTVariablesHashMap().containsKey(variable.getName())) {
                    common = false;
                    break;
                }
            }

            if (common) {
                commonVariables.add(variable);
            }

        }
        
    }

    public Lap getReferenceLap() {
        return referenceLap;
    }

    public void setReferenceLap(Lap lap) {
        referenceLap = lap;
    }

}
