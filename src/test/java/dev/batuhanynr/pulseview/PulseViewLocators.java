package dev.batuhanynr.pulseview;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

final class PulseViewLocators {

    private PulseViewLocators() {}

    static By exactText(String text) {
        return By.xpath("//*[" + exactTextPredicate(text) + "]");
    }

    static By sampleLimitComboBox() {
        return By.xpath(
            "//XCUIElementTypeComboBox[contains(@title, 'samples')][1]"
        );
    }

    static By sampleRateComboBox() {
        return By.xpath("//XCUIElementTypeComboBox[contains(@title, 'Hz')][1]");
    }

    static By addProtocolDecoderButton() {
        return By.xpath(
            "//XCUIElementTypeButton[contains(@label, 'protocol decoder') or contains(@title, 'protocol decoder')]"
        );
    }

    static By decoderSearchField() {
        return By.xpath(
            "//XCUIElementTypeTextField[ancestor::XCUIElementTypeSplitGroup and not(@enabled = 'false')][1]"
        );
    }

    static By channelsPopupClickableByText(String text) {
        return By.xpath(
            "//*[self::XCUIElementTypeCheckBox or self::XCUIElementTypeButton][" +
                exactTextPredicate(text) +
                "]"
        );
    }

    static By mainWindow() {
        return By.xpath(
            "//XCUIElementTypeWindow[contains(@title, 'PulseView') or contains(@title, 'Session')][1]"
        );
    }

    static By traceSplitGroup() {
        return By.xpath("//XCUIElementTypeSplitGroup");
    }

    static By traceGrowArea() {
        return By.xpath("//XCUIElementTypeGrowArea");
    }

    static By allElements() {
        return By.xpath("//*");
    }

    static By channelsPopupButtonsByText(String text) {
        return By.xpath(
            "//XCUIElementTypeButton[" + exactTextPredicate(text) + "]"
        );
    }

    static By channelsPopupStaticTextByText(String text) {
        return By.xpath(
            "//XCUIElementTypeStaticText[" + exactTextPredicate(text) + "]"
        );
    }

    static By channelsPopupStaticTextStartingWith(String text) {
        String literal = xpathLiteral(text);
        return By.xpath(
            "//*[starts-with(@value, " +
                literal +
                ") or starts-with(@title, " +
                literal +
                ") or starts-with(@label, " +
                literal +
                ")]"
        );
    }

    static By connectToDeviceMenuButton() {
        return By.xpath(
            "//*[(@label = 'Connect to Device') and (@title = 'No device' or @title = '<No Device>'" +
                " or @title = 'Demo device' or @title = '')]"
        );
    }

    static String exactTextPredicate(String text) {
        String literal = xpathLiteral(text);
        return (
            "@title = " +
            literal +
            " or @label = " +
            literal +
            " or @value = " +
            literal
        );
    }

    private static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        throw new NoSuchElementException(
            "Unsupported XPath value containing both quote types: " + value
        );
    }
}
