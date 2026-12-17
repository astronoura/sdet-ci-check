package framework.api;

import framework.config.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.config.ConnectionConfig.connectionConfig;
import static io.restassured.config.LogConfig.logConfig;

public final class ApiSpecs {
    private ApiSpecs() {
    }

    public static RestAssuredConfig config() {
        return RestAssuredConfig.config()
                .objectMapperConfig(new ObjectMapperConfig(ObjectMapperType.JACKSON_2))
                .connectionConfig(connectionConfig().closeIdleConnectionsAfterEachResponse())
                .logConfig(logConfig()
                        .blacklistDefaultSensitiveHeaders()
                        .enableLoggingOfRequestAndResponseIfValidationFails());
    }

    public static RequestSpecification shop() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.get("apiUrl"))
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .setConfig(config())
                .addFilter(new AllureRestAssured())
                .build();
    }

    public static ResponseSpecification json() {
        return new ResponseSpecBuilder().expectContentType(ContentType.JSON).build();
    }
}
