package pageObjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import utility.Perform;

public class LoginUser extends Perform {

    public void acceptCookies(String text) {
        Locator cookiesLocator = getPage().getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(text).setExact(true));
        if (cookiesLocator.isVisible()) {
            cookiesLocator.click();
        }
    }

    public void selectHttpOption(String option) {
        Locator httpSelector = getPage().locator("#schemes");
        httpSelector.selectOption(option);
    }

    public String getHttpSelectedValue() {
        Locator httpSelector = getPage().locator("#schemes");
        return httpSelector.inputValue();
    }

    public void clickOnFirstButtonByText(String text) {
        getPage().getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(text)).first().click();
    }

    public LoginUser enterUserName(String placeholder, String userName) {
        getPage().getByPlaceholder(placeholder).fill(userName);
        return this;
    }

    public String getResponse() {
        return getPage().locator("div").filter(new Locator.FilterOptions().setHas(getPage().locator("> h5:has-text('Response body')"))).locator("pre > code").textContent();
    }

}
