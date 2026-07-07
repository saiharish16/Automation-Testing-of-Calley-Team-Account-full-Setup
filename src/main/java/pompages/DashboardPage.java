package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the post-login Dashboard, primarily used for
 * navigating to other sections of the app (Agents, Call List, etc.).
 * NOTE: Locators are PLACEHOLDERS - replace with real ones.
 */
public class DashboardPage {

    private WebDriver driver;
    private WebDriverWait wait;

    private final By agentsMenu = By.xpath("//a[contains(@href,'agents') or contains(text(),'Agents')]");
    private final By callListMenu = By.xpath("//a[contains(text(),'Call List')]");
    private final By powerImportSubMenu = By.xpath("//a[contains(text(),'Power Import')]");
    private final By dashboardHeader = By.xpath("//*[contains(@class,'dashboard-header')]");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public boolean isDashboardDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardHeader)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void goToAgentsPage() {
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(agentsMenu));
        menu.click();
    }

    /**
     * Navigates to Call List > Power Import as required for CSV upload.
     */
    public void goToPowerImport() {
        WebElement callList = wait.until(ExpectedConditions.elementToBeClickable(callListMenu));
        callList.click();
        WebElement powerImport = wait.until(ExpectedConditions.elementToBeClickable(powerImportSubMenu));
        powerImport.click();
    }
}
