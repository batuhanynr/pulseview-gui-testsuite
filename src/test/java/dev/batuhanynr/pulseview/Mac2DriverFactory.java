package dev.batuhanynr.pulseview;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.mac.options.Mac2Options;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import org.openqa.selenium.WebDriverException;

public final class Mac2DriverFactory {

    private static final String DEFAULT_APPIUM_URL = "http://127.0.0.1:4723";
    private static final String DEFAULT_PULSEVIEW_APP =
        "/Applications/PulseView.app";

    private Mac2DriverFactory() {}

    public static AppiumDriver openPulseView() {
        Mac2Options options = new Mac2Options();
        options.setPlatformName("mac");
        options.setAutomationName("mac2");
        options.setCapability("appium:newCommandTimeout", 60);
        options.setCapability("appium:skipAppKill", true);

        String bundleId = setting(
            "pulseview.bundleId",
            "PULSEVIEW_BUNDLE_ID",
            ""
        );
        if (!bundleId.isBlank()) {
            options.setCapability("appium:bundleId", bundleId);
        } else {
            String appPath = setting(
                "pulseview.appPath",
                "PULSEVIEW_APP_PATH",
                DEFAULT_PULSEVIEW_APP
            );
            requireExistingApp(appPath);
            options.setCapability("appium:appPath", appPath);
        }

        try {
            return new AppiumDriver(URI.create(appiumUrl()).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException(
                "Invalid Appium server URL: " + appiumUrl(),
                e
            );
        } catch (WebDriverException e) {
            throw new IllegalStateException(
                "Could not create an Appium Mac2 session. Start Appium with " +
                    "`appium --address 127.0.0.1 --port 4723` and check macOS Accessibility permissions.",
                e
            );
        }
    }

    public static Duration defaultTimeout() {
        return Duration.ofSeconds(
            Long.parseLong(
                setting(
                    "pulseview.timeoutSeconds",
                    "PULSEVIEW_TIMEOUT_SECONDS",
                    "20"
                )
            )
        );
    }

    public static void closePulseView(AppiumDriver driver) {
        try {
            driver.executeScript(
                "macos: terminateApp",
                Map.of("bundleId", pulseViewBundleId())
            );
        } catch (RuntimeException ignored) {
            // quitting the session matters more than failing teardown because the app was already closed.
        }
    }

    private static String pulseViewBundleId() {
        return setting(
            "pulseview.bundleId",
            "PULSEVIEW_BUNDLE_ID",
            "org.sigrok.PulseView"
        );
    }

    private static String appiumUrl() {
        return setting(
            "appium.serverUrl",
            "APPIUM_SERVER_URL",
            DEFAULT_APPIUM_URL
        );
    }

    private static String setting(
        String propertyName,
        String environmentName,
        String defaultValue
    ) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }

        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        return defaultValue;
    }

    private static void requireExistingApp(String appPath) {
        if (!Files.isDirectory(Path.of(appPath))) {
            throw new IllegalStateException(
                "PulseView app was not found at " +
                    appPath +
                    ". Set -Dpulseview.appPath=/path/to/PulseView.app" +
                    " or -Dpulseview.bundleId=<bundle-id>."
            );
        }
    }
}
