
public class Supplier {
    public final int supplierKey;
    public final int nationKey;

    public Supplier(int supplierKey, int nationKey) {
        this.supplierKey = supplierKey;
        this.nationKey = nationKey;
    }

    @Override
    public String toString() {
        return "Supplier{supplierKey=" + supplierKey + ", nationKey=" + nationKey + "}";
    }
}

