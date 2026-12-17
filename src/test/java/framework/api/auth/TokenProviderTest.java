package framework.api.auth;


import org.junit.jupiter.api.Tag;
import framework.FrameworkException;
import framework.api.ApiSpecs;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class TokenProviderTest {
    private FakeShop shop;
    private RequestSpecification spec;
    private final Credentials tester = new Credentials(FakeShop.EMAIL, FakeShop.PASSWORD);

    @BeforeEach
    void start() throws Exception {
        shop = new FakeShop();
        spec = new RequestSpecBuilder().setBaseUri(shop.url()).setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON).setConfig(ApiSpecs.config()).build();
    }

    @AfterEach
    void stop() {
        shop.close();
    }

    @Test
    void logsInOnceForManyRequests() {
        TokenProvider tokens = new TokenProvider(spec);
        for (int i = 0; i < 3; i++) {
            given(spec).filter(new BearerToken(tokens, tester)).get("/users/me").then().statusCode(200);
        }
        assertEquals(1, shop.logins.get());
    }

    @Test
    void noTokenIs401AndAWrongRoleIs403() {
        given(spec).get("/users/me").then().statusCode(401);
        given(spec).filter(new BearerToken(new TokenProvider(spec), tester)).get("/users").then().statusCode(403);
    }

    @Test
    void aWrongPasswordFailsClearly() {
        TokenProvider tokens = new TokenProvider(spec);
        FrameworkException e = assertThrows(FrameworkException.class,
                () -> tokens.tokenFor(new Credentials(FakeShop.EMAIL, "wrong")));
        assertEquals("Login failed for tester@example.com: 401", e.getMessage());
        assertFalse(e.getMessage().contains("wrong"));
    }

    @Test
    void anExpiredTokenIsFetchedAgain() {
        TokenProvider tokens = new TokenProvider(spec);
        BearerToken auth = new BearerToken(tokens, tester);
        given(spec).filter(auth).get("/users/me").then().statusCode(200);
        shop.token = "a-new-token";
        given(spec).filter(auth).get("/users/me").then().statusCode(401);
        given(spec).filter(auth).get("/users/me").then().statusCode(200);
        assertEquals(2, shop.logins.get());
    }
}
