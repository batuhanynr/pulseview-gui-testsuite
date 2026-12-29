package dev.batuhanynr.pulseview.scenarios;

import dev.batuhanynr.pulseview.Mac2DriverFactory;
import dev.batuhanynr.pulseview.PulseViewUi;
import io.appium.java_client.AppiumDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TC401 {

    private AppiumDriver driver;

    @AfterEach
    void closeSession() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void capturesSelectedThreeDigitalChannels() {
        driver = Mac2DriverFactory.openPulseView();
        PulseViewUi ui = new PulseViewUi(driver);

        ui.waitForMainWindow();
        ui.zoomMainWindow();
        ui.createNewSession();
        ui.selectDemoDeviceFromDeviceMenu();
        ui.assertDemoDeviceConnected();

        ui.disableChannelGroup("Analog");
        ui.disableChannelGroup("Logic");
        ui.enableAnalogChannel("D1");
        ui.enableAnalogChannel("D3");
        ui.enableAnalogChannel("D5");
        ui.selectLogicPattern("random");
        ui.assertConfigureChannelVisible("D1");
        ui.assertConfigureChannelVisible("D3");
        ui.assertConfigureChannelVisible("D5");
        ui.closeConfigureChannelsPopup();

        ui.selectSampleLimit("100  samples");
        ui.selectSampleRate("50 Hz");
        ui.startCapture();
        ui.waitForRunButton();
    }
}
