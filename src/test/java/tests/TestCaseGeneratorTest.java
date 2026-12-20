
package tests;

import java.util.List;
import org.openqa.selenium.JavascriptExecutor;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;

import Scanner.Webscanner;
import executor.TestExecutor;
import generator.TestCaseGenerator;
import models.TestCase;
import models.WebElementInfo;
import reports.ReportGenerator;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TestCaseGeneratorTest {

    @Test
    public void generateAndExecuteTestCases() throws Exception {

    	String defaultUrl = "file:///C:/Users/vishn/eclipse-workspace/automation-engine/src/main/resources/test-login.html";
    	String url = System.getProperty("website.url", defaultUrl);
        // Step 1: Scan the website
    	// Step 1: Scan the website
    	Webscanner webscanner = new Webscanner();

    	List<WebElementInfo> elements =
    	        webscanner.scanWebsite(url);

        // Step 2: Generate test cases
        TestCaseGenerator generator =
                new TestCaseGenerator();

        List<TestCase> testCases =
                generator.generateTestCases(elements);

        // Step 3: Create the executor
        TestExecutor executor =
                new TestExecutor();

        int passed = 0;
        int failed = 0;
        int errors = 0;
        StringBuilder reportContent = new StringBuilder();

        System.out.println();
        System.out.println("=================================");
        System.out.println("     TEST EXECUTION RESULTS");
        System.out.println("=================================");

        // Step 4: Execute each test case
        for (TestCase testCase : testCases) {

            WebDriver driver = new ChromeDriver();

            try {

            	driver.manage().window().maximize();
            	driver.get(url);

            	// Trigger dynamically loaded elements by scrolling.
            	// Trigger dynamically loaded elements by scrolling.
            	((JavascriptExecutor) driver).executeScript(
            	        "window.scrollTo(0, document.body.scrollHeight);"
            	);

            	System.out.println(
            	        "DEBUG: Execution browser scrolled to trigger dynamic content."
            	);

            	// Wait until the required element appears.
            	WebDriverWait wait = new WebDriverWait(
            	        driver,
            	        Duration.ofSeconds(10)
            	);

            	wait.until(
            	        ExpectedConditions.presenceOfElementLocated(
            	                getByLocator(testCase)
            	        )
            	);

            	System.out.println(
            	        "DEBUG: Element found within the explicit wait period."
            	);

            	String result = executor.executeTestCase(
            	        driver,
            	        testCase
            	);

                System.out.println();
                System.out.println(
                        "Test Case ID : "
                        + testCase.getTestCaseId()
                );

                System.out.println(
                        "Test Name    : "
                        + testCase.getTestCaseName()
                );

                System.out.println(
                        "Result       : "
                        + result
                );
                reportContent.append(testCase.getTestCaseId())
                .append(",")
                .append("\"")
                .append(testCase.getTestCaseName().replace("\"", "\"\""))
                .append("\"")
                .append(",")
                .append(result)
                .append(System.lineSeparator());

                if ("PASS".equals(result)) {
                    passed++;
                } else if ("FAIL".equals(result)) {
                    failed++;
                } else {
                    errors++;
                }

            } finally {
                driver.quit();
            }
        }

        System.out.println();
        System.out.println("=================================");
        System.out.println("       EXECUTION SUMMARY");
        System.out.println("=================================");
        System.out.println("Total : " + testCases.size());
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Errors: " + errors);
        try {
            ReportGenerator reportGenerator = new ReportGenerator();
            reportGenerator.generateReport(reportContent.toString());
        } catch (Exception e) {
            System.out.println("Failed to generate report: " + e.getMessage());
        }
    }

	
	
	private By getByLocator(TestCase testCase) {

	    String locatorType = testCase.getLocatorType();
	    String locator = testCase.getLocator();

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
	        case "ARIA_LABEL":
	            return By.cssSelector(locator);

	        default:
	            throw new IllegalArgumentException(
	                    "Unsupported locator type: " + locatorType
	            );
	    }
	}
}
