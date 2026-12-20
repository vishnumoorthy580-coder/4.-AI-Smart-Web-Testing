
package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WebElementInfo {

    private String tagName;
    private String type;
    private String id;
    private String name;
    private String text;
    private String placeholder;
    private String ariaLabel;
    private String href;
    private String locatorType;
    private String locator;
    private String action;
    private String inputType;

    private boolean required;
    private int minLength;
    private int maxLength;
    private String pattern;

    private List<String> dropdownOptions;

    // New properties
    private String label;
    private boolean disabled;
    private boolean readOnly;

    // Backward-compatible constructor (9 parameters)
    public WebElementInfo(
            String tagName,
            String type,
            String id,
            String name,
            String text,
            String placeholder,
            String locatorType,
            String locator,
            String action) {

        this(
                tagName,
                type,
                id,
                name,
                text,
                placeholder,
                locatorType,
                locator,
                action,
                "",
                false,
                -1,
                -1,
                "",
                Collections.emptyList(),
                "",
                "",
                "",
                false,
                false
        );
    }

    // Existing extended constructor (17 parameters)
    public WebElementInfo(
            String tagName,
            String type,
            String id,
            String name,
            String text,
            String placeholder,
            String locatorType,
            String locator,
            String action,
            String inputType,
            boolean required,
            int minLength,
            int maxLength,
            String pattern,
            List<String> dropdownOptions,
            String ariaLabel,
            String href) {

        this(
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
                "",
                false,
                false
        );
    }

    // New extended constructor (20 parameters)
    public WebElementInfo(
            String tagName,
            String type,
            String id,
            String name,
            String text,
            String placeholder,
            String locatorType,
            String locator,
            String action,
            String inputType,
            boolean required,
            int minLength,
            int maxLength,
            String pattern,
            List<String> dropdownOptions,
            String ariaLabel,
            String href,
            String label,
            boolean disabled,
            boolean readOnly) {

        this.tagName = tagName;
        this.type = type;
        this.id = id;
        this.name = name;
        this.text = text;
        this.placeholder = placeholder;
        this.locatorType = locatorType;
        this.locator = locator;
        this.action = action;
        this.inputType = inputType;

        this.required = required;
        this.minLength = minLength;
        this.maxLength = maxLength;
        this.pattern = pattern;

        this.dropdownOptions = dropdownOptions == null
                ? new ArrayList<>()
                : new ArrayList<>(dropdownOptions);

        this.ariaLabel = ariaLabel;
        this.href = href;

        this.label = label;
        this.disabled = disabled;
        this.readOnly = readOnly;
    }

    public String getTagName() {
        return tagName;
    }

    public String getType() {
        return type;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getText() {
        return text;
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public String getAriaLabel() {
        return ariaLabel;
    }

    public String getHref() {
        return href;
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

    public String getInputType() {
        return inputType;
    }

    public boolean isRequired() {
        return required;
    }

    public int getMinLength() {
        return minLength;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public String getPattern() {
        return pattern;
    }

    public List<String> getDropdownOptions() {
        return Collections.unmodifiableList(dropdownOptions);
    }

    // New getters
    public String getLabel() {
        return label;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public boolean isReadOnly() {
        return readOnly;
    }

    @Override
    public String toString() {

        return "WebElementInfo{" +
                "tagName='" + tagName + '\'' +
                ", type='" + type + '\'' +
                ", id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", text='" + text + '\'' +
                ", placeholder='" + placeholder + '\'' +
                ", ariaLabel='" + ariaLabel + '\'' +
                ", href='" + href + '\'' +
                ", locatorType='" + locatorType + '\'' +
                ", locator='" + locator + '\'' +
                ", action='" + action + '\'' +
                ", inputType='" + inputType + '\'' +
                ", required=" + required +
                ", minLength=" + minLength +
                ", maxLength=" + maxLength +
                ", pattern='" + pattern + '\'' +
                ", dropdownOptions=" + dropdownOptions +
                ", label='" + label + '\'' +
                ", disabled=" + disabled +
                ", readOnly=" + readOnly +
                '}';
    }
}
