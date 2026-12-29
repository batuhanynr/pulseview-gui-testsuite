package dev.batuhanynr.pulseview;

import io.appium.java_client.AppiumDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PulseViewLaunchTest {
    private AppiumDriver driver;

    @AfterEach
    void closeSession() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void opensPulseViewMainWindow() {
        driver = Mac2DriverFactory.openPulseView();

        new WebDriverWait(driver, Mac2DriverFactory.defaultTimeout())
                .until(session -> !session.getPageSource().isBlank());

        assertNotNull(driver.getSessionId(), "Appium session should be created.");
        assertFalse(driver.getPageSource().isBlank(), "PulseView should expose a macOS accessibility tree.");
    }
}
