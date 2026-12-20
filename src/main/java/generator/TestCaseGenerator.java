
package generator;

import models.TestCase;
import models.WebElementInfo;

import java.util.ArrayList;
import java.util.List;

public class TestCaseGenerator {

    public List<TestCase> generateTestCases(
            List<WebElementInfo> elements) {

        List<TestCase> testCases = new ArrayList<>();
        int id = 1;

        if (elements == null || elements.isEmpty()) {
            return testCases;
        }

        for (WebElementInfo element : elements) {

            if (element == null ||
                    element.getLocatorType() == null ||
                    element.getLocator() == null ||
                    element.getLocator().trim().isEmpty()) {
                continue;
            }

            String type = safe(element.getType()).toUpperCase();

            if (element.isDisabled()) {
                id = addTest(
                        testCases, element, id,
                        "Verify disabled field cannot be edited",
                        "Check that the disabled field rejects text entry and retains its original value.",
                        "VALIDATION", "HIGH",
                        "VERIFY_DISABLED", "BLOCKED_TEST"
                );
                continue;
            }

            if (element.isReadOnly()) {
                id = addTest(
                        testCases, element, id,
                        "Verify read-only field cannot be edited",
                        "Check that the read-only field rejects text entry and retains its original value.",
                        "VALIDATION", "HIGH",
                        "VERIFY_READONLY", "BLOCKED_TEST"
                );
                continue;
            }

            switch (type) {

                case "TEXTBOX":
                    id = addTextTests(testCases, element, id);
                    break;

                case "PASSWORD":
                    id = addPasswordTests(testCases, element, id);
                    break;

                case "CHECKBOX":
                    id = addCheckboxTests(testCases, element, id);
                    break;

                case "RADIO BUTTON":
                    id = addRadioTests(testCases, element, id);
                    break;

                case "DROPDOWN":
                    id = addDropdownTests(testCases, element, id);
                    break;

                case "BUTTON":
                    id = addTest(
                            testCases, element, id,
                            "Verify button is enabled",
                            "Check whether the button is enabled.",
                            "FUNCTIONAL", "MEDIUM",
                            "VERIFY_ENABLED", ""
                    );
                    break;

                case "LINK":
                    id = addTest(
                            testCases, element, id,
                            "Verify link is enabled",
                            "Check whether the link is enabled without opening it.",
                            "FUNCTIONAL", "LOW",
                            "VERIFY_ENABLED", ""
                    );

                    if (element.getHref() != null
                            && !element.getHref().isBlank()) {

                        id = addTest(
                                testCases, element, id,
                                "Verify link destination exists",
                                "Check that the detected link has a destination.",
                                "ATTRIBUTE", "LOW",
                                "VERIFY_HREF", ""
                        );
                    }
                    break;

                default:
                    break;
            }
        }

        return testCases;
    }

    private int addTextTests(
            List<TestCase> tests,
            WebElementInfo element,
            int id) {

        String inputType = safe(element.getInputType()).toLowerCase();
        String sample = getSampleValue(inputType);

        int min = element.getMinLength();
        int max = element.getMaxLength();

        if (max > 0 && sample.length() > max) {
            sample = sample.substring(0, max);
        }

        if (min > 0 && sample.length() < min) {
            sample = sample + "A".repeat(min - sample.length());
        }

        id = addTest(
                tests, element, id,
                "Verify valid input entry",
                "Enter a representative value and verify it is retained.",
                "FUNCTIONAL", "MEDIUM",
                "ENTER_TEXT", sample
        );

        if (element.isRequired()) {
            id = addTest(
                    tests, element, id,
                    "Verify required field validation",
                    "Check that an empty required field is invalid.",
                    "VALIDATION", "HIGH",
                    "CHECK_INVALID_EMPTY", ""
            );
        }

        id = addMinLengthTest(tests, element, id, inputType);

        if (max > 0 && supportsMaxLength(inputType)) {
            String oversized = "A".repeat(Math.min(max + 5, 1000));

            id = addTest(
                    tests, element, id,
                    "Verify maximum input length",
                    "Check the configured maximum input length.",
                    "BOUNDARY", "MEDIUM",
                    "CHECK_MAX_LENGTH", oversized
            );
        }

        if (!safe(element.getPattern()).isBlank()) {

            id = addTest(
                    tests, element, id,
                    "Verify valid input pattern",
                    "Enter a representative value and check that it does not violate the declared pattern.",
                    "VALIDATION", "MEDIUM",
                    "CHECK_PATTERN_VALID", sample
            );

            id = addTest(
                    tests, element, id,
                    "Verify invalid character is rejected",
                    "Check whether the browser detects a value containing an invalid character.",
                    "VALIDATION", "HIGH",
                    "CHECK_PATTERN_INVALID", "test@123"
            );

            id = addTest(
                    tests, element, id,
                    "Verify short input violates pattern",
                    "Check whether the browser rejects a value shorter than the pattern requirement.",
                    "BOUNDARY", "HIGH",
                    "CHECK_PATTERN_INVALID", "ab"
            );

            id = addTest(
                    tests, element, id,
                    "Verify input pattern constraint",
                    "Check whether the field declares a pattern constraint.",
                    "ATTRIBUTE", "LOW",
                    "VERIFY_PATTERN", ""
            );
        }

        if ("email".equals(inputType)) {
            id = addEmailTests(tests, element, id);
        }

        return id;
    }

    private int addEmailTests(
            List<TestCase> tests,
            WebElementInfo element,
            int id) {

        id = addTest(
                tests, element, id,
                "Verify valid email format",
                "Enter a valid email address and check that the browser does not report a type mismatch.",
                "VALIDATION", "HIGH",
                "CHECK_EMAIL_VALID", "tester@example.com"
        );

        id = addTest(
                tests, element, id,
                "Verify invalid email format",
                "Enter an email address with a missing domain part and check that the browser detects a type mismatch.",
                "VALIDATION", "HIGH",
                "CHECK_EMAIL_INVALID", "tester@"
        );

        id = addTest(
                tests, element, id,
                "Verify email without at sign is invalid",
                "Enter an email address without an at sign and check that the browser detects a type mismatch.",
                "VALIDATION", "HIGH",
                "CHECK_EMAIL_INVALID", "tester.example.com"
        );

        return id;
    }

    private int addPasswordTests(
            List<TestCase> tests,
            WebElementInfo element,
            int id) {

        String sample = "Sample@12345";

        int min = element.getMinLength();
        int max = element.getMaxLength();

        if (max > 0 && sample.length() > max) {
            sample = sample.substring(0, max);
        }

        if (min > 0 && sample.length() < min) {
            sample = sample + "A".repeat(min - sample.length());
        }

        id = addTest(
                tests, element, id,
                "Verify password field accepts input",
                "Enter a representative password without submitting the form.",
                "FUNCTIONAL", "MEDIUM",
                "ENTER_TEXT", sample
        );

        if (element.isRequired()) {
            id = addTest(
                    tests, element, id,
                    "Verify required password validation",
                    "Check whether an empty required password is invalid.",
                    "VALIDATION", "HIGH",
                    "CHECK_INVALID_EMPTY", ""
            );
        }

        id = addMinLengthTest(
                tests, element, id, "password"
        );

        return id;
    }

    private int addMinLengthTest(
            List<TestCase> tests,
            WebElementInfo element,
            int id,
            String inputType) {

        int min = element.getMinLength();

        if (min <= 1 || !supportsMinLength(inputType)) {
            return id;
        }

        String shortValue = "A".repeat(Math.min(min - 1, 1000));

        return addTest(
                tests, element, id,
                "Verify minimum input length",
                "Check that an input shorter than the configured minimum length is rejected.",
                "BOUNDARY", "HIGH",
                "CHECK_MIN_LENGTH", shortValue
        );
    }

    // Generate checkbox availability, check and uncheck tests.
    private int addCheckboxTests(
            List<TestCase> tests,
            WebElementInfo element,
            int id) {

        id = addTest(
                tests, element, id,
                "Verify checkbox is enabled",
                "Check whether the checkbox is visible and enabled.",
                "FUNCTIONAL", "MEDIUM",
                "VERIFY_ENABLED", ""
        );

        id = addTest(
                tests, element, id,
                "Verify checkbox can be selected",
                "Select the checkbox and verify that it becomes checked.",
                "FUNCTIONAL", "MEDIUM",
                "CHECKBOX_CHECK", ""
        );

        id = addTest(
                tests, element, id,
                "Verify checkbox can be deselected",
                "Deselect the checkbox and verify that it becomes unchecked.",
                "FUNCTIONAL", "MEDIUM",
                "CHECKBOX_UNCHECK", ""
        );

        return id;
    }

    // Generate radio selection and group exclusivity tests.
    private int addRadioTests(
            List<TestCase> tests,
            WebElementInfo element,
            int id) {

        id = addTest(
                tests, element, id,
                "Verify radio button is enabled",
                "Check whether the radio button is visible and enabled.",
                "FUNCTIONAL", "MEDIUM",
                "VERIFY_ENABLED", ""
        );

        id = addTest(
                tests, element, id,
                "Verify radio button selection",
                "Select this radio button and verify that it is selected and exactly one option in its named group is selected.",
                "FUNCTIONAL", "HIGH",
                "SELECT_RADIO", ""
        );

        return id;
    }

    // Generate dropdown availability, existence, selection and text tests.
    private int addDropdownTests(
            List<TestCase> tests,
            WebElementInfo element,
            int id) {

        id = addTest(
                tests, element, id,
                "Verify dropdown is enabled",
                "Check whether the dropdown is enabled.",
                "FUNCTIONAL", "MEDIUM",
                "VERIFY_ENABLED", ""
        );

        List<String> options = element.getDropdownOptions();

        if (options == null || options.isEmpty()) {
            return id;
        }

        for (String storedOption : options) {

            if (storedOption == null || storedOption.isBlank()) {
                continue;
            }

            int separatorIndex = storedOption.indexOf("||");

            String optionValue;
            String optionLabel;

            if (separatorIndex >= 0) {
                optionValue = storedOption.substring(
                        0, separatorIndex).trim();

                optionLabel = storedOption.substring(
                        separatorIndex + 2).trim();

            } else {
                optionValue = storedOption.trim();
                optionLabel = optionValue;
            }

            // Ignore placeholder options with empty values.
            if (optionValue.isBlank()) {
                continue;
            }

            if (optionLabel.isBlank()) {
                optionLabel = optionValue;
            }

            // Test 1: Verify that the option exists.
            id = addTest(
                    tests, element, id,
                    "Verify dropdown option exists - " + optionLabel,
                    "Verify that the dropdown contains the option: "
                            + optionLabel,
                    "FUNCTIONAL", "LOW",
                    "VERIFY_OPTION_EXISTS", optionValue
            );

            // Test 2: Select the option and verify its value.
            id = addTest(
                    tests, element, id,
                    "Verify dropdown selection - " + optionLabel,
                    "Select the dropdown option and verify its selected value.",
                    "FUNCTIONAL", "MEDIUM",
                    "SELECT_DROPDOWN_OPTION", optionValue
            );

            // Test 3: Independently select the option and verify visible text.
            id = addTest(
                    tests, element, id,
                    "Verify selected dropdown text - " + optionLabel,
                    "Select the dropdown option and verify its visible selected text.",
                    "FUNCTIONAL", "MEDIUM",
                    "VERIFY_SELECTED_OPTION_TEXT",
                    optionValue + "||" + optionLabel
            );
        }

        return id;
    }

    private int addTest(
            List<TestCase> tests,
            WebElementInfo element,
            int id,
            String name,
            String description,
            String testType,
            String priority,
            String action,
            String testData) {

        String elementName = safe(element.getText());

        if (elementName.isBlank()) {
            elementName = safe(element.getName());
        }

        if (elementName.isBlank()) {
            elementName = safe(element.getId());
        }

        if (elementName.isBlank()) {
            elementName = safe(element.getTagName());
        }

        String testName = elementName.isBlank()
                ? name
                : name + " - " + elementName;

        String expectedResult;

        switch (action) {

            case "ENTER_TEXT":
                expectedResult =
                        "The field should accept and retain the entered value.";
                break;

            case "CHECK_INVALID_EMPTY":
                expectedResult =
                        "The empty required field should be invalid.";
                break;

            case "CHECK_MIN_LENGTH":
                expectedResult =
                        "The browser should reject a value shorter than the configured minimum length.";
                break;

            case "CHECK_MAX_LENGTH":
                expectedResult =
                        "The entered value should not exceed the maximum length.";
                break;

            case "CHECK_PATTERN_VALID":
                expectedResult =
                        "The entered value should not violate the declared input pattern.";
                break;

            case "CHECK_PATTERN_INVALID":
                expectedResult =
                        "The browser should detect a pattern mismatch for the entered value.";
                break;

            case "CHECK_EMAIL_VALID":
                expectedResult =
                        "The browser should accept the valid email format without a type mismatch.";
                break;

            case "CHECK_EMAIL_INVALID":
                expectedResult =
                        "The browser should detect a type mismatch for the invalid email format.";
                break;

            case "VERIFY_DISABLED":
                expectedResult =
                        "The field should be disabled and should retain its original value after an edit attempt.";
                break;

            case "VERIFY_READONLY":
                expectedResult =
                        "The field should be read-only and should retain its original value after an edit attempt.";
                break;

            case "CHECKBOX_CHECK":
                expectedResult =
                        "The checkbox should become selected.";
                break;

            case "CHECKBOX_UNCHECK":
                expectedResult =
                        "The checkbox should become unselected.";
                break;

            case "SELECT_RADIO":
                expectedResult =
                        "The radio button should be selected and exactly one option in its named group should be selected.";
                break;

            case "VERIFY_ENABLED":
                expectedResult =
                        "The element should be visible and enabled.";
                break;

            case "VERIFY_HREF":
                expectedResult =
                        "The link should have a non-empty destination.";
                break;

            case "VERIFY_PATTERN":
                expectedResult =
                        "The field should declare a pattern constraint.";
                break;

            case "VERIFY_OPTION_EXISTS":
                expectedResult =
                        "The specified dropdown option should exist and be selectable.";
                break;

            case "SELECT_DROPDOWN_OPTION":
                expectedResult =
                        "The specified dropdown option should be selected and its value should match the expected value.";
                break;

            case "VERIFY_SELECTED_OPTION_TEXT":
                expectedResult =
                        "The selected dropdown option should display the expected visible text.";
                break;

            default:
                expectedResult =
                        "The test action should behave as expected.";
                break;
        }

        TestCase testCase = new TestCase(
                String.format("TC%03d", id),
                testName,
                description,
                testType,
                priority,
                element.getLocatorType(),
                element.getLocator(),
                action,
                testData,
                expectedResult
        );

        tests.add(testCase);

        return id + 1;
    }

    private String getSampleValue(String inputType) {

        switch (inputType) {

            case "email":
                return "tester@example.com";

            case "url":
                return "https://example.com";

            case "number":
            case "range":
                return "12";

            case "tel":
                return "9876543210";

            case "date":
                return "2026-06-15";

            case "time":
                return "10:30";

            case "month":
                return "2026-06";

            case "week":
                return "2026-W25";

            case "datetime-local":
                return "2026-06-15T10:30";

            case "search":
            case "text":
            case "":
                return "TestSample";

            default:
                return "TestSample";
        }
    }

    private boolean supportsMinLength(String inputType) {

        return inputType.equals("text")
                || inputType.equals("search")
                || inputType.equals("tel")
                || inputType.equals("password")
                || inputType.equals("email")
                || inputType.equals("url")
                || inputType.equals("textarea")
                || inputType.isBlank();
    }

    private boolean supportsMaxLength(String inputType) {

        return inputType.equals("text")
                || inputType.equals("search")
                || inputType.equals("tel")
                || inputType.equals("password")
                || inputType.equals("email")
                || inputType.equals("url")
                || inputType.equals("textarea")
                || inputType.isBlank();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
