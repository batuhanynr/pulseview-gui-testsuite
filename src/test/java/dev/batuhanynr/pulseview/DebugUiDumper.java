package dev.batuhanynr.pulseview;

import io.appium.java_client.AppiumDriver;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DebugUiDumper {

    private final AppiumDriver driver;

    public DebugUiDumper(AppiumDriver driver) {
        this.driver = driver;
    }

    public void dumpAccessibilitySource(String fileName) {
        Path output = Path.of("target", "accessibility", fileName);
        try {
            Files.createDirectories(output.getParent());
            Files.writeString(output, driver.getPageSource());
        } catch (IOException e) {
            throw new IllegalStateException(
                "Could not write accessibility source: " + output,
                e
            );
        }
        System.out.println("[debug] dump accessibility source: " + output);
    }
}
