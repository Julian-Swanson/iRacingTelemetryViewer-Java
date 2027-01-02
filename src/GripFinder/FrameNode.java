package GripFinder;

public class FrameNode {

    double trackTemp;
    double trackUsage;
    double trackWetness;
    double windVelocity;
    double windDirection;
    double airTemp;
    double humidity;
    double airDensity;
    double airPressure;
    double rfTempL;
    double rfTempM;
    double rfTempR;
    double lfTempL;
    double lfTempM;
    double lfTempR;
    double rrTempL;
    double rrTempM;
    double rrTempR;
    double lrTempL;
    double lrTempM;
    double lrTempR;
    double rfTempCL;
    double rfTempCM;
    double rfTempCR;
    double lfTempCL;
    double lfTempCM;
    double lfTempCR;
    double rrTempCL;
    double rrTempCM;
    double rrTempCR;
    double lrTempCL;
    double lrTempCM;
    double lrTempCR;
    double rfPressure;
    double lfPressure;
    double rrPressure;
    double lrPressure;
    double fuelLevel;
    double speed;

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

        this.rfPressure = rfPressure;
        this.lfPressure = lfPressure;
        this.rrPressure = rrPressure;
        this.lrPressure = lrPressure;
        this.fuelLevel = fuelLevel;
        this.speed = speed;
    }
}
