package framework;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import framework.data.Role;
import framework.data.User;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class JacksonChecks {
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Product(int id, String title, double price) { }

    @Test
    public void checks() throws Exception {
        ObjectMapper m = new ObjectMapper();
        String body = """
            {"data": [{"id": 1, "title": "Phone", "price": 9999.5, "stock": 3}], "total": 1}
            """;
        JsonNode root = m.readTree(body);
        List<Product> products = m.convertValue(root.path("data"), new TypeReference<List<Product>>() { });
        System.out.println("CONVERT: " + products);
        List<Product> direct = m.readValue("[{\"id\":2,\"title\":\"Cable\",\"price\":50,\"color\":\"red\"}]", new TypeReference<List<Product>>() { });
        System.out.println("TYPEREF: " + direct);
        System.out.println("TOTAL: " + root.path("total").asInt() + " FIRST: " + root.path("data").path(0).path("title").asText());
        User u = new User("Sara", "sara@example.com", Role.ADMIN, "Egypt", true);
        System.out.println("PRETTY:\n" + m.writerWithDefaultPrettyPrinter().writeValueAsString(u));
        Path out = Path.of("target", "user.json");
        Files.writeString(out, m.writeValueAsString(u));
        System.out.println("READBACK: " + m.readValue(Files.readString(out), User.class));
        ObjectMapper lenient = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        System.out.println("LENIENT: " + lenient.readValue("{\"name\":\"A\",\"email\":\"a@example.com\",\"role\":\"SELLER\",\"country\":\"Egypt\",\"active\":false,\"x\":1}", User.class));
        System.out.println("MISSING FIELD: " + m.readValue("{\"name\":\"A\"}", User.class));
    }
}
