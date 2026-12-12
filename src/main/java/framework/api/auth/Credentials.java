package framework.api.auth;

public record Credentials(String email, String password) {
    @Override
    public String toString() {
        return "Credentials[" + email + ", password hidden]";
    }
}
