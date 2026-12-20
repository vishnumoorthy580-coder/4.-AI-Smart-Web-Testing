
package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import executor.TestExecutor;
import generator.TestCaseGenerator;
import models.TestCase;
import models.WebElementInfo;
import Scanner.Webscanner;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class TestingServer {

	private static final int PORT = Integer.parseInt(
	        System.getenv().getOrDefault("PORT", "8080")
	);

    public static void main(String[] args) throws IOException {

    	HttpServer server = HttpServer.create(
    	        new InetSocketAddress("0.0.0.0", PORT), 0
    	);

        server.createContext("/", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendText(exchange, 405, "Method not allowed.");
                return;
            }

            Path page = Paths.get("src/main/resources/index.html");

            if (!Files.exists(page)) {
                sendText(exchange, 404,
                        "Dashboard not found: " + page.toAbsolutePath());
                return;
            }

            byte[] content = Files.readAllBytes(page);

            exchange.getResponseHeaders().set(
                    "Content-Type", "text/html; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, content.length);

            try (OutputStream out = exchange.getResponseBody()) {
                out.write(content);
            }
        });

        server.createContext("/api/scan", exchange -> {
        	// Allow requests from the deployed Vercel frontend
        	exchange.getResponseHeaders().set(
        	        "Access-Control-Allow-Origin",
        	        "https://4-ai-smart-web-testing.vercel.app"
        	);

        	exchange.getResponseHeaders().set(
        	        "Access-Control-Allow-Methods",
        	        "POST, OPTIONS"
        	);

        	exchange.getResponseHeaders().set(
        	        "Access-Control-Allow-Headers",
        	        "Content-Type, Authorization"
        	);

        	exchange.getResponseHeaders().set("Vary", "Origin");

        	// Handle browser preflight requests
        	if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
        	    exchange.sendResponseHeaders(204, -1);
        	    exchange.close();
        	    return;
        	}
            if (!"POST".equalsIgnoreCase(
                    exchange.getRequestMethod())) {
                sendJson(exchange, 405,
                        "{\"message\":\"Use POST to scan a website.\"}");
                return;
            }

            String url;

            try {
                url = new String(
                        exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8
                ).trim();
            } catch (Exception e) {
                sendJson(exchange, 400,
                        "{\"message\":\"Could not read the website URL.\"}");
                return;
            }

            if (!isAllowedUrl(url)) {
                sendJson(exchange, 400,
                        "{\"message\":\"Enter a valid HTTP, HTTPS, or existing local file URL.\"}");
                return;
            }

            System.out.println("Starting scan: " + url);

            try {
                String response = scanAndTest(url);
                sendJson(exchange, 200, response);

            } catch (Exception e) {
                e.printStackTrace();

                sendJson(exchange, 500,
                        "{\"message\":\"The scan could not be completed. Check the Eclipse Console for details.\"}");
            }
        });

        server.setExecutor(null);
        server.start();

        System.out.println("==================================");
        System.out.println(" AI Smart Web Testing Server");
        System.out.println("==================================");
        System.out.println("Open: http://localhost:" + PORT);
        System.out.println("Server is running...");
    }

    private static String scanAndTest(String url) throws Exception {

        Webscanner scanner = new Webscanner();
        List<WebElementInfo> elements = scanner.scanWebsite(url);
        System.out.println("DEBUG: Scanner finished. Elements = " + elements.size());

        TestCaseGenerator generator = new TestCaseGenerator();
        List<TestCase> testCases = generator.generateTestCases(elements);
        System.out.println("DEBUG: Test cases generated = " + testCases.size());

        TestExecutor executor = new TestExecutor();

        List<String> results = new ArrayList<>();

        int passed = 0;
        int failed = 0;
        int errors = 0;
        int unsupported = 0;

        for (TestCase testCase : testCases) {
        	System.out.println("DEBUG: Executing " + testCase.getTestCaseId());

            String status = "ERROR";
            String detail = "";

            WebDriver driver = null;

            try {
            	org.openqa.selenium.chrome.ChromeOptions options =
            	        new org.openqa.selenium.chrome.ChromeOptions();

            	options.addArguments("--headless=new");
            	options.addArguments("--no-sandbox");
            	options.addArguments("--disable-dev-shm-usage");
            	options.addArguments("--disable-gpu");
            	options.addArguments("--window-size=1920,1080");

            	driver = new ChromeDriver(options);
            	driver.get(url);

                status = executor.executeTestCase(driver, testCase);

                if (status == null || status.isBlank()) {
                    status = "ERROR";
                    detail = "Executor returned an empty result.";
                }

            } catch (Exception e) {
                status = "ERROR";
                detail = safe(e.getMessage());

                if (detail.isBlank()) {
                    detail = e.getClass().getSimpleName();
                }

                System.err.println(
                        testCase.getTestCaseId() + ": " + detail
                );

            } finally {
                if (driver != null) {
                    try {
                        driver.quit();
                    } catch (Exception ignored) {
                        // Continue reporting even if browser cleanup fails.
                    }
                }
            }

            switch (status) {
                case "PASS":
                    passed++;
                    break;

                case "FAIL":
                    failed++;
                    break;

                case "UNSUPPORTED":
                    unsupported++;
                    break;

                default:
                    status = "ERROR";
                    errors++;

                    if (detail.isBlank()) {
                        detail = "Execution failed; check the Eclipse Console.";
                    }
                    break;
            }

            String testId = testCase.getTestCaseId();
            String testName = testCase.getTestCaseName();

            results.add(
            	    "{\"id\":\"" + jsonEscape(testId) + "\","
            	    + "\"name\":\"" + jsonEscape(testName) + "\","
            	    + "\"input\":\"" + jsonEscape(testCase.getTestData()) + "\","
            	    + "\"expectedResult\":\"" + jsonEscape(testCase.getExpectedResult()) + "\","
            	    + "\"actualResult\":\"" + jsonEscape(detail == null || detail.isEmpty() ? status : detail) + "\","
            	    + "\"result\":\"" + jsonEscape(status) + "\","
            	    + "\"detail\":\"" + jsonEscape(detail) + "\"}"
            	);
            System.out.println("DEBUG: Test completed. Status = " + status);
        }

        String reportMessage;

        try {
            reportMessage = writeCsvReport(testCases, results);
            System.out.println("DEBUG: CSV report saved.");
        } catch (IOException e) {
            reportMessage = "Report could not be saved: "
                    + safe(e.getMessage());
        }

        return "{"
                + "\"message\":\"Scan completed.\","
                + "\"totalCount\":" + testCases.size() + ","
                + "\"passedCount\":" + passed + ","
                + "\"failedCount\":" + failed + ","
                + "\"errorCount\":" + errors + ","
                + "\"unsupportedCount\":" + unsupported + ","
                + "\"reportMessage\":\"" + jsonEscape(reportMessage) + "\","
                + "\"results\":[" + String.join(",", results) + "]"
                + "}";
    }

    private static boolean isAllowedUrl(String value) {

        if (value == null || value.isBlank()) {
            return false;
        }

        try {
            URI uri = URI.create(value);
            String scheme = uri.getScheme();

            if (scheme == null) {
                return false;
            }

            if ("http".equalsIgnoreCase(scheme)
                    || "https".equalsIgnoreCase(scheme)) {
                return uri.getHost() != null
                        && !uri.getHost().isBlank();
            }

            if ("file".equalsIgnoreCase(scheme)) {
                Path path = Paths.get(uri);
                return Files.isRegularFile(path);
            }

            return false;

        } catch (Exception e) {
            return false;
        }
    }


private static String writeCsvReport(
        List<TestCase> testCases,
        List<String> results) throws IOException {

    Path report = Paths.get(
            "src/main/reports/execution-report.csv"
    );

    Files.createDirectories(report.getParent());

    int passed = 0;
    int failed = 0;
    int errors = 0;
    int unsupported = 0;

    // Count each test result.
    for (String resultJson : results) {
        String status = extractJsonValue(resultJson, "result");

        switch (status.toUpperCase()) {
            case "PASS":
                passed++;
                break;
            case "FAIL":
                failed++;
                break;
            case "ERROR":
                errors++;
                break;
            case "UNSUPPORTED":
                unsupported++;
                break;
            default:
                break;
        }
    }

    int total = testCases.size();

    double passPercentage = total == 0
            ? 0.0
            : (passed * 100.0) / total;

    StringBuilder csv = new StringBuilder();

    // Execution summary.
    csv.append("TEST EXECUTION SUMMARY\n");
    csv.append("Total Tests,").append(total).append('\n');
    csv.append("Passed,").append(passed).append('\n');
    csv.append("Failed,").append(failed).append('\n');
    csv.append("Errors,").append(errors).append('\n');
    csv.append("Unsupported,").append(unsupported).append('\n');
    csv.append("Pass Percentage,")
            .append(String.format(
                    java.util.Locale.ROOT, "%.1f%%", passPercentage))
            .append("\n\n");

    // Detailed test results.
    csv.append(
            "Test Case Number,Description,Input,"
            + "Expected Result,Actual Result,Status\n"
    );

    for (int i = 0; i < testCases.size(); i++) {

        TestCase testCase = testCases.get(i);
        String resultJson = results.get(i);

        String status = extractJsonValue(resultJson, "result");
        String detail = extractJsonValue(resultJson, "detail");

        csv.append(csvEscape(testCase.getTestCaseId())).append(',')
                .append(csvEscape(testCase.getTestCaseName())).append(',')
                .append(csvEscape(testCase.getTestData())).append(',')
                .append(csvEscape(testCase.getExpectedResult())).append(',')
                .append(csvEscape(
                        detail == null || detail.isEmpty()
                                ? status : detail
                )).append(',')
                .append(csvEscape(status))
                .append('\n');
    }

    Files.writeString(
            report,
            csv.toString(),
            StandardCharsets.UTF_8
    );

    return "CSV saved to " + report.toAbsolutePath();
}

    private static String extractJsonValue(
            String json, String key) {

        String marker = "\"" + key + "\":\"";
        int start = json.indexOf(marker);

        if (start < 0) {
            return "";
        }

        start += marker.length();
        int end = json.indexOf('"', start);

        if (end < 0) {
            return "";
        }

        return json.substring(start, end)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    private static String csvEscape(String value) {
        String safeValue = safe(value);
        return "\"" + safeValue.replace("\"", "\"\"") + "\"";
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String jsonEscape(String value) {
        return safe(value)
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static void sendJson(
            HttpExchange exchange, int status, String body)
            throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
        );

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static void sendText(
            HttpExchange exchange, int status, String body)
            throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8"
        );

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
