package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the "Add Agent" page.
 * NOTE: Locators are PLACEHOLDERS - replace with real ones once the
 * application DOM is available.
 */
public class AgentPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By addAgentButton = By.xpath("//button[contains(text(),'Add Agent')]");
    private final By agentNameField = By.id("agentName");
    private final By agentEmailField = By.id("agentEmail");
    private final By agentPhoneField = By.id("agentPhone");
    private final By agentPasswordField = By.id("agentPassword");
    private final By agentRoleDropdown = By.id("agentRole");
    private final By saveAgentButton = By.xpath("//button[@type='submit' and contains(.,'Save')]");

    // Row/toast confirming the newly added agent appears in the list
    private final By agentAddedSuccessMessage = By.xpath("//div[contains(@class,'success') or contains(@class,'alert-success')]");
    private final By agentListTable = By.xpath("//table[contains(@class,'agent-list')]//td");

    public AgentPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void clickAddAgent() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(addAgentButton));
        btn.click();
    }

    public void enterAgentName(String name) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(agentNameField));
        el.clear();
        el.sendKeys(name);
    }

    public void enterAgentEmail(String email) {
        WebElement el = driver.findElement(agentEmailField);
        el.clear();
        el.sendKeys(email);
    }

    public void enterAgentPhone(String phone) {
        WebElement el = driver.findElement(agentPhoneField);
        el.clear();
        el.sendKeys(phone);
    }

    public void enterAgentPassword(String password) {
        WebElement el = driver.findElement(agentPasswordField);
        el.clear();
        el.sendKeys(password);
    }

    /**
     * Selects agent role from a native <select> dropdown.
     */
    public void selectAgentRole(String role) {
        WebElement dropdown = driver.findElement(agentRoleDropdown);
        new org.openqa.selenium.support.ui.Select(dropdown).selectByVisibleText(role);
    }

    public void clickSaveAgent() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(saveAgentButton));
        btn.click();
    }

    public boolean isAgentAddedSuccessfully() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(agentAddedSuccessMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Verifies the agent's name appears somewhere in the agent list table.
     */
    public boolean isAgentPresentInList(String agentName) {
        return driver.findElements(agentListTable).stream()
                .anyMatch(cell -> cell.getText().trim().equalsIgnoreCase(agentName.trim()));
    }

    public void addAgent(String name, String email, String phone, String password, String role) {
        clickAddAgent();
        enterAgentName(name);
        enterAgentEmail(email);
        enterAgentPhone(phone);
        enterAgentPassword(password);
        selectAgentRole(role);
        clickSaveAgent();
    }
}
