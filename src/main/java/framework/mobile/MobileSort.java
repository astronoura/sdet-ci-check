package framework.mobile;

public enum MobileSort {
    NAME_UP("nameAscCL"), NAME_DOWN("nameDesCL"), PRICE_UP("priceAscCL"), PRICE_DOWN("priceDesCL");

    final String id;

    MobileSort(String id) {
        this.id = id;
    }
}
