package dev.batuhanynr.pulseview.scenarios;

import dev.batuhanynr.pulseview.Mac2DriverFactory;
import dev.batuhanynr.pulseview.PulseViewUi;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TC102 {

    private AppiumDriver driver;

    @AfterEach
    void closeSession() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void logicPatternCanBeChangedBetweenCaptures() {
        driver = Mac2DriverFactory.openPulseView();
        PulseViewUi ui = new PulseViewUi(driver);

        ScenarioSupport.connectDemoDeviceWithEightLogicChannels(ui);

        ui.selectSampleLimit("1 M samples");
        ui.selectSampleRate("100 kHz");
        ui.startCapture();
        ui.pause(Duration.ofSeconds(3));
        ui.assertConfigureChannelsDisabled();
        ui.stopCapture();

        ui.selectLogicPattern("incremental");
        ui.closeConfigureChannelsPopup();

        ui.startCapture();
        ui.pause(Duration.ofSeconds(11));
        ui.waitForRunButton();
    }
}
