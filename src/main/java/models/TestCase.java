package models;

public class TestCase {

    private String testCaseId;
    private String testCaseName;
    private String description;
    private String testType;
    private String priority;

    private String locatorType;
    private String locator;
    private String action;
    private String testData;
    private String expectedResult;

    public TestCase(
            String testCaseId,
            String testCaseName,
            String description,
            String testType,
            String priority,
            String locatorType,
            String locator,
            String action,
            String testData,
            String expectedResult) {

        this.testCaseId = testCaseId;
        this.testCaseName = testCaseName;
        this.description = description;
        this.testType = testType;
        this.priority = priority;
        this.locatorType = locatorType;
        this.locator = locator;
        this.action = action;
        this.testData = testData;
        this.expectedResult = expectedResult;
    }

    public String getTestCaseId() {
        return testCaseId;
    }

    public String getTestCaseName() {
        return testCaseName;
    }

    public String getDescription() {
        return description;
    }

    public String getTestType() {
        return testType;
    }

    public String getPriority() {
        return priority;
    }

    public String getLocatorType() {
        return locatorType;
    }

    public String getLocator() {
        return locator;
    }

    public String getAction() {
        return action;
    }

    public String getTestData() {
        return testData;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    @Override
    public String toString() {

        return "TestCase{" +
                "testCaseId='" + testCaseId + '\'' +
                ", testCaseName='" + testCaseName + '\'' +
                ", description='" + description + '\'' +
                ", testType='" + testType + '\'' +
                ", priority='" + priority + '\'' +
                ", locatorType='" + locatorType + '\'' +
                ", locator='" + locator + '\'' +
                ", action='" + action + '\'' +
                ", testData='" + testData + '\'' +
                ", expectedResult='" + expectedResult + '\'' +
                '}';
    }
}