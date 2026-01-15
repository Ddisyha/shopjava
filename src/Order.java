import java.util.*;
import java.time.LocalDateTime;

public class Order {
    private static int nextId = 1;

    private int id;
    private User user;
    private List<OrderItem> items = new ArrayList<>();
    private LocalDateTime orderDate;
    private String status;
    private double totalPrice;

    public Order(User user) {
        this.id = nextId++;
        this.user = user;
        this.orderDate = LocalDateTime.now();
        this.status = "НОВЫЙ";
        this.totalPrice = 0;
    }

    public void addItem(Product product, int quantity) {
        //  есть ли уже такой товар в заказе
        for (OrderItem item : items) {
            if (item.getProduct().getName().equals(product.getName())) {
                item.increaseQuantity(quantity);
                calculateTotal();
                return;
            }
        }

        // Если его нету создаем его
        OrderItem newItem = new OrderItem(product, quantity);
        items.add(newItem);
        calculateTotal();
    }

    private void calculateTotal() {
        totalPrice = 0;
        for (OrderItem item : items) {
            totalPrice += item.getTotalPrice();
        }

        // Скидка на большое количество заказов
        if (getTotalQuantity() > 10) {
            totalPrice *= 0.9; // 10% скидка
        }
    }

    private int getTotalQuantity() {
        int total = 0;
        for (OrderItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }


    public int getId() { return id; }
    public User getUser() { return user; }
    public List<OrderItem> getItems() { return items; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public String getStatus() { return status; }
    public double getTotalPrice() { return totalPrice; }


    public void setStatus(String status) { this.status = status; }

    public void cancel() {
        this.status = "ОТМЕНЕН";
        // Возврат таваров
        for (OrderItem item : items) {
            item.getProduct().addStock(item.getQuantity());
        }
    }

    public void markAsDelivered() {
        this.status = "ДОСТАВЛЕН";
    }
}