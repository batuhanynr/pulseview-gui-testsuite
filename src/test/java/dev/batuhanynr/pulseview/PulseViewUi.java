package dev.batuhanynr.pulseview;

import static dev.batuhanynr.pulseview.PulseViewLocators.addProtocolDecoderButton;
import static dev.batuhanynr.pulseview.PulseViewLocators.allElements;
import static dev.batuhanynr.pulseview.PulseViewLocators.channelsPopupButtonsByText;
import static dev.batuhanynr.pulseview.PulseViewLocators.channelsPopupClickableByText;
import static dev.batuhanynr.pulseview.PulseViewLocators.channelsPopupStaticTextByText;
import static dev.batuhanynr.pulseview.PulseViewLocators.channelsPopupStaticTextStartingWith;
import static dev.batuhanynr.pulseview.PulseViewLocators.connectToDeviceMenuButton;
import static dev.batuhanynr.pulseview.PulseViewLocators.decoderSearchField;
import static dev.batuhanynr.pulseview.PulseViewLocators.exactText;
import static dev.batuhanynr.pulseview.PulseViewLocators.exactTextPredicate;
import static dev.batuhanynr.pulseview.PulseViewLocators.mainWindow;
import static dev.batuhanynr.pulseview.PulseViewLocators.sampleLimitComboBox;
import static dev.batuhanynr.pulseview.PulseViewLocators.sampleRateComboBox;
import static dev.batuhanynr.pulseview.PulseViewLocators.traceGrowArea;
import static dev.batuhanynr.pulseview.PulseViewLocators.traceSplitGroup;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.appium.java_client.AppiumDriver;
import java.io.File;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.opencv.core.Mat;
import org.opencv.core.Rect;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class PulseViewUi {

    private final AppiumDriver driver;
    private final WebDriverWait wait;

    public PulseViewUi(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
            driver,
            Mac2DriverFactory.defaultTimeout()
        );
    }

    public void zoomMainWindow() {
        WebElement window = wait.until(
            ExpectedConditions.presenceOfElementLocated(mainWindow())
        );
        Rectangle rect = window.getRect();
        driver.executeScript(
            "macos: doubleClick",
            Map.of(
                "elementId",
                ((RemoteWebElement) window).getId(),
                "x",
                Math.max(1, rect.getWidth() / 2),
                "y",
                12
            )
        );
    }

    public void waitForMainWindow() {
        wait.until(
            session ->
                sourceContains("Session 1 - PulseView") ||
                sourceContains("PulseView")
        );
    }

    public void pause(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                "Interrupted while waiting for UI observation.",
                e
            );
        }
    }

    public void log(String message) {
        System.out.println("[TC100] " + message);
    }

    public void createNewSession() {
        log("click: Create New Session");
        WebElement newSession = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                exactText("Create New Session")
            )
        );
        macosClick(newSession);
        log("wait new session window/source");
        wait.until(session -> sourceContains("Session"));
    }

    public void selectDemoDeviceFromDeviceMenu() {
        log("click device menu: label='Connect to Device'");
        WebElement deviceMenu = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                connectToDeviceMenuButton()
            )
        );
        macosClickRightEdge(deviceMenu);

        log("wait menu item: Demo device");
        wait.until(session -> sourceContains("Demo device"));

        log("key: ArrowDown");
        new Actions(driver).sendKeys(Keys.ARROW_DOWN).perform();
        pause(Duration.ofSeconds(1));

        log("key: ArrowDown");
        new Actions(driver).sendKeys(Keys.ARROW_DOWN).perform();
        pause(Duration.ofSeconds(1));

        log("key: Enter");
        new Actions(driver).sendKeys(Keys.ENTER).perform();

        log("wait selected device visible: Demo device");
        wait.until(session -> sourceContains("Demo device"));
    }

    public void disableChannelGroup(String groupName) {
        clickConfigureChannelsPopupRowButton("Disable", groupName);
    }

    public void enableChannelGroup(String groupName) {
        clickConfigureChannelsPopupRowButton("Enable", groupName);
    }

    public void enableAnalogChannel(String channelName) {
        clickConfigureChannelsPopupChannel(channelName);
    }

    public void selectAnalogPattern(String optionText) {
        openConfigureChannelsPopupIfNeeded();
        log("select analog pattern: " + optionText);
        selectPatternOption(patternRowInAnalogChannel("A0"), optionText);
    }

    public void selectLogicPattern(String optionText) {
        openConfigureChannelsPopupIfNeeded();
        log("select logic pattern: " + optionText);
        selectPatternOption(patternRowInGroup("Logic", "Analog"), optionText);
    }

    private WebElement patternRowInGroup(
        String groupName,
        String nextGroupName
    ) {
        int groupY = groupHeader(groupName).getRect().getY();
        int nextGroupY = nextGroupName == null
            ? Integer.MAX_VALUE
            : groupHeader(nextGroupName).getRect().getY();
        return patternRows()
            .stream()
            .filter(row -> {
                int y = row.getRect().getY();
                return y > groupY && y < nextGroupY;
            })
            .findFirst()
            .orElseThrow(() ->
                new NoSuchElementException(
                    "No Pattern row found in " + groupName + " group."
                )
            );
    }

    private WebElement patternRowInAnalogChannel(String channelName) {
        int channelY = groupHeader(channelName).getRect().getY();
        int nextChannelY = nextAnalogChannelY(channelName);
        return patternRows()
            .stream()
            .filter(row -> {
                int y = row.getRect().getY();
                return y > channelY && y < nextChannelY;
            })
            .findFirst()
            .orElseThrow(() ->
                new NoSuchElementException(
                    "No Pattern row found for analog channel " +
                    channelName +
                    "."
                )
            );
    }

    private int nextAnalogChannelY(String channelName) {
        int index = Integer.parseInt(channelName.substring(1));
        String nextChannelName = "A" + (index + 1);
        return driver
            .findElements(channelsPopupStaticTextStartingWith(nextChannelName))
            .stream()
            .mapToInt(row -> row.getRect().getY())
            .min()
            .orElse(Integer.MAX_VALUE);
    }

    private WebElement groupHeader(String groupName) {
        return driver
            .findElements(channelsPopupStaticTextStartingWith(groupName))
            .stream()
            .min(Comparator.comparingInt(row -> row.getRect().getY()))
            .orElseThrow(() ->
                new NoSuchElementException(
                    "No " + groupName + " group found in Configure Channels popup."
                )
            );
    }

    private List<WebElement> patternRows() {
        return driver.findElements(channelsPopupStaticTextByText("Pattern"));
    }

    private void selectPatternOption(WebElement patternRow, String optionText) {
        List<WebElement> comboBoxes = driver.findElements(
            By.xpath("//XCUIElementTypeComboBox")
        );
        WebElement comboBox = nearestOnSameRow(
            patternRow,
            comboBoxes,
            "combo box"
        );
        if (optionText.equals(comboBox.getAttribute("title"))) {
            return;
        }

        String comboBoxXpath =
            "(//XCUIElementTypeComboBox)[" +
            oneBasedElementIndex(comboBoxes, comboBox) +
            "]";
        macosClickRightEdge(comboBox);
        String optionXpath =
            "(" +
            comboBoxXpath +
            "//XCUIElementTypeStaticText[" +
            exactTextPredicate(optionText) +
            "])[1]";
        WebElement option = wait.until(
            ExpectedConditions.presenceOfElementLocated(By.xpath(optionXpath))
        );
        macosClick(option);
        wait.until(session -> {
            WebElement updated = driver.findElement(By.xpath(comboBoxXpath));
            return optionText.equals(updated.getAttribute("title"));
        });
    }

    private int oneBasedElementIndex(
        List<WebElement> elements,
        WebElement target
    ) {
        String targetId = ((RemoteWebElement) target).getId();
        for (int index = 0; index < elements.size(); index++) {
            if (
                targetId.equals(((RemoteWebElement) elements.get(index)).getId())
            ) {
                return index + 1;
            }
        }
        throw new NoSuchElementException("Target element not found in list.");
    }

    public void selectSampleLimit(String sampleLimit) {
        selectToolbarComboOption(sampleLimitComboBox(), sampleLimit);
    }

    public void selectSampleRate(String sampleRate) {
        selectToolbarComboOption(sampleRateComboBox(), sampleRate);
    }

    public void startCapture() {
        log("click button: Run");
        WebElement run = wait.until(
            ExpectedConditions.presenceOfElementLocated(exactText("Run"))
        );
        macosClick(run);
    }

    public void stopCapture() {
        log("click button: Stop");
        WebElement stop = wait.until(session -> {
            List<WebElement> stopButtons = driver.findElements(
                exactText("Stop")
            );
            if (!stopButtons.isEmpty()) {
                return stopButtons.get(0);
            }
            List<WebElement> runButtons = driver.findElements(exactText("Run"));
            return runButtons.isEmpty() ? null : runButtons.get(0);
        });
        macosClick(stop);
        waitForRunButton();
    }

    public void doubleClickRunButton() {
        log("double click button: Run");
        WebElement run = wait.until(
            ExpectedConditions.presenceOfElementLocated(exactText("Run"))
        );
        macosDoubleClick(run);
    }

    public void placeCursorsOnAdjacentAnalogRisingEdges() {
        WebElement window = wait.until(
            ExpectedConditions.presenceOfElementLocated(mainWindow())
        );
        File screenshot = window.getScreenshotAs(OutputType.FILE);
        Mat windowImage = PulseViewVision.readImage(
            screenshot,
            "Could not read window screenshot for edge detection."
        );

        PulseViewVision.saveDebugImage("wavelength-window.png", windowImage);

        Rect viewport = traceViewportRect(window, windowImage);
        List<Point> cursors = PulseViewVision.findAdjacentAnalogRisingEdges(
            windowImage,
            viewport,
            window.getRect()
        );
        log(
            "rising edge 1: x=" +
                cursors.get(0).getX() +
                " y=" +
                cursors.get(0).getY()
        );
        log(
            "rising edge 2: x=" +
                cursors.get(1).getX() +
                " y=" +
                cursors.get(1).getY()
        );

        placeCursorAt("1", cursors.get(0), window);
        placeCursorAt("2", cursors.get(1), window);
    }

    public void addProtocolDecoder(String searchText) {
        log("click button: Add protocol decoder");
        WebElement addDecoder = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                addProtocolDecoderButton()
            )
        );
        macosClick(addDecoder);

        log("wait decoder selector");
        wait.until(session ->
            sourceContains("Select a decoder to see its description here.")
        );

        log("search decoder: " + searchText);
        WebElement search = wait.until(
            ExpectedConditions.presenceOfElementLocated(decoderSearchField())
        );
        macosClick(search);
        new Actions(driver)
            .keyDown(Keys.COMMAND)
            .sendKeys("a")
            .keyUp(Keys.COMMAND)
            .sendKeys(searchText)
            .perform();

        log("key: Enter selected decoder");
        new Actions(driver).sendKeys(Keys.ENTER).perform();

        pause(Duration.ofMillis(500));
    }

    public Point findTraceLabelByColor(String hexColor) {
        WebElement window = wait.until(
            ExpectedConditions.presenceOfElementLocated(mainWindow())
        );
        File screenshot = window.getScreenshotAs(OutputType.FILE);
        Mat image = PulseViewVision.readImage(
            screenshot,
            "Could not read window screenshot for visual click."
        );

        PulseViewVision.saveDebugImage("decoder-window.png", image);
        Point target = PulseViewVision.findTraceLabelByColor(
            image,
            window.getRect(),
            hexColor
        );
        log(
            "visual trace label: color=" +
                hexColor +
                " x=" +
                target.getX() +
                " y=" +
                target.getY()
        );
        return target;
    }

    public void clickWindowPoint(Point point) {
        WebElement window = wait.until(
            ExpectedConditions.presenceOfElementLocated(mainWindow())
        );
        driver.executeScript(
            "macos: click",
            Map.of(
                "elementId",
                ((RemoteWebElement) window).getId(),
                "x",
                point.getX(),
                "y",
                point.getY()
            )
        );
    }

    public void waitForRunButton() {
        log("wait button: Run");
        wait.until(
            ExpectedConditions.presenceOfElementLocated(exactText("Run"))
        );
    }

    public void assertConfigureChannelsDisabled() {
        log("assert button disabled: Configure Channels");
        WebElement configureChannels = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                exactText("Configure Channels")
            )
        );
        String enabled = configureChannels.getAttribute("enabled");
        assertTrue(
            "false".equals(enabled) || "0".equals(enabled),
            "Expected Configure Channels to be disabled while capture is running, but enabled=" +
            enabled
        );
    }

    public void closeConfigureChannelsPopup() {
        if (!isConfigureChannelsPopupOpen()) {
            return;
        }

        Rectangle rect = driver.findElement(mainWindow()).getRect();
        int x = rect.getX() + 20;
        int y = rect.getY() + rect.getHeight() - 20;

        log("click outside channels popup: x=" + x + " y=" + y);
        driver.executeScript("macos: click", Map.of("x", x, "y", y));
        wait.until(session -> !isConfigureChannelsPopupOpen());
    }

    public void assertDemoDeviceConnected() {
        log("assert connected device: Demo device");
        wait.until(session -> sourceContains("Demo device"));
        assertTrue(
            sourceContains("Demo device"),
            "Expected PulseView source to contain: Demo device"
        );
    }

    public void assertConfigureChannelVisible(String channel) {
        openConfigureChannelsPopupIfNeeded();
        log("assert configure channel visible: " + channel);
        assertTrue(
            !driver
                .findElements(channelsPopupClickableByText(channel))
                .isEmpty() ||
                !driver
                    .findElements(channelsPopupStaticTextByText(channel))
                    .isEmpty(),
            "Expected configure channel to be visible: " + channel
        );
    }

    public boolean sourceContains(String text) {
        return driver.getPageSource().contains(text);
    }

    private void selectToolbarComboOption(
        By comboBoxLocator,
        String optionText
    ) {
        log("select toolbar combo option: " + optionText);
        WebElement comboBox = wait.until(
            ExpectedConditions.presenceOfElementLocated(comboBoxLocator)
        );
        macosClickRightEdge(comboBox);

        wait.until(session -> sourceContains(optionText));
        WebElement option = wait.until(
            ExpectedConditions.presenceOfElementLocated(exactText(optionText))
        );
        macosClick(option);
        wait.until(session -> sourceContains(optionText));
    }

    public void selectDecoderPopupComboOption(
        int oneBasedIndex,
        String optionText
    ) {
        log("select decoder popup combo " + oneBasedIndex + ": " + optionText);
        String comboBoxXpath =
            "(//XCUIElementTypeDialog/XCUIElementTypeComboBox)[" +
            oneBasedIndex +
            "]";
        WebElement comboBox = wait.until(
            ExpectedConditions.presenceOfElementLocated(By.xpath(comboBoxXpath))
        );
        if (optionText.equals(comboBox.getAttribute("title"))) {
            return;
        }

        macosClick(comboBox);
        String optionXpath =
            "(" +
            comboBoxXpath +
            "//XCUIElementTypeStaticText[" +
            exactTextPredicate(optionText) +
            "])[1]";
        WebElement option = wait.until(
            ExpectedConditions.presenceOfElementLocated(By.xpath(optionXpath))
        );
        macosClick(option);

        wait.until(session -> {
            WebElement updated = driver.findElement(By.xpath(comboBoxXpath));
            return optionText.equals(updated.getAttribute("title"));
        });
    }

    private void openConfigureChannelsPopupIfNeeded() {
        if (isConfigureChannelsPopupOpen()) {
            log("channels popup already open");
            return;
        }

        log("click button: Configure Channels");
        WebElement configureChannels = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                exactText("Configure Channels")
            )
        );
        macosClick(configureChannels);

        log("wait channels popup");
        new WebDriverWait(driver, Duration.ofSeconds(3)).until(session ->
            isConfigureChannelsPopupOpen()
        );
        pause(Duration.ofSeconds(1));
    }

    private boolean isConfigureChannelsPopupOpen() {
        String source = driver.getPageSource();
        // Qt popup is not exposed consistently as a macOS accessibility dialog.
        return (
            source.contains("Disable") &&
            source.contains("Enable") &&
            source.contains("Logic")
        );
    }

    private void clickConfigureChannelsPopupRowButton(
        String rowLabel,
        String buttonTitle
    ) {
        openConfigureChannelsPopupIfNeeded();
        log(
            "click configure channels row button: " +
                rowLabel +
                " / " +
                buttonTitle
        );
        WebElement row = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                channelsPopupStaticTextStartingWith(rowLabel)
            )
        );
        WebElement button = nearestOnSameRow(
            row,
            driver.findElements(channelsPopupButtonsByText(buttonTitle)),
            buttonTitle + " button"
        );
        macosClick(button);
    }

    private void clickConfigureChannelsPopupChannel(String channel) {
        openConfigureChannelsPopupIfNeeded();
        log("click configure channels channel: " + channel);
        WebElement checkbox = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                channelsPopupClickableByText(channel)
            )
        );
        macosClick(checkbox);
    }

    private WebElement nearestOnSameRow(
        WebElement rowElement,
        List<WebElement> candidates,
        String candidateName
    ) {
        Rectangle rowRect = rowElement.getRect();
        int rowCenterY = rowRect.getY() + rowRect.getHeight() / 2;

        WebElement nearest = null;
        int closestDistance = Integer.MAX_VALUE;
        for (WebElement candidate : candidates) {
            Rectangle candidateRect = candidate.getRect();
            int candidateCenterY =
                candidateRect.getY() + candidateRect.getHeight() / 2;
            int distance = Math.abs(candidateCenterY - rowCenterY);
            if (distance < closestDistance) {
                closestDistance = distance;
                nearest = candidate;
            }
        }

        if (nearest == null) {
            throw new NoSuchElementException(
                "No " + candidateName + " found near row."
            );
        }
        return nearest;
    }

    private Rect traceViewportRect(WebElement window, Mat windowImage) {
        Rectangle windowRect = window.getRect();
        double scaleX = windowImage.width() / (double) windowRect.getWidth();
        double scaleY = windowImage.height() / (double) windowRect.getHeight();

        Rectangle splitRect = driver
            .findElements(traceSplitGroup())
            .stream()
            .map(WebElement::getRect)
            .max(
                Comparator.comparingInt(
                    rect -> rect.getWidth() * rect.getHeight()
                )
            )
            .orElseThrow(() ->
                new NoSuchElementException(
                    "Could not find AXSplitGroup for trace viewport crop."
                )
            );

        /*
         * Previous fallback kept for quick restore if AXSplitGroup/GrowArea
         * becomes unstable:
         *   splitRect = new Rectangle(windowX, windowY + windowH / 5,
         *       windowH * 3 / 5, windowW);
         *   left = splitRect.getX() + Math.max(80, splitRect.getWidth() / 20);
         */
        List<Rectangle> growAreaRects = driver
            .findElements(traceGrowArea())
            .stream()
            .map(WebElement::getRect)
            .toList();
        if (growAreaRects.isEmpty()) {
            growAreaRects = driver
                .findElements(allElements())
                .stream()
                .map(WebElement::getRect)
                .filter(rect -> rect.getWidth() <= 10)
                .filter(rect -> rect.getHeight() >= splitRect.getHeight() * 0.7)
                .toList();
        }

        Rectangle growArea = growAreaRects
            .stream()
            .filter(rect ->
                rect.getY() < splitRect.getY() + splitRect.getHeight() &&
                splitRect.getY() < rect.getY() + rect.getHeight()
            )
            .filter(rect -> rect.getX() >= splitRect.getX())
            .filter(
                rect -> rect.getX() < splitRect.getX() + splitRect.getWidth()
            )
            .min(Comparator.comparingInt(Rectangle::getX))
            .orElseThrow(() ->
                new NoSuchElementException(
                    "Could not find AXGrowArea/narrow splitter inside trace split group."
                )
            );

        int left = growArea.getX() + growArea.getWidth() + 8;
        int right = splitRect.getX() + splitRect.getWidth() - 140;
        int top = splitRect.getY() + Math.max(20, splitRect.getHeight() / 16);
        int bottom = splitRect.getY() + splitRect.getHeight() - 20;

        int x = Math.max(
            0,
            Math.min(
                windowImage.width() - 1,
                (int) Math.round((left - windowRect.getX()) * scaleX)
            )
        );
        int y = Math.max(
            0,
            Math.min(
                windowImage.height() - 1,
                (int) Math.round((top - windowRect.getY()) * scaleY)
            )
        );
        int maxX = Math.max(
            x + 1,
            Math.min(
                windowImage.width(),
                (int) Math.round((right - windowRect.getX()) * scaleX)
            )
        );
        int maxY = Math.max(
            y + 1,
            Math.min(
                windowImage.height(),
                (int) Math.round((bottom - windowRect.getY()) * scaleY)
            )
        );

        log(
            "trace viewport crop: x=" +
                x +
                " y=" +
                y +
                " width=" +
                (maxX - x) +
                " height=" +
                (maxY - y)
        );
        return new Rect(x, y, maxX - x, maxY - y);
    }

    private void placeCursorAt(
        String shortcut,
        Point target,
        WebElement window
    ) {
        log("key: cursor " + shortcut);
        new Actions(driver).sendKeys(shortcut).perform();
        pause(Duration.ofMillis(150));
        log(
            "click cursor " +
                shortcut +
                " target: x=" +
                target.getX() +
                " y=" +
                target.getY()
        );
        driver.executeScript(
            "macos: click",
            Map.of(
                "elementId",
                ((RemoteWebElement) window).getId(),
                "x",
                target.getX(),
                "y",
                target.getY()
            )
        );
        pause(Duration.ofMillis(150));
    }

    private void macosClick(WebElement element) {
        driver.executeScript(
            "macos: click",
            Map.of("elementId", ((RemoteWebElement) element).getId())
        );
    }

    private void macosDoubleClick(WebElement element) {
        driver.executeScript(
            "macos: doubleClick",
            Map.of("elementId", ((RemoteWebElement) element).getId())
        );
    }

    private void macosClickRightEdge(WebElement element) {
        Rectangle rect = element.getRect();
        driver.executeScript(
            "macos: click",
            Map.of(
                "elementId",
                ((RemoteWebElement) element).getId(),
                "x",
                Math.max(1, rect.getWidth() - 8),
                "y",
                Math.max(1, rect.getHeight() / 2)
            )
        );
    }
}
