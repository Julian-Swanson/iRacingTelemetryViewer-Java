package Main;
import telemetryAnalyzer.*;
import telemetryParser.*;

public class MainSource {
    
    public static IBTContainer ibtContainer;
    public static LapsContainer lapsContainer;
    public static PointerVariableInfo pointerVariableInfo;
    
    public static void main(String[] args) {
        
        new MainFrame();
        ibtContainer = new IBTContainer();
        lapsContainer = new LapsContainer();
        pointerVariableInfo = new PointerVariableInfo();

    }

}
