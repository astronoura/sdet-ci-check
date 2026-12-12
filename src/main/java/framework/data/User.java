package framework.data;

public record User(String name, String email, Role role, String country, boolean active) {
    public User withEmail(String newEmail) {
        return new User(name, newEmail, role, country, active);
    }
}
