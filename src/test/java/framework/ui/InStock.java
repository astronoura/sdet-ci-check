package framework.ui;

import framework.api.ApiSpecs;
import framework.api.ProductsApi;
import framework.api.model.ProductResponse;

import java.util.List;

/** Picks products for UI tests at run time: the shop's stock changes, and it isn't ours. */
public final class InStock {
    private InStock() {
    }

    public static List<String> firstPage(int howMany) {
        List<String> names = ProductsApi.asPage(new ProductsApi(ApiSpecs.shop()).page(1)).data().stream()
                .filter(ProductResponse::inStock)
                .map(ProductResponse::name)
                .limit(howMany)
                .toList();
        if (names.size() < howMany) {
            throw new IllegalStateException("Only " + names.size() + " products in stock on page 1, need " + howMany);
        }
        return names;
    }
}
