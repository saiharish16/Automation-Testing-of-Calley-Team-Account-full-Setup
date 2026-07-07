package pompages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the User Registration page.
 * NOTE: All By locators below are PLACEHOLDERS. Replace them with the
 * actual locators from the real Calley Teams registration page
 * (inspect via browser DevTools) once the application URL is available.
 */
public class RegistrationPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ---------- Locators (placeholders - update as needed) ----------
    private final By nameField = By.id("name");
    private final By emailField = By.id("email");
    private final By phoneField = By.id("phone");
    private final By passwordField = By.id("password");
    private final By confirmPasswordField = By.id("confirmPassword");
    private final By companyNameField = By.id("companyName");

    // Plan selection - e.g. a dropdown or a set of radio/card options
    private final By planDropdown = By.id("planSelect");
    private final By planOptionCalleyTeams = By.xpath("//div[@class='plan-card' and contains(., 'Calley Teams')]");

    private final By submitButton = By.xpath("//button[@type='submit']");
    private final By successMessage = By.xpath("//div[contains(@class,'success') or contains(@class,'alert-success')]");

    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void navigateTo(String url) {
        driver.get(url);
    }

    public void enterName(String name) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(nameField));
        el.clear();
        el.sendKeys(name);
    }

    public void enterEmail(String email) {
        WebElement el = driver.findElement(emailField);
        el.clear();
        el.sendKeys(email);
    }

    public void enterPhone(String phone) {
        WebElement el = driver.findElement(phoneField);
        el.clear();
        el.sendKeys(phone);
    }

    public void enterPassword(String password) {
        WebElement el = driver.findElement(passwordField);
        el.clear();
        el.sendKeys(password);
    }

    public void enterConfirmPassword(String confirmPassword) {
        WebElement el = driver.findElement(confirmPasswordField);
        el.clear();
        el.sendKeys(confirmPassword);
    }

    public void enterCompanyName(String companyName) {
        WebElement el = driver.findElement(companyNameField);
        el.clear();
        el.sendKeys(companyName);
    }

    /**
     * Selects "Calley Teams" as the plan. Implementation assumes a
     * clickable card/option; swap to a Select() call if it's a native
     * <select> dropdown instead.
     */
    public void selectCalleyTeamsPlan() {
        WebElement plan = wait.until(ExpectedConditions.elementToBeClickable(planOptionCalleyTeams));
        plan.click();
    }

    public void clickSubmit() {
        WebElement submit = wait.until(ExpectedConditions.elementToBeClickable(submitButton));
        submit.click();
    }

    public boolean isRegistrationSuccessful() {
        try {
            WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage));
            return msg.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Convenience method that fills out the whole form and submits it.
     */
    public void registerUser(String name, String email, String phone, String password,
                              String confirmPassword, String companyName) {
        enterName(name);
        enterEmail(email);
        enterPhone(phone);
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
        enterCompanyName(companyName);
        selectCalleyTeamsPlan();
        clickSubmit();
    }
}
