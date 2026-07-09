package swagger;

import io.qameta.allure.Allure;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginUser extends pageObjects.LoginUser {

    @Test
    public void login() {
        //Accept all cookies
        Allure.step("Accept all cookies");
        acceptCookies("Allow all cookies");

        //Verify if UI is open with correct title
        Allure.step("Verify if UI is open with correct title");
        Assert.assertEquals(getTitle(), "Swagger UI", "SWAGGER page not opened correctly.");

        //Select the HTTPS protocol
        Allure.step("Select the HTTPS protocol");
        selectHttpOption("https");

        //Validate if HTTPS has been selected
        Allure.step("Validate if HTTPS has been selected");
        Assert.assertEquals(getHttpSelectedValue(), "https", "HTTPS not selected.");

        //Scroll up to the element
        Allure.step("Scroll up to the element");
        scrollIntoViewByText("Get user by user name");

        //Click on the GET /user/{username} option
        Allure.step("Click on the GET /user/{username} option");
        clickOnFirstButtonByText("/user/{username}");

        //Enable the GET /user/{username} to get Password
        Allure.step("Enable the GET /user/{username} to get Password");
        clickItemByText("Try it out");

        //Enter username
        Allure.step("Enter username");
        enterUserName("username", getProperty("username"));

        //Click on execute
        Allure.step("Click on execute");
        clickOnFirstButtonByText("Execute");

        //Fetch the password using JsonPath
        String password = (jsonResponse(getResponse(), "password") == null) ? "Username deleted." : jsonResponse(getResponse(), "password").replaceAll("[a-zA-Z]", "*");
        Allure.step("Fetch the password using JsonPath", () -> {
            if (password.equals("Username deleted.")) {
                Assert.fail("Username has been deleted.");
            }
            System.out.println(password);
        });

        //Login using RestAssured
        Allure.step("Login using RestAssured");
        String response = jsonResponse(apiQueryGetResponseAsString("/user/login", "username", getProperty("username"), "password", password), "message");
        Assert.assertTrue(response.contains("logged in"), "Log in failed.");
        Allure.step("Response received is -> " + response);
        System.out.println(response);

    }

}
