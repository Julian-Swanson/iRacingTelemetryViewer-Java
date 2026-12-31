package telemetryParser;

import java.awt.Color;


public class Lap {

    private Object lapNum;
    private double lapTime;
    private Object lapValidity;
    @SuppressWarnings("unused")
    private Object trackTemp;
    @SuppressWarnings("unused")
    private Object airTemp;
    @SuppressWarnings("unused")
    private Object humidity;
    @SuppressWarnings("unused")
    private Object fuel;
    @SuppressWarnings("unused")
    private Object windVelocity;
    @SuppressWarnings("unused")
    private Object windDir;
    @SuppressWarnings("unused")
    private Object precipitation;
    @SuppressWarnings("unused")
    private Object trackWetness;
    private int lapStartFrame;
    private int lapEndFrame;
    private IBTInterface ibtInterface;
    private Color lapColor = Color.BLACK;
    private int lapZoomedStartFrame;
    private int lapZoomedEndFrame;
    private String lapTimeString;
    private double maxDistance;
    private int tickRate;


    public Lap(Object lapNum,
            Object lapValidity,
            Object trackTemp,
            Object airTemp,
            Object humidity,
            Object fuel,
            Object windVelocity,
            Object windDir,
            Object precipitation,
            Object trackWetness,
            Object lapStartFrame, Object lapEndFrame, IBTInterface ibtInterface) {

        this.lapNum = lapNum;
        this.lapValidity = lapValidity;
        this.trackTemp = trackTemp;
        this.airTemp = airTemp;
        this.humidity = humidity;
        this.fuel = fuel;
        this.windVelocity = windVelocity;
        this.windDir = windDir;
        this.precipitation = precipitation;
        this.trackWetness = trackWetness;
        this.lapStartFrame = (int) lapStartFrame;
        this.lapEndFrame = (int) lapEndFrame;
        this.lapZoomedStartFrame = (int) lapStartFrame;
        this.lapZoomedEndFrame = (int) lapEndFrame;

        this.ibtInterface = ibtInterface;
    
        this.tickRate = ibtInterface.getTickRate();

        lapTime = (double) ((int) lapEndFrame - (int) lapStartFrame + 1)/tickRate;

        int lapTimeMinutes = (int) (lapTime/tickRate);
        double lapTimeSeconds = (double) (lapTime%tickRate);

        lapTimeString = String.format("%d:%06.3f", lapTimeMinutes, lapTimeSeconds);

        maxDistance = (float) ibtInterface.getVariableValueAtFrame((int) lapEndFrame, ibtInterface.getIBTVariablesHashMap().get("LapDist"));

    }

    public double getLapTime() {
        return lapTime;
    }

    public String getLapTimeString() {

        return lapTimeString;

    }

    public Object getNum() {
        return lapNum;
    }

    public Object getValid() {
        return lapValidity;
    }

    public void setLapEndFrame(Object lapEndFrame) {
        this.lapEndFrame = (int) lapEndFrame;
    }

    public int getLapStartFrame() {
        return (int) lapStartFrame;
    }

    public int getLapEndFrame() {
        return (int) lapEndFrame;
    }

    public int getLapZoomedStartFrame() {
        return lapZoomedStartFrame;
    }

    public int getLapZoomedEndFrame() {
        return lapZoomedEndFrame;
    }

    public void setLapZoomedStartFrame(int i) {

        if (i >= lapStartFrame) {
            lapZoomedStartFrame = i;        
        } else {
            lapZoomedStartFrame = lapStartFrame;
        }

    }

    public void setLapZoomedEndFrame(int i) {
        
        if (i <= lapEndFrame) {
            lapZoomedEndFrame = i;        
        } else {
            lapZoomedEndFrame = lapEndFrame;
        }

    }

    public int getTotalFrames() {
        return (int) lapEndFrame - (int) lapStartFrame + 1;
    }

    public IBTInterface getIbtInterface() {
        return ibtInterface;
    }

    public Color getColor() {

        return lapColor;

    }

    public void setColor(Color lapColor) {

        this.lapColor = lapColor;

    }

    public boolean isReferenceLap() {
        return false;
    }

    public double getMaxDistance() {
        return maxDistance;
    }

    public int getTickRate() {
        return tickRate;
    }

}
