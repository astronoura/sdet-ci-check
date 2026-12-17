package framework.data;

/** Builder: every field has a working default, and a test changes only what it is about. */
public record Customer(String email, String firstName, String lastName, Address address) {
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String email = TestData.uniqueEmail("guest");
        private String firstName = "Mona";
        private String lastName = "Tester";
        private Address address = Address.builder().build();

        private Builder() {
        }

        public Builder email(String email) { this.email = email; return this; }
        public Builder firstName(String firstName) { this.firstName = firstName; return this; }
        public Builder lastName(String lastName) { this.lastName = lastName; return this; }
        public Builder address(Address address) { this.address = address; return this; }

        public Customer build() {
            return new Customer(email, firstName, lastName, address);
        }
    }
}
