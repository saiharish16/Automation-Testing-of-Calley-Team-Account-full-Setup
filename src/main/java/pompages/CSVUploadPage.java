package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;

/**
 * Page Object for Call List > Power Import (CSV upload) flow.
 * NOTE: Locators are PLACEHOLDERS - replace with real ones once the
 * application DOM is available. Field-mapping UI in particular varies a
 * lot between apps (drag/drop, per-column dropdowns, etc.) so the
 * mapDynamicField() method will likely need the most adjustment.
 */
public class CSVUploadPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By listNameField = By.id("listName");
    private final By agentMultiSelect = By.id("agentSelect");
    // <input type="file"> - usually can be hidden, sendKeys still works
    private final By fileInput = By.xpath("//input[@type='file']");

    // Field mapping screen: each mapping row has a csv-column label and a
    // dropdown to choose the destination system field.
    private final By mappingRowsContainer = By.xpath("//div[contains(@class,'field-mapping-row')]");

    private final By importButton = By.xpath("//button[contains(text(),'Import')]");
    private final By importSuccessMessage = By.xpath("//div[contains(@class,'success') or contains(@class,'alert-success')]");

    public CSVUploadPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void enterListName(String listName) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(listNameField));
        el.clear();
        el.sendKeys(listName);
    }

    /**
     * Selects one or more agents from a multi-select dropdown.
     * Adjust if the UI uses checkboxes/tags instead of a native <select>.
     */
    public void selectAgent(String agentName) {
        WebElement dropdown = driver.findElement(agentMultiSelect);
        new Select(dropdown).selectByVisibleText(agentName);
    }

    /**
     * Uploads the CSV file by sending the absolute path to the file input.
     * No native file dialog is used - Selenium sendKeys handles this
     * directly against the <input type="file"> element.
     */
    public void uploadCsvFile(String relativeOrAbsolutePath) {
        File csvFile = new File(relativeOrAbsolutePath);
        WebElement input = driver.findElement(fileInput);
        input.sendKeys(csvFile.getAbsolutePath());
    }

    /**
     * Maps a single CSV column to a destination system field.
     * Expects a mapping row structure like:
     * <div class="field-mapping-row" data-column="Name">
     *     <select>...</select>
     * </div>
     * Adjust the inner XPath to match the real markup.
     */
    public void mapField(String csvColumnName, String systemFieldName) {
        By rowLocator = By.xpath(
                "//div[contains(@class,'field-mapping-row') and @data-column='" + csvColumnName + "']//select");
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(rowLocator));
        new Select(dropdown).selectByVisibleText(systemFieldName);
    }

    /**
     * Applies a full set of column->field mappings.
     *
     * @param mapping array of "csvColumn:systemField" pairs, e.g.
     *                {"Name:Contact Name", "Phone:Phone Number"}
     */
    public void mapAllFields(String[] mapping) {
        for (String pair : mapping) {
            String[] parts = pair.split(":");
            if (parts.length == 2) {
                mapField(parts[0].trim(), parts[1].trim());
            }
        }
    }

    public void clickImport() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(importButton));
        btn.click();
    }

    public boolean isImportSuccessful() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(importSuccessMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Convenience method that runs the whole Power Import flow end to end.
     */
    public void uploadListWithMapping(String listName, String agentName,
                                       String csvFilePath, String[] fieldMapping) {
        enterListName(listName);
        selectAgent(agentName);
        uploadCsvFile(csvFilePath);
        mapAllFields(fieldMapping);
        clickImport();
    }
}
