package dev.batuhanynr.pulseview.scenarios;

import dev.batuhanynr.pulseview.PulseViewUi;
import java.time.Duration;

final class ScenarioSupport {

    private ScenarioSupport() {}

    static void connectDemoDeviceWithEightLogicChannels(PulseViewUi ui) {
        ui.log("wait main PulseView window");
        ui.waitForMainWindow();
        ui.zoomMainWindow();
        ui.pause(Duration.ofMillis(250));

        ui.createNewSession();
        ui.pause(Duration.ofMillis(250));

        ui.selectDemoDeviceFromDeviceMenu();
        ui.assertDemoDeviceConnected();
        ui.pause(Duration.ofMillis(250));

        ui.disableChannelGroup("Analog");
        ui.pause(Duration.ofMillis(250));
        ui.enableChannelGroup("Logic");

        for (int i = 0; i <= 7; i++) {
            ui.assertConfigureChannelVisible("D" + i);
        }
        ui.closeConfigureChannelsPopup();
    }
}
