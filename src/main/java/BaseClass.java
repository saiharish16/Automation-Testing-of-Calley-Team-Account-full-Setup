import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

/**
 * BaseClass
 * Handles WebDriver lifecycle (setup/teardown) and centralised test data
 * (loaded from data.properties). All Page Objects and Test classes
 * extend/use this class so there is a single source of truth for the
 * driver instance and configuration.
 */
public class BaseClass {

    protected WebDriver driver;
    protected static Properties prop;

    private static final String DATA_PROPERTIES_PATH =
            "src/main/resources/data.properties";

    /**
     * Loads data.properties once. Safe to call multiple times;
     * only reads from disk the first time.
     */
    public static Properties loadProperties() {
        if (prop == null) {
            prop = new Properties();
            try (FileInputStream fis = new FileInputStream(DATA_PROPERTIES_PATH)) {
                prop.load(fis);
            } catch (IOException e) {
                throw new RuntimeException(
                        "Unable to load data.properties from " + DATA_PROPERTIES_PATH, e);
            }
        }
        return prop;
    }

    @BeforeMethod
    public void setUp() {
        loadProperties();
        String browser = prop.getProperty("browser", "chrome").trim().toLowerCase();

        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver();
                break;
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--start-maximized");
                // Uncomment to run headless in CI:
                // options.addArguments("--headless=new");
                driver = new ChromeDriver(options);
                break;
        }

        int implicitWait = Integer.parseInt(
                prop.getProperty("implicit.wait.seconds", "10"));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().window().maximize();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected String getProp(String key) {
        return loadProperties().getProperty(key);
    }
}
