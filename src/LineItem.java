
public class LineItem {
    public final int orderKey;
    public final int supplierKey;
    public final double extendedPrice;
    public final double discount;

    public LineItem(int orderKey, int supplierKey, double extendedPrice, double discount) {
        this.orderKey = orderKey;
        this.supplierKey = supplierKey;
        this.extendedPrice = extendedPrice;
        this.discount = discount;
    }

    @Override
    public String toString() {
        return "LineItem{orderKey=" + orderKey + ", supplierKey=" + supplierKey +
               ", extendedPrice=" + extendedPrice + ", discount=" + discount + "}";
    }
}

