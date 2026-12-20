
package executor;

import models.TestCase;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class TestExecutor {

    public String executeTestCase(WebDriver driver, TestCase testCase) {

        try {
            By locator = getLocator(
                    testCase.getLocatorType(),
                    testCase.getLocator()
            );

            List<WebElement> matches = driver.findElements(locator);

            if (matches.isEmpty()) {
                System.err.println(
                        testCase.getTestCaseName() + ": element not found."
                );
                return "ERROR";
            }

            if (matches.size() > 1) {
                System.err.println(
                        testCase.getTestCaseName()
                                + ": locator matched multiple elements."
                );
                return "ERROR";
            }

            WebElement element = matches.get(0);

            switch (testCase.getAction()) {

                case "ENTER_TEXT": {
                    String data = safe(testCase.getTestData());

                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    element.clear();

                    if (!data.isEmpty()) {
                        element.sendKeys(data);
                    }

                    String actualValue = element.getAttribute("value");

                    return data.equals(actualValue) ? "PASS" : "FAIL";
                }

                case "CHECK_INVALID_EMPTY": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    element.clear();

                    boolean valid = Boolean.TRUE.equals(
                            ((JavascriptExecutor) driver).executeScript(
                                    "return arguments[0].checkValidity();",
                                    element
                            )
                    );

                    return valid ? "FAIL" : "PASS";
                }

                case "CHECK_MIN_LENGTH": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    String minValue = element.getAttribute("minlength");

                    if (minValue == null || minValue.isBlank()) {
                        return "UNSUPPORTED";
                    }

                    int minLength = Integer.parseInt(minValue);
                    String data = safe(testCase.getTestData());

                    if (minLength <= 1 || data.isEmpty()
                            || data.length() >= minLength) {
                        return "ERROR";
                    }

                    element.clear();
                    element.sendKeys(data);

                    String actualValue = safe(
                            element.getAttribute("value")
                    );

                    if (!data.equals(actualValue)) {
                        return "FAIL";
                    }

                    boolean tooShort = Boolean.TRUE.equals(
                            ((JavascriptExecutor) driver).executeScript(
                                    "return arguments[0].validity.tooShort;",
                                    element
                            )
                    );

                    return tooShort ? "PASS" : "FAIL";
                }

                case "CHECK_MAX_LENGTH": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    String maxValue = element.getAttribute("maxlength");

                    if (maxValue == null || maxValue.isBlank()) {
                        return "UNSUPPORTED";
                    }

                    int maxLength = Integer.parseInt(maxValue);
                    String data = safe(testCase.getTestData());

                    element.clear();

                    if (!data.isEmpty()) {
                        element.sendKeys(data);
                    }

                    String actualValue = safe(
                            element.getAttribute("value")
                    );

                    return actualValue.length() <= maxLength
                            ? "PASS" : "FAIL";
                }

                case "CHECK_PATTERN_VALID": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    String pattern = element.getAttribute("pattern");

                    if (pattern == null || pattern.isBlank()) {
                        return "UNSUPPORTED";
                    }

                    String data = safe(testCase.getTestData());

                    if (data.isEmpty()) {
                        return "ERROR";
                    }

                    element.clear();
                    element.sendKeys(data);

                    String actualValue = safe(
                            element.getAttribute("value")
                    );

                    if (!data.equals(actualValue)) {
                        return "FAIL";
                    }

                    boolean patternMismatch = Boolean.TRUE.equals(
                            ((JavascriptExecutor) driver).executeScript(
                                    "return arguments[0].validity.patternMismatch;",
                                    element
                            )
                    );

                    return patternMismatch ? "FAIL" : "PASS";
                }

                case "CHECK_PATTERN_INVALID": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    String pattern = element.getAttribute("pattern");

                    if (pattern == null || pattern.isBlank()) {
                        return "UNSUPPORTED";
                    }

                    String data = safe(testCase.getTestData());

                    if (data.isEmpty()) {
                        return "ERROR";
                    }

                    element.clear();
                    element.sendKeys(data);

                    String actualValue = safe(
                            element.getAttribute("value")
                    );

                    if (!data.equals(actualValue)) {
                        return "FAIL";
                    }

                    boolean patternMismatch = Boolean.TRUE.equals(
                            ((JavascriptExecutor) driver).executeScript(
                                    "return arguments[0].validity.patternMismatch;",
                                    element
                            )
                    );

                    return patternMismatch ? "PASS" : "FAIL";
                }

                case "CHECK_EMAIL_VALID":
                case "CHECK_EMAIL_INVALID": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    String inputType = element.getAttribute("type");

                    if (inputType == null
                            || !inputType.equalsIgnoreCase("email")) {
                        return "UNSUPPORTED";
                    }

                    String data = safe(testCase.getTestData());

                    if (data.isEmpty()) {
                        return "ERROR";
                    }

                    element.clear();
                    element.sendKeys(data);

                    String actualValue = safe(
                            element.getAttribute("value")
                    );

                    if (!data.equals(actualValue)) {
                        return "FAIL";
                    }

                    boolean typeMismatch = Boolean.TRUE.equals(
                            ((JavascriptExecutor) driver).executeScript(
                                    "return arguments[0].validity.typeMismatch;",
                                    element
                            )
                    );

                    if ("CHECK_EMAIL_VALID".equals(testCase.getAction())) {
                        return typeMismatch ? "FAIL" : "PASS";
                    }

                    return typeMismatch ? "PASS" : "FAIL";
                }

                case "VERIFY_DISABLED": {
                    if (!element.isDisplayed()) {
                        return "FAIL";
                    }

                    if (element.isEnabled()) {
                        return "FAIL";
                    }

                    return verifyValueCannotBeChanged(
                            element,
                            testCase.getTestData()
                    );
                }

                case "VERIFY_READONLY": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    String readOnly = element.getAttribute("readonly");

                    if (readOnly == null) {
                        return "FAIL";
                    }

                    return verifyValueCannotBeChanged(
                            element,
                            testCase.getTestData()
                    );
                }

                case "CHECKBOX_CHECK": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    if (!"checkbox".equalsIgnoreCase(
                            element.getAttribute("type"))) {
                        return "UNSUPPORTED";
                    }

                    if (!element.isSelected()) {
                        element.click();
                    }

                    return element.isSelected() ? "PASS" : "FAIL";
                }

                case "CHECKBOX_UNCHECK": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    if (!"checkbox".equalsIgnoreCase(
                            element.getAttribute("type"))) {
                        return "UNSUPPORTED";
                    }

                    if (element.isSelected()) {
                        element.click();
                    }

                    return !element.isSelected() ? "PASS" : "FAIL";
                }

                case "SELECT_RADIO": {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    if (!"radio".equalsIgnoreCase(
                            element.getAttribute("type"))) {
                        return "UNSUPPORTED";
                    }

                    if (!element.isSelected()) {
                        element.click();
                    }

                    if (!element.isSelected()) {
                        return "FAIL";
                    }

                    String groupName = safe(
                            element.getAttribute("name")
                    );

                    if (groupName.isBlank()) {
                        return "UNSUPPORTED";
                    }

                    List<WebElement> radioGroup =
                            driver.findElements(By.name(groupName));

                    int selectedCount = 0;

                    for (WebElement radio : radioGroup) {
                        if ("radio".equalsIgnoreCase(
                                radio.getAttribute("type"))
                                && radio.isSelected()) {
                            selectedCount++;
                        }
                    }

                    return selectedCount == 1 ? "PASS" : "FAIL";
                }

                case "VERIFY_ENABLED":
                    return element.isDisplayed() && element.isEnabled()
                            ? "PASS" : "FAIL";

                case "VERIFY_HREF": {
                    String href = element.getAttribute("href");

                    return href != null && !href.isBlank()
                            ? "PASS" : "FAIL";
                }

                case "VERIFY_PATTERN": {
                    String pattern = element.getAttribute("pattern");

                    return pattern != null && !pattern.isBlank()
                            ? "PASS" : "FAIL";
                }

                case "VERIFY_OPTION_EXISTS": {
                    if (!"select".equalsIgnoreCase(element.getTagName())) {
                        return "UNSUPPORTED";
                    }

                    String desiredValue = safe(testCase.getTestData());

                    Select dropdown = new Select(element);

                    for (WebElement option : dropdown.getOptions()) {
                        String value = option.getAttribute("value");

                        if (desiredValue.equals(value)
                                && option.isEnabled()) {
                            return "PASS";
                        }
                    }

                    return "FAIL";
                }

                // Select a dropdown option and verify its value.
                case "SELECT_DROPDOWN_OPTION": {
                    if (!"select".equalsIgnoreCase(element.getTagName())) {
                        return "UNSUPPORTED";
                    }

                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    String desiredValue = safe(testCase.getTestData());

                    if (desiredValue.isBlank()) {
                        return "ERROR";
                    }

                    Select dropdown = new Select(element);

                    WebElement option = findEnabledOption(
                            dropdown,
                            desiredValue
                    );

                    if (option == null) {
                        return "FAIL";
                    }

                    dropdown.selectByValue(desiredValue);

                    String actualValue = dropdown
                            .getFirstSelectedOption()
                            .getAttribute("value");

                    return desiredValue.equals(actualValue)
                            ? "PASS" : "FAIL";
                }

                // Independently select an option and verify its visible text.
                case "VERIFY_SELECTED_OPTION_TEXT": {
                    if (!"select".equalsIgnoreCase(element.getTagName())) {
                        return "UNSUPPORTED";
                    }

                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return "FAIL";
                    }

                    String[] optionData = splitOptionData(
                            safe(testCase.getTestData())
                    );

                    String desiredValue = optionData[0];
                    String expectedText = optionData[1];

                    if (desiredValue.isBlank() || expectedText.isBlank()) {
                        return "ERROR";
                    }

                    Select dropdown = new Select(element);

                    WebElement option = findEnabledOption(
                            dropdown,
                            desiredValue
                    );

                    if (option == null) {
                        return "FAIL";
                    }

                    // Select here as well because every test runs independently.
                    dropdown.selectByValue(desiredValue);

                    String actualText = dropdown
                            .getFirstSelectedOption()
                            .getText()
                            .trim();

                    return expectedText.equals(actualText)
                            ? "PASS" : "FAIL";
                }

                default:
                    System.err.println(
                            "Unsupported test action: "
                                    + testCase.getAction()
                    );
                    return "UNSUPPORTED";
            }

        } catch (NoSuchElementException e) {
            System.err.println("Element not found: " + e.getMessage());
            return "ERROR";

        } catch (StaleElementReferenceException e) {
            System.err.println(
                    "Page element changed during execution: "
                            + e.getMessage()
            );
            return "ERROR";

        } catch (Exception e) {
            System.err.println(
                    "Test execution error: " + e.getMessage()
            );
            return "ERROR";
        }
    }

    private WebElement findEnabledOption(
            Select dropdown,
            String desiredValue) {

        for (WebElement option : dropdown.getOptions()) {
            String actualValue = safe(option.getAttribute("value"));

            if (desiredValue.equals(actualValue)
                    && option.isEnabled()) {
                return option;
            }
        }

        return null;
    }

    /*
     * Dropdown test data format:
     * value||visible text
     */
    private String[] splitOptionData(String data) {
        int separatorIndex = data.indexOf("||");

        if (separatorIndex < 0) {
            return new String[] { data, "" };
        }

        String value = data.substring(0, separatorIndex);
        String visibleText = data.substring(separatorIndex + 2);

        return new String[] { value, visibleText };
    }

    private String verifyValueCannotBeChanged(
            WebElement element,
            String testData) {

        String originalValue = safe(element.getAttribute("value"));
        String attemptedValue = safe(testData);

        if (attemptedValue.isEmpty()) {
            return "ERROR";
        }

        try {
            element.sendKeys(attemptedValue);

        } catch (ElementNotInteractableException e) {
            // Expected for disabled or read-only input elements.
        }

        String actualValue = safe(element.getAttribute("value"));

        return originalValue.equals(actualValue) ? "PASS" : "FAIL";
    }

    private By getLocator(String locatorType, String locator) {

        if (locatorType == null || locator == null
                || locator.isBlank()) {
            throw new IllegalArgumentException(
                    "Locator type or locator value is empty."
            );
        }

        switch (locatorType.toUpperCase()) {

            case "ID":
                return By.id(locator);

            case "NAME":
                return By.name(locator);

            case "TEXT":
                return By.linkText(locator);

            case "TAG":
                return By.tagName(locator);

            case "CSS":
            case "CSSSELECTOR":
                return By.cssSelector(locator);

            case "PLACEHOLDER":
                return By.cssSelector(
                        "[placeholder=\""
                                + escapeCssString(locator) + "\"]"
                );

            case "ARIA_LABEL":
                return By.cssSelector(
                        "[aria-label=\""
                                + escapeCssString(locator) + "\"]"
                );

            default:
                throw new IllegalArgumentException(
                        "Unsupported locator type: " + locatorType
                );
        }
    }

    private String escapeCssString(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\a ")
                .replace("\r", "\\d ");
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
