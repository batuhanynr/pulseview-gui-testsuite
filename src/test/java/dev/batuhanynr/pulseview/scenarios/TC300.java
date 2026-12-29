package dev.batuhanynr.pulseview.scenarios;

import dev.batuhanynr.pulseview.Mac2DriverFactory;
import dev.batuhanynr.pulseview.PulseViewUi;
import io.appium.java_client.AppiumDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TC300 {

    private AppiumDriver driver;

    @AfterEach
    void closeSession() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void preparesAnalogSquareWaveAndShowsCursors() {
        driver = Mac2DriverFactory.openPulseView();
        PulseViewUi ui = new PulseViewUi(driver);

        ui.waitForMainWindow();
        ui.zoomMainWindow();
        ui.createNewSession();
        ui.selectDemoDeviceFromDeviceMenu();
        ui.assertDemoDeviceConnected();

        ui.disableChannelGroup("Logic");
        ui.disableChannelGroup("Analog");
        ui.enableAnalogChannel("A0");
        ui.selectAnalogPattern("square");
        ui.closeConfigureChannelsPopup();

        ui.selectSampleLimit("100  samples");
        ui.selectSampleRate("50 Hz");
        ui.startCapture();
        ui.waitForRunButton();

        ui.placeCursorsOnAdjacentAnalogRisingEdges();
    }
}
