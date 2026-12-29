package dev.batuhanynr.pulseview.scenarios;

import dev.batuhanynr.pulseview.Mac2DriverFactory;
import dev.batuhanynr.pulseview.PulseViewUi;
import io.appium.java_client.AppiumDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TC201 {

    private AppiumDriver driver;

    @AfterEach
    void closeSession() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void changesI2cSdaToInvalidChannelAfterCapture() {
        driver = Mac2DriverFactory.openPulseView();
        PulseViewUi ui = new PulseViewUi(driver);

        ScenarioSupport.connectDemoDeviceWithEightLogicChannels(ui);
        ui.addProtocolDecoder("Inter-Integrated Circuit");
        ui.clickWindowPoint(ui.findTraceLabelByColor("#00AC17"));
        ui.selectDecoderPopupComboOption(1, "D0");
        ui.selectDecoderPopupComboOption(2, "D7");
        ui.doubleClickRunButton();
    }
}
