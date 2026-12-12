package framework.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductResponse(String id, String name, BigDecimal price,
                              @JsonProperty("in_stock") boolean inStock,
                              NamedRef brand, NamedRef category) {
}
