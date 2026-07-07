package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the Login page.
 * NOTE: Locators are PLACEHOLDERS - replace with real ones once the
 * application URL/DOM is available.
 */
public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By emailField = By.id("loginEmail");
    private final By passwordField = By.id("loginPassword");
    private final By loginButton = By.xpath("//button[@type='submit' and contains(.,'Login')]");
    private final By loginErrorMessage = By.xpath("//div[contains(@class,'error') or contains(@class,'alert-danger')]");

    // An element only visible after successful login (e.g. dashboard header)
    private final By dashboardIndicator = By.xpath("//*[contains(@class,'dashboard-header') or contains(text(),'Dashboard')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void navigateTo(String url) {
        driver.get(url);
    }

    public void enterEmail(String email) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(emailField));
        el.clear();
        el.sendKeys(email);
    }

    public void enterPassword(String password) {
        WebElement el = driver.findElement(passwordField);
        el.clear();
        el.sendKeys(password);
    }

    public void clickLogin() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        btn.click();
    }

    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }

    public boolean isLoginSuccessful() {
        try {
            WebElement indicator = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(dashboardIndicator));
            return indicator.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isErrorDisplayed() {
        try {
            return driver.findElement(loginErrorMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
