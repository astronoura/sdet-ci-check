package shop;

import org.testng.annotations.Test;
import shop.api.NewUser;
import shop.api.ShopApi;

import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;
import static shop.db.ShopDb.one;

@Test(groups = {"api", "db"})
public class AccountTest {
    private final ShopApi api = new ShopApi();

    public void passwordIsSavedAsAHash() {
        NewUser user = NewUser.unique("hash");
        api.register(user).then().statusCode(201);
        Map<String, Object> row = one("SELECT password, role, enabled, failed_login_attempts FROM users WHERE email = ?", user.email());
        String saved = (String) row.get("password");
        assertNotEquals(saved, user.password(), "password saved as typed");
        assertTrue(saved.startsWith("$2y$"), "not a bcrypt hash: " + saved.substring(0, 4));
        assertEquals(row.get("role"), "user");
    }

    public void sameEmailTwiceIsRefused() {
        NewUser user = NewUser.unique("twice");
        api.register(user).then().statusCode(201);
        api.register(user).then().statusCode(409);
        assertEquals(((Number) one("SELECT COUNT(*) AS n FROM users WHERE email = ?", user.email()).get("n")).intValue(), 1);
    }

    public void threeWrongPasswordsLockTheAccount() {
        NewUser user = NewUser.unique("lock");
        api.register(user).then().statusCode(201);
        for (int i = 0; i < 3; i++) {
            api.login(user.email(), "Wrong-Pass-123!").then().statusCode(401);
        }
        api.login(user.email(), user.password()).then().statusCode(423);
        Map<String, Object> row = one("SELECT enabled, failed_login_attempts FROM users WHERE email = ?", user.email());
        assertEquals(((Number) row.get("failed_login_attempts")).intValue(), 3);
        System.out.println("A locked account's row: " + row);
    }
}
