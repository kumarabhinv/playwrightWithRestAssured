package utility;

import com.microsoft.playwright.*;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.*;
import java.io.*;
import java.util.Map;
import java.util.Properties;
import static io.restassured.RestAssured.given;

public class Base {

    private static final ThreadLocal<Playwright> playwrightThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Browser> browserThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> browserContextThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Page> pageThreadLocal = new ThreadLocal<>();
    private static final Properties properties = new Properties();


    @BeforeMethod
    public void setup() {
        loadProperties();
        playwrightThreadLocal.set(Playwright.create());
        browserThreadLocal.set(playwrightThreadLocal.get().chromium().launch(new BrowserType.LaunchOptions().setHeadless(false).setChannel("chrome")));
        browserContextThreadLocal.set(browserThreadLocal.get().newContext(new Browser.NewContextOptions().setBaseURL(getProperty("url"))));
        pageThreadLocal.set(browserContextThreadLocal.get().newPage());
        pageThreadLocal.get().navigate("/");
    }

    public static Page getPage() {
        return pageThreadLocal.get();
    }

    @AfterMethod
    public void cleanUp() {
        if (pageThreadLocal.get() != null) pageThreadLocal.get().close();
        if (browserContextThreadLocal.get() != null) browserContextThreadLocal.get().close();
        if (browserThreadLocal.get() != null) browserThreadLocal.get().close();
        if (playwrightThreadLocal.get() != null) playwrightThreadLocal.get().close();
        pageThreadLocal.remove();
        browserContextThreadLocal.remove();
        browserThreadLocal.remove();
        playwrightThreadLocal.remove();
    }

    private RequestSpecification givenAllureConfig() {
        return given().filter(new AllureRestAssured());
    }

    private RequestSpecification apiRequestSpecification() {
        return RestAssured.given().baseUri(getProperty("url")).basePath("/v2");
    }

    private RequestSpecification apiQueryRequestSpecification(String queryParam, String queryParamValue) {
        return RestAssured.given().baseUri(getProperty("url")).basePath("/v2").queryParam(queryParam, queryParamValue);
    }

    private RequestSpecification apiQueryRequestSpecification(String queryParam, String queryParamValue, String queryParam1, String queryParamValue1) {
        return RestAssured.given().baseUri(getProperty("url")).basePath("/v2").queryParam(queryParam, queryParamValue).queryParam(queryParam1, queryParamValue1);
    }

    private RequestSpecification apiPathRequestSpecification(String pathParam, String pathParamValue) {
        return RestAssured.given().baseUri(getProperty("url")).basePath("/v2").pathParam(pathParam, pathParamValue);
    }

    private RequestSpecification apiGiven() {
        return givenAllureConfig().spec(apiRequestSpecification());
    }

    private RequestSpecification apiQueryGiven(String queryParam, String queryParamValue) {
        return givenAllureConfig().spec(apiQueryRequestSpecification(queryParam, queryParamValue));
    }

    private RequestSpecification apiQueryGiven(String queryParam, String queryParamValue, String queryParam1, String queryParamValue1) {
        return givenAllureConfig().spec(apiQueryRequestSpecification(queryParam, queryParamValue, queryParam1, queryParamValue1));
    }

    private RequestSpecification apiPathGiven(String pathParam, String pathParamValue) {
        return givenAllureConfig().spec(apiPathRequestSpecification(pathParam, pathParamValue));
    }

    private Response apiWhenGet(String getPath) {
        return apiGiven().when().get(getPath);
    }

    private Response apiQueryWhenGet(String getPath, String queryParam, String queryParamValue) {
        return apiQueryGiven(queryParam, queryParamValue).when().get(getPath);
    }

    private Response apiQueryWhenGet(String getPath, String queryParam, String queryParamValue, String queryParam1, String queryParamValue1) {
        return apiQueryGiven(queryParam, queryParamValue, queryParam1, queryParamValue1).when().get(getPath);
    }

    private Response apiPathWhenGet(String getPath, String pathParam, String pathParamValue) {
        return apiPathGiven(pathParam, pathParamValue).when().get(getPath);
    }

    private Response apiWhenPost(String postPath) {
        return apiGiven().when().post(postPath);
    }

    public Object apiGetPojoResponse(String getPath, Class pojo) {
        return apiWhenGet(getPath).then().extract().as(pojo);
    }

    public String apiGetStringResponse(String getPath) {
        return apiWhenGet(getPath).then().extract().asString();
    }

    public Map apiGetMapResponse(String getPath) {
        return apiWhenGet(getPath).then().extract().as(Map.class);
    }

    public ValidatableResponse apiQueryGetResponse(String getPath, String queryParam, String queryParamValue) {
        return apiQueryWhenGet(getPath, queryParam, queryParamValue).then();
    }

    public String apiQueryGetResponseAsString(String getPath, String queryParam, String queryParamValue, String queryParam1, String queryParamValue1) {
        return apiQueryWhenGet(getPath, queryParam, queryParamValue, queryParam1, queryParamValue1).then().extract().asString();
    }

    public <T> T apiQueryGetResponseAsPojo(String getPath, String queryParam, String queryParamValue, String queryParam1, String queryParamValue1, Class<T> pojo) {
        return apiQueryWhenGet(getPath, queryParam, queryParamValue, queryParam1, queryParamValue1).then().extract().as(pojo);
    }

    public Map apiQueryGetResponseAsMap(String getPath, String queryParam, String queryParamValue, String queryParam1, String queryParamValue1) {
        return apiQueryWhenGet(getPath, queryParam, queryParamValue, queryParam1, queryParamValue1).then().extract().as(Map.class);
    }

    public ValidatableResponse apiPathGetResponse(String getPath, String pathParam, String pathParamValue) {
        return apiPathWhenGet(getPath, pathParam, pathParamValue).then();
    }

    public ValidatableResponse apiPostResponse(String postPath) {
        return apiWhenPost(postPath).then();
    }

    public String getTitle() {
        return getPage().title();
    }

    public Locator getByText(String text) {
        return getPage().getByText(text);
    }

    public void scrollIntoViewByText(String text) {
        getByText(text).scrollIntoViewIfNeeded();
    }

    public void clickItemByText(String text) {
        getByText(text).click();
    }

    private void loadProperties() {
        try (InputStream is = Base.class.getClassLoader().getResourceAsStream("automation.properties")) {
            if (is == null) throw new RuntimeException("automation.properties not found on classpath");
            properties.load(is);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getProperty(String propertyName) {
        return properties.getProperty(propertyName);
    }

}
