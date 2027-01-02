package GripFinder;

public class FrameNode {

    // Things that affect grip level

    private double trackTemp;
    private double trackUsage;
    private double trackWetness;
    private double windVelocity;
    private double windDirection;
    private double airTemp;
    private double humidity;
    private double airDensity;
    private double airPressure;
    private double rfTempL;
    private double rfTempM;
    private double rfTempR;
    private double lfTempL;
    private double lfTempM;
    private double lfTempR;
    private double rrTempL;
    private double rrTempM;
    private double rrTempR;
    private double lrTempL;
    private double lrTempM;
    private double lrTempR;
    private double rfTempCL;
    private double rfTempCM;
    private double rfTempCR;
    private double lfTempCL;
    private double lfTempCM;
    private double lfTempCR;
    private double rrTempCL;
    private double rrTempCM;
    private double rrTempCR;
    private double lrTempCL;
    private double lrTempCM;
    private double lrTempCR;
    private double rfPressure;
    private double lfPressure;
    private double rrPressure;
    private double lrPressure;
    private double rfOdometer;
    private double lfOdometer;
    private double rrOdometer;
    private double lrOdometer;
    private double fuelLevel;
    private double speed;
    private double vertAccel;

    // Things that change grip across car

    // Rear/all tire usage
    private double brakingPercent;
    // Rear tire usage
    private double throttlePercent;
    // Front tire usage
    private double steeringAngle;

    // Ways to measure grip/impact

    private double longAccel;
    private double latAccel;
    private double yaw;
    private double forceFeedbackOutput;

    FrameNode(double trackTemp, double trackUsage, double trackWetness,
            double windVelocity, double windDirection,
            double airTemp, double humidity, double airDensity, double airPressure,
            double rfTempL, double rfTempM, double rfTempR,
            double lfTempL, double lfTempM, double lfTempR,
            double rrTempL, double rrTempM, double rrTempR,
            double lrTempL, double lrTempM, double lrTempR,
            double rfTempCL, double rfTempCM, double rfTempCR,
            double lfTempCL, double lfTempCM, double lfTempCR,
            double rrTempCL, double rrTempCM, double rrTempCR,
            double lrTempCL, double lrTempCM, double lrTempCR,
            double rfPressure, double lfPressure, double rrPressure, double lrPressure,
            double fuelLevel, double speed) {

        this.trackTemp = trackTemp;
        this.trackUsage = trackUsage;
        this.trackWetness = trackWetness;
        this.windVelocity = windVelocity;
        this.windDirection = windDirection;
        this.airTemp = airTemp;
        this.humidity = humidity;
        this.airDensity = airDensity;
        this.airPressure = airPressure;

        this.rfTempL = rfTempL;
        this.rfTempM = rfTempM;
        this.rfTempR = rfTempR;
        this.lfTempL = lfTempL;
        this.lfTempM = lfTempM;
        this.lfTempR = lfTempR;
        this.rrTempL = rrTempL;
        this.rrTempM = rrTempM;
        this.rrTempR = rrTempR;
        this.lrTempL = lrTempL;
        this.lrTempM = lrTempM;
        this.lrTempR = lrTempR;

        this.rfTempCL = rfTempCL;
        this.rfTempCM = rfTempCM;
        this.rfTempCR = rfTempCR;
        this.lfTempCL = lfTempCL;
        this.lfTempCM = lfTempCM;
        this.lfTempCR = lfTempCR;
        this.rrTempCL = rrTempCL;
        this.rrTempCM = rrTempCM;
        this.rrTempCR = rrTempCR;
        this.lrTempCL = lrTempCL;
        this.lrTempCM = lrTempCM;
        this.lrTempCR = lrTempCR;

    }

    public double getAirDensity() {
        return airDensity;
    }

    public double getAirPressure() {
        return airPressure;
    }

    public double getAirTemp() {
        return airTemp;
    }

    public double getBrakingPercent() {
        return brakingPercent;
    }

    public double getForceFeedbackOutput() {
        return forceFeedbackOutput;
    }

    public double getFuelLevel() {
        return fuelLevel;
    }

    public double getHumidity() {
        return humidity;
    }

    public double getLatAccel() {
        return latAccel;
    }

    public double getLfOdometer() {
        return lfOdometer;
    }

    public double getLfPressure() {
        return lfPressure;
    }

    public double getLfTempCL() {
        return lfTempCL;
    }

    public double getLfTempCM() {
        return lfTempCM;
    }

    public double getLfTempCR() {
        return lfTempCR;
    }

    public double getLfTempL() {
        return lfTempL;
    }

    public double getLfTempM() {
        return lfTempM;
    }

    public double getLfTempR() {
        return lfTempR;
    }

    public double getLongAccel() {
        return longAccel;
    }

    public double getLrOdometer() {
        return lrOdometer;
    }

    public double getLrPressure() {
        return lrPressure;
    }

    public double getLrTempCL() {
        return lrTempCL;
    }

    public double getLrTempCM() {
        return lrTempCM;
    }

    public double getLrTempCR() {
        return lrTempCR;
    }

    public double getLrTempL() {
        return lrTempL;
    }

    public double getLrTempM() {
        return lrTempM;
    }

    public double getLrTempR() {
        return lrTempR;
    }

    public double getRfOdometer() {
        return rfOdometer;
    }

    public double getRfPressure() {
        return rfPressure;
    }

    public double getRfTempCL() {
        return rfTempCL;
    }

    public double getRfTempCM() {
        return rfTempCM;
    }

    public double getRfTempCR() {
        return rfTempCR;
    }

    public double getRfTempL() {
        return rfTempL;
    }

    public double getRfTempM() {
        return rfTempM;
    }

    public double getRfTempR() {
        return rfTempR;
    }

    public double getRrOdometer() {
        return rrOdometer;
    }

    public double getRrPressure() {
        return rrPressure;
    }

    public double getRrTempCL() {
        return rrTempCL;
    }

    public double getRrTempCM() {
        return rrTempCM;
    }

    public double getRrTempCR() {
        return rrTempCR;
    }

    public double getRrTempL() {
        return rrTempL;
    }

    public double getRrTempM() {
        return rrTempM;
    }

    public double getRrTempR() {
        return rrTempR;
    }

    public double getSpeed() {
        return speed;
    }

    public double getSteeringAngle() {
        return steeringAngle;
    }

    public double getThrottlePercent() {
        return throttlePercent;
    }

    public double getTrackTemp() {
        return trackTemp;
    }

    public double getTrackUsage() {
        return trackUsage;
    }

    public double getTrackWetness() {
        return trackWetness;
    }

    public double getVertAccel() {
        return vertAccel;
    }

    public double getWindDirection() {
        return windDirection;
    }

    public double getWindVelocity() {
        return windVelocity;
    }

    public double getYaw() {
        return yaw;
    }

}
