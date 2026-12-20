
package Scanner;

import models.WebElementInfo;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.chrome.ChromeOptions;

public class Webscanner {

    private WebDriver driver;

    /**
     * Scans a website and returns detected HTML elements.
     */
    public List<WebElementInfo> scanWebsite(String url) {

        List<WebElementInfo> elements = new ArrayList<>();

        try {
        	ChromeOptions options = new ChromeOptions();

        	options.addArguments("--headless=new");
        	options.addArguments("--no-sandbox");
        	options.addArguments("--disable-dev-shm-usage");
        	options.addArguments("--disable-gpu");
        	options.addArguments("--window-size=1920,1080");

        	driver = new ChromeDriver(options);

            driver.manage().timeouts()
                    .implicitlyWait(Duration.ofSeconds(5));

            System.out.println("DEBUG: Requested URL = " + url);

            driver.get(url);

            WebDriverWait wait =
                    new WebDriverWait(driver, Duration.ofSeconds(15));

            try {
                wait.until(d -> "complete".equals(
                        ((JavascriptExecutor) d).executeScript(
                                "return document.readyState")));
            } catch (TimeoutException e) {
                System.out.println(
                        "WARNING: Page loading timed out. Continuing scan.");
            }

            System.out.println("DEBUG: Website loading completed.");
            System.out.println("DEBUG: Current URL = " + driver.getCurrentUrl());
            System.out.println("DEBUG: Page title = " + driver.getTitle());
            System.out.println("DEBUG: Page source length = "
                    + driver.getPageSource().length());

            // Wait for dynamic content and scroll through the webpage.
            scrollAndLoadDynamicContent();

            // Scan website elements after scrolling.
            scanInputs(elements);
            scanButtons(elements);
            scanTextAreas(elements);
            scanDropdowns(elements);
            scanLinks(elements);

            System.out.println(
                    "Website scanned successfully. Elements found: "
                            + elements.size());

        } catch (Exception e) {
            System.out.println("ERROR: Website scanning failed.");
            e.printStackTrace();

        } finally {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception e) {
                    System.out.println(
                            "WARNING: Could not close the browser cleanly.");
                }
                driver = null;
            }
        }

        return elements;
    }

    /**
     * Scrolls through the webpage to trigger lazy loading
     * and allow dynamically loaded content to appear.
     *
     * Maximum scrolling duration: 30 seconds.
     */
    private void scrollAndLoadDynamicContent() {

        System.out.println(
                "DEBUG: Starting dynamic content detection.");

        JavascriptExecutor js = (JavascriptExecutor) driver;

        long startTime = System.currentTimeMillis();
        long maxDuration = 30_000;

        int scrollAmount = 500;
        int stableBottomCount = 0;

        try {

            Object initialHeight = js.executeScript(
                    "return Math.max("
                    + "document.body.scrollHeight,"
                    + "document.documentElement.scrollHeight"
                    + ");");

            long previousHeight =
                    ((Number) initialHeight).longValue();

            while (System.currentTimeMillis() - startTime
                    < maxDuration) {

                // Scroll down gradually.
                js.executeScript(
                        "window.scrollBy(0, arguments[0]);",
                        scrollAmount);

                // Allow dynamic content to load.
                Thread.sleep(1000);

                Object heightResult = js.executeScript(
                        "return Math.max("
                        + "document.body.scrollHeight,"
                        + "document.documentElement.scrollHeight"
                        + ");");

                Object positionResult = js.executeScript(
                        "return window.scrollY + window.innerHeight;");

                long currentHeight =
                        ((Number) heightResult).longValue();

                double currentPosition =
                        ((Number) positionResult).doubleValue();

                boolean reachedBottom =
                        currentPosition >= currentHeight - 5;

                boolean heightUnchanged =
                        currentHeight == previousHeight;

                if (reachedBottom && heightUnchanged) {

                    stableBottomCount++;

                } else {

                    stableBottomCount = 0;
                }

                System.out.println(
                        "DEBUG: Scroll position = "
                        + (long) currentPosition
                        + " / Page height = "
                        + currentHeight);

                previousHeight = currentHeight;

                // Stop after reaching the bottom and observing
                // no further page-height changes.
                if (stableBottomCount >= 2) {
                    break;
                }
            }

            // Return to the top of the webpage.
            js.executeScript("window.scrollTo(0, 0);");

            Thread.sleep(500);

            System.out.println(
                    "DEBUG: Dynamic content detection completed.");

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                    "WARNING: Dynamic scrolling was interrupted.");

        } catch (Exception e) {

            System.out.println(
                    "WARNING: Dynamic scrolling could not be completed.");

            e.printStackTrace();
        }
    }

    /**
     * Scans input elements.
     */
    private void scanInputs(List<WebElementInfo> elements) {

        List<WebElement> inputs =
                driver.findElements(By.tagName("input"));

        System.out.println("DEBUG: Raw input elements = " + inputs.size());

        for (WebElement element : inputs) {

            try {
                String inputType = element.getAttribute("type");

                if (inputType == null || inputType.trim().isEmpty()) {
                    inputType = "text";
                }

                inputType = inputType.toLowerCase();

                if (inputType.equals("hidden")
                        || inputType.equals("file")
                        || inputType.equals("image")) {
                    continue;
                }

                String type;

                switch (inputType) {
                    case "password":
                        type = "PASSWORD";
                        break;

                    case "checkbox":
                        type = "CHECKBOX";
                        break;

                    case "radio":
                        type = "RADIO BUTTON";
                        break;

                    case "submit":
                    case "button":
                    case "reset":
                        type = "BUTTON";
                        break;

                    default:
                        type = "TEXTBOX";
                        break;
                }

                String action = type.equals("BUTTON")
                        ? "CLICK" : "TYPE";

                WebElementInfo info = createInfo(
                        element, type, action, inputType,
                        Collections.emptyList());

                if (info != null) {
                    elements.add(info);
                }

            } catch (Exception e) {
                System.out.println(
                        "WARNING: Could not scan an input element.");
            }
        }
    }

    /**
     * Scans button elements.
     */
    private void scanButtons(List<WebElementInfo> elements) {

        List<WebElement> buttons =
                driver.findElements(By.tagName("button"));

        System.out.println("DEBUG: Raw buttons = " + buttons.size());

        for (WebElement element : buttons) {

            try {
                WebElementInfo info = createInfo(
                        element, "BUTTON", "CLICK", "button",
                        Collections.emptyList());

                if (info != null) {
                    elements.add(info);
                }

            } catch (Exception e) {
                System.out.println(
                        "WARNING: Could not scan a button element.");
            }
        }
    }

    /**
     * Scans textarea elements.
     */
    private void scanTextAreas(List<WebElementInfo> elements) {

        List<WebElement> textAreas =
                driver.findElements(By.tagName("textarea"));

        System.out.println("DEBUG: Raw textareas = " + textAreas.size());

        for (WebElement element : textAreas) {

            try {
                WebElementInfo info = createInfo(
                        element, "TEXTBOX", "TYPE", "textarea",
                        Collections.emptyList());

                if (info != null) {
                    elements.add(info);
                }

            } catch (Exception e) {
                System.out.println(
                        "WARNING: Could not scan a textarea element.");
            }
        }
    }

    /**
     * Scans dropdown elements and collects their options.
     */
    private void scanDropdowns(List<WebElementInfo> elements) {

        List<WebElement> dropdowns =
                driver.findElements(By.tagName("select"));

        System.out.println("DEBUG: Raw dropdowns = " + dropdowns.size());

        for (WebElement element : dropdowns) {

            try {
                List<WebElement> options =
                        element.findElements(By.tagName("option"));

                List<String> optionValues = new ArrayList<>();

                for (WebElement option : options) {

                    String value = option.getAttribute("value");
                    String label = option.getText();

                    if (value == null) {
                        value = "";
                    }

                    if (label == null) {
                        label = "";
                    }

                    optionValues.add(value + "||" + label);
                }

                WebElementInfo info = createInfo(
                        element, "DROPDOWN", "SELECT", "select",
                        optionValues);

                if (info != null) {
                    elements.add(info);
                }

            } catch (Exception e) {
                System.out.println(
                        "WARNING: Could not scan a dropdown element.");
            }
        }
    }

    /**
     * Scans anchor/link elements.
     */
    private void scanLinks(List<WebElementInfo> elements) {

        List<WebElement> links =
                driver.findElements(By.tagName("a"));

        System.out.println("DEBUG: Raw links = " + links.size());

        for (WebElement element : links) {

            try {
                String href = element.getAttribute("href");

                if (href == null || href.trim().isEmpty()
                        || href.startsWith("javascript:")
                        || href.startsWith("mailto:")
                        || href.startsWith("tel:")) {
                    continue;
                }

                WebElementInfo info = createInfo(
                        element, "LINK", "CLICK", "a",
                        Collections.emptyList());

                if (info != null) {
                    elements.add(info);
                }

            } catch (Exception e) {
                System.out.println(
                        "WARNING: Could not scan a link element.");
            }
        }
    }

    /**
     * Creates WebElementInfo using the existing
     * 20-parameter constructor in models.WebElementInfo.
     */
    private WebElementInfo createInfo(
            WebElement element,
            String type,
            String action,
            String inputType,
            List<String> dropdownOptions) {

        // Handle null elements safely.
        if (element == null) {
            return null;
        }

        // Skip elements that are not visible on the webpage.
        if (!element.isDisplayed()) {
            System.out.println(
                    "DEBUG: Skipping hidden element: "
                    + element.getTagName()
                    + " | ID: "
                    + element.getAttribute("id")
            );
            return null;
        }

        String tagName = element.getTagName();

        String id = getAttribute(element, "id");
        String name = getAttribute(element, "name");
        String placeholder = getAttribute(element, "placeholder");
        String ariaLabel = getAttribute(element, "aria-label");
        String href = getAttribute(element, "href");

        String label = getElementLabel(element);

        String visibleText = element.getText();

        String text = (visibleText != null && !visibleText.trim().isEmpty())
                ? visibleText.trim() : label;

        boolean required =
                element.getAttribute("required") != null;

        boolean disabled = !element.isEnabled();

        boolean readOnly =
                element.getAttribute("readonly") != null;

        int minLength = parseLength(
                element.getAttribute("minlength"));

        int maxLength = parseLength(
                element.getAttribute("maxlength"));

        String pattern = getAttribute(element, "pattern");

        // Read test-specific locator attributes.
        String dataTestId = getAttribute(element, "data-testid");
        String dataTest = getAttribute(element, "data-test");
        String dataQa = getAttribute(element, "data-qa");

        String locatorType;
        String locator;

        // Priority 1: Unique ID.
        if (id != null
                && driver.findElements(By.id(id)).size() == 1) {

            locatorType = "id";
            locator = id;

        // Priority 2: Unique name.
        } else if (name != null
                && driver.findElements(By.name(name)).size() == 1) {

            locatorType = "name";
            locator = name;

        // Priority 3: Unique placeholder.
        } else if (placeholder != null
                && driver.findElements(
                        By.cssSelector("[placeholder=\""
                                + escapeCssString(placeholder) + "\"]"))
                        .size() == 1) {

            locatorType = "cssSelector";
            locator = "[placeholder=\""
                    + escapeCssString(placeholder) + "\"]";

        // Priority 4: Unique ARIA label.
        } else if (ariaLabel != null
                && driver.findElements(
                        By.cssSelector("[aria-label=\""
                                + escapeCssString(ariaLabel) + "\"]"))
                        .size() == 1) {

            locatorType = "cssSelector";
            locator = "[aria-label=\""
                    + escapeCssString(ariaLabel) + "\"]";

        // Priority 5: Unique data-testid.
        } else if (dataTestId != null
                && driver.findElements(
                        By.cssSelector("[data-testid=\""
                                + escapeCssString(dataTestId) + "\"]"))
                        .size() == 1) {

            locatorType = "cssSelector";
            locator = "[data-testid=\""
                    + escapeCssString(dataTestId) + "\"]";

        // Priority 6: Unique data-test.
        } else if (dataTest != null
                && driver.findElements(
                        By.cssSelector("[data-test=\""
                                + escapeCssString(dataTest) + "\"]"))
                        .size() == 1) {

            locatorType = "cssSelector";
            locator = "[data-test=\""
                    + escapeCssString(dataTest) + "\"]";

        // Priority 7: Unique data-qa.
        } else if (dataQa != null
                && driver.findElements(
                        By.cssSelector("[data-qa=\""
                                + escapeCssString(dataQa) + "\"]"))
                        .size() == 1) {

            locatorType = "cssSelector";
            locator = "[data-qa=\""
                    + escapeCssString(dataQa) + "\"]";

        // Final fallback: Generated CSS selector.
        } else {

            locatorType = "cssSelector";
            locator = getCssSelector(element);
        }

        System.out.println(
                "DEBUG: Selected locator for "
                + tagName
                + " | Type: " + locatorType
                + " | Locator: " + locator
        );

        // Argument order matches the existing
        // 20-parameter WebElementInfo constructor.
        return new WebElementInfo(
                tagName,
                type,
                id,
                name,
                text,
                placeholder,
                locatorType,
                locator,
                action,
                inputType,
                required,
                minLength,
                maxLength,
                pattern,
                dropdownOptions,
                ariaLabel,
                href,
                label,
                disabled,
                readOnly
        );
    }

    /**
     * Safely reads an HTML attribute.
     */
    private String getAttribute(
            WebElement element, String attribute) {

        String value = element.getAttribute(attribute);

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    /**
     * Gets the accessible label associated with an element.
     */
    private String getElementLabel(WebElement element) {

        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;

            Object result = js.executeScript(
                    "var e = arguments[0];"
                    + "if (e.labels && e.labels.length > 0) {"
                    + " return e.labels[0].innerText;"
                    + "}"
                    + "var labelledBy = e.getAttribute('aria-labelledby');"
                    + "if (labelledBy) {"
                    + " var ids = labelledBy.trim().split(/\\s+/);"
                    + " return ids.map(function(id) {"
                    + " var node = document.getElementById(id);"
                    + " return node ? node.innerText : '';"
                    + " }).join(' ').trim();"
                    + "}"
                    + "return '';",
                    element);

            if (result != null && !result.toString().trim().isEmpty()) {
                return result.toString().trim();
            }

        } catch (Exception e) {
            // Continue checking other label sources.
        }

        String[] attributes = {
                "aria-label",
                "title",
                "placeholder",
                "value"
        };

        for (String attribute : attributes) {

            String value = getAttribute(element, attribute);

            if (value != null) {
                return value;
            }
        }

        String visibleText = element.getText();

        if (visibleText != null && !visibleText.trim().isEmpty()) {
            return visibleText.trim();
        }

        return "";
    }

    /**
     * Generates a CSS selector for an element.
     */
    private String getCssSelector(WebElement element) {

        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;

            Object result = js.executeScript(
                    "function cssPath(el) {"
                    + " if (el.id) return '#' + CSS.escape(el.id);"
                    + " var path = [];"
                    + " while (el && el.nodeType === 1) {"
                    + " var selector = el.tagName.toLowerCase();"
                    + " var parent = el.parentElement;"
                    + " if (parent) {"
                    + " var siblings = Array.from(parent.children)"
                    + " .filter(x => x.tagName === el.tagName);"
                    + " if (siblings.length > 1) {"
                    + " selector += ':nth-of-type('"
                    + " + (siblings.indexOf(el) + 1) + ')';"
                    + " }"
                    + " }"
                    + " path.unshift(selector);"
                    + " if (el.id) break;"
                    + " el = parent;"
                    + " }"
                    + " return path.join(' > ');"
                    + "}"
                    + "return cssPath(arguments[0]);",
                    element);

            if (result != null) {
                return result.toString();
            }

        } catch (Exception e) {
            System.out.println(
                    "WARNING: Could not generate CSS selector.");
        }

        return element.getTagName();
    }

    /**
     * Escapes special characters in CSS attribute values.
     */
    private String escapeCssString(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }

    /**
     * Converts an HTML length attribute into an integer.
     */
    private int parseLength(String value) {

        if (value == null || value.trim().isEmpty()) {
            return -1;
        }

        try {
            return Integer.parseInt(value.trim());

        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Standalone scanner test.
     */
    public static void main(String[] args) {

        Webscanner scanner = new Webscanner();

        String url = "file:///C:/Users/vishn/eclipse-workspace/automation-engine/src/main/resources/dynamic-test.html";

        List<WebElementInfo> elements = scanner.scanWebsite(url);

        System.out.println(
                "Final detected element count: " + elements.size());
    }

	
}
