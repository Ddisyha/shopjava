import java.util.*;

public class Product {
    private String name;
    private String description;
    private double price;
    private int stock;
    private String category;
    private List<Integer> ratings = new ArrayList<>();

    public Product(String name, String description, double price, int stock, String category) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
    }


    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public String getCategory() { return category; }

    // Работа со складом
    public void reduceStock(int quantity) {
        if (quantity <= stock) {
            stock -= quantity;
        }
    }

    public void addStock(int quantity) {
        stock += quantity;
    }

    // Рейтинг
    public void addRating(int rating) {
        if (rating >= 1 && rating <= 5) {
            ratings.add(rating);
        }
    }

    public double getAverageRating() {
        if (ratings.isEmpty()) return 0;
        double sum = 0;
        for (int rating : ratings) {
            sum += rating;
        }
        return Math.round((sum / ratings.size()) * 10.0) / 10.0;
    }

    public int getRatingCount() {
        return ratings.size();
    }

    // Проверка на наличие
    public boolean isAvailable() {
        return stock > 0;
    }
}