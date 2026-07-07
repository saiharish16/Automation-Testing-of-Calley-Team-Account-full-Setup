import org.testng.Assert;
import org.testng.annotations.Test;
import pompages.RegistrationPage;

/**
 * Covers Section 1 of the assignment: User Registration.
 * Data-driven via data.properties (loaded through BaseClass).
 */
public class RegistrationTest extends BaseClass {

    @Test(description = "Register a new user and select the Calley Teams plan")
    public void testUserRegistration() {
        RegistrationPage registrationPage = new RegistrationPage(driver);

        registrationPage.navigateTo(getProp("app.registrationUrl"));

        registrationPage.registerUser(
                getProp("reg.name"),
                getProp("reg.email"),
                getProp("reg.phone"),
                getProp("reg.password"),
                getProp("reg.confirmPassword"),
                getProp("reg.companyName")
        );

        Assert.assertTrue(registrationPage.isRegistrationSuccessful(),
                "Expected a success message after submitting the registration form, but none was found.");
    }
}
