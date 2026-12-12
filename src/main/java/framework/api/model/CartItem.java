package framework.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CartItem(String id, int quantity, @JsonProperty("product_id") String productId, ProductResponse product) {
}
