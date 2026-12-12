package framework.api;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class ShopAuthTest {
    @DataProvider
    public Object[][] privatePaths() {
        return new Object[][]{{"/users/me"}, {"/invoices"}, {"/favorites"}};
    }

    @Test(groups = "api", dataProvider = "privatePaths")
    public void noTokenIs401(String path) {
        given(ApiSpecs.shop()).get(path).then().spec(ApiSpecs.json()).statusCode(401)
                .body("message", equalTo("Unauthorized"));
    }

    @Test(groups = "api")
    public void aMadeUpTokenIs401() {
        given(ApiSpecs.shop()).auth().oauth2("made.up.token").get("/users/me").then().statusCode(401);
    }
}
