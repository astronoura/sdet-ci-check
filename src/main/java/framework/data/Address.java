package framework.data;

public record Address(String country, String postalCode, String houseNumber, String street, String city, String state) {
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String country = "EG";
        private String postalCode = "11511";
        private String houseNumber = "12";
        private String street = "Tahrir Street";
        private String city = "Cairo";
        private String state = "Cairo";

        private Builder() {
        }

        public Builder country(String country) { this.country = country; return this; }
        public Builder postalCode(String postalCode) { this.postalCode = postalCode; return this; }
        public Builder houseNumber(String houseNumber) { this.houseNumber = houseNumber; return this; }
        public Builder street(String street) { this.street = street; return this; }
        public Builder city(String city) { this.city = city; return this; }
        public Builder state(String state) { this.state = state; return this; }

        public Address build() {
            return new Address(country, postalCode, houseNumber, street, city, state);
        }
    }
}
