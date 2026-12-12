package framework.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PageResponse<T>(@JsonProperty("current_page") int currentPage,
                              @JsonProperty("last_page") int lastPage,
                              @JsonProperty("per_page") int perPage,
                              Integer from,
                              int total,
                              List<T> data) {
}
