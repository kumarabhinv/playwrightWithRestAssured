package utility;

import io.restassured.path.json.JsonPath;

public class Perform extends Base {

    private static JsonPath setJson(String jsonResponse) {
        return new JsonPath(jsonResponse);
    }

    public static String jsonResponse(String jsonResponse, String findJsonValue) {
        return setJson(jsonResponse).get(findJsonValue);
    }

}
