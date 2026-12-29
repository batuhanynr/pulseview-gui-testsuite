package dev.batuhanynr.pulseview.scenarios;

import dev.batuhanynr.pulseview.Mac2DriverFactory;
import dev.batuhanynr.pulseview.PulseViewUi;
import io.appium.java_client.AppiumDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TC402 {

    private AppiumDriver driver;

    @AfterEach
    void closeSession() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void addsUartDecoderAndMapsRxChannel() {
        driver = Mac2DriverFactory.openPulseView();
        PulseViewUi ui = new PulseViewUi(driver);

        ScenarioSupport.connectDemoDeviceWithEightLogicChannels(ui);
        ui.addProtocolDecoder("UART");
        ui.clickWindowPoint(ui.findTraceLabelByColor("#00AC17"));
        ui.selectDecoderPopupComboOption(1, "D0");

        ui.selectSampleLimit("1 M samples");
        ui.selectSampleRate("50 Hz");
        ui.startCapture();
    }
}
