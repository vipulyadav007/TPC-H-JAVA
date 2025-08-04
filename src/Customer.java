
public class Customer {
    public final int customerKey;
    public final int nationKey;

    public Customer(int customerKey, int nationKey) {
        this.customerKey = customerKey;
        this.nationKey = nationKey;
    }

    @Override
    public String toString() {
        return "Customer{customerKey=" + customerKey + ", nationKey=" + nationKey + "}";
    }
}

