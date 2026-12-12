package framework.data;

import framework.checks.ListChecks;

import java.util.Comparator;
import java.util.List;

/** Strategy: each option carries the rule its result must follow. */
public enum SortOption {
    NAME_A_TO_Z("name,asc", Comparator.comparing(Product::name)),
    NAME_Z_TO_A("name,desc", Comparator.comparing(Product::name).reversed()),
    PRICE_LOW_TO_HIGH("price,asc", Comparator.comparing(Product::price)),
    PRICE_HIGH_TO_LOW("price,desc", Comparator.comparing(Product::price).reversed());

    private final String value;
    private final Comparator<Product> order;

    SortOption(String value, Comparator<Product> order) {
        this.value = value;
        this.order = order;
    }

    public String value() {
        return value;
    }

    public boolean isSorted(List<Product> products) {
        return ListChecks.isSorted(products, order);
    }
}
