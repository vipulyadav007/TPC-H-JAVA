import java.time.LocalDate;


public class Order {
    public final int orderKey;
    public final int customerKey;
    public final LocalDate orderDate;

    public Order(int orderKey, int customerKey, LocalDate orderDate) {
        this.orderKey = orderKey;
        this.customerKey = customerKey;
        this.orderDate = orderDate;
    }

    @Override
    public String toString() {
        return "Order{orderKey=" + orderKey + ", customerKey=" + customerKey +
               ", orderDate=" + orderDate + "}";
    }
}
