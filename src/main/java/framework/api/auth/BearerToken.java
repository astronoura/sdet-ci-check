package framework.api.auth;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class BearerToken implements Filter {
    private final TokenProvider tokens;
    private final Credentials user;

    public BearerToken(TokenProvider tokens, Credentials user) {
        this.tokens = tokens;
        this.user = user;
    }

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification response,
                           FilterContext context) {
        request.header("Authorization", "Bearer " + tokens.tokenFor(user));
        Response answer = context.next(request, response);
        if (answer.statusCode() == 401) {
            tokens.forget(user);
        }
        return answer;
    }
}
