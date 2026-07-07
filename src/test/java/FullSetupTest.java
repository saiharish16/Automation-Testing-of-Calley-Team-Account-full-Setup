import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pompages.AgentPage;
import pompages.CSVUploadPage;
import pompages.DashboardPage;
import pompages.LoginPage;

import java.time.Duration;
import java.util.Properties;

/**
 * End-to-end Calley Teams account setup flow:
 * Login -> Add Agent -> Upload CSV via Call List > Power Import.
 *
 * Uses @BeforeClass/@AfterClass (rather than BaseClass's per-method
 * lifecycle) because all three steps must run in the SAME browser
 * session to preserve the logged-in state. Test methods run in a fixed
 * order via dependsOnMethods so a failure in an earlier step skips
 * (rather than falsely fails/passes) later steps.
 */
public class FullSetupTest {

    private WebDriver driver;
    private Properties prop;

    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private AgentPage agentPage;
    private CSVUploadPage csvUploadPage;

    @BeforeClass
    public void setUp() {
        prop = BaseClass.loadProperties();

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);

        int implicitWait = Integer.parseInt(prop.getProperty("implicit.wait.seconds", "10"));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));

        loginPage = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        agentPage = new AgentPage(driver);
        csvUploadPage = new CSVUploadPage(driver);
    }

    @Test(priority = 1, description = "Login with valid credentials")
    public void testLogin() {
        loginPage.navigateTo(prop.getProperty("app.loginUrl"));
        loginPage.login(prop.getProperty("login.email"), prop.getProperty("login.password"));

        Assert.assertTrue(loginPage.isLoginSuccessful(),
                "Login did not succeed - dashboard indicator not found.");
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
                "Dashboard page did not load after login.");
    }

    @Test(priority = 2, dependsOnMethods = "testLogin", description = "Add a new agent")
    public void testAddAgent() {
        dashboardPage.goToAgentsPage();

        agentPage.addAgent(
                prop.getProperty("agent.name"),
                prop.getProperty("agent.email"),
                prop.getProperty("agent.phone"),
                prop.getProperty("agent.password"),
                prop.getProperty("agent.role")
        );

        Assert.assertTrue(agentPage.isAgentAddedSuccessfully(),
                "Expected a success message after adding the agent, but none was found.");
        Assert.assertTrue(agentPage.isAgentPresentInList(prop.getProperty("agent.name")),
                "Newly added agent was not found in the agent list.");
    }

    @Test(priority = 3, dependsOnMethods = "testAddAgent", description = "Upload CSV list via Power Import")
    public void testCsvUpload() {
        dashboardPage.goToPowerImport();

        String[] fieldMapping = prop.getProperty("csv.fieldMapping").split(",");

        csvUploadPage.uploadListWithMapping(
                prop.getProperty("csv.listName"),
                prop.getProperty("csv.agentToAssign"),
                prop.getProperty("csv.filePath"),
                fieldMapping
        );

        Assert.assertTrue(csvUploadPage.isImportSuccessful(),
                "Expected a success message after importing the CSV list, but none was found.");
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
