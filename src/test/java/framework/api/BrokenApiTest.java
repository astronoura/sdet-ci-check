package framework.api;

import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;

public class BrokenApiTest {
    @Test(groups = "api")
    public void totalIsWrongOnPurpose() {
        new ProductsApi(ApiSpecs.shop()).page(1).then().body("total", equalTo(51));
    }
}
