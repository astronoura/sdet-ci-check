package shop.api;

import java.util.UUID;

/** A customer made for one test: a new email every time, and a password no data leak has seen. */
public record NewUser(String firstName, String lastName, String email, String password) {
    public static NewUser unique(String tag) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return new NewUser("Test", "Customer", tag + "-" + id + "@example.com", "Tq-" + id + "-Rk7!");
    }
}
