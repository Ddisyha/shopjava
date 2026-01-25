import java.util.*;

public class RecommendationService {
    
    private static final int MAX_RECOMMENDATIONS = 5;
    private static final double GOOD_RATING = 4.0;
    
    // ЗАКРЫТО, Только сбор истории 
    private static Set<String> getUserCategories(User user, List<Order> orders) {
        Set<String> categories = new HashSet<>();
        if (user == null || orders == null) return categories;
        
        for (Order order : orders) {
            if (order.getUser().getName().equals(user.getName())) {
                for (OrderItem item : order.getItems()) {
                    categories.add(item.getProduct().getCategory());
                }
            }
        }
        return categories;
    }
    
    public static List<Product> getRecommendations(List<Product> allProducts, User user, List<Order> orders) {
        return getRecommendations(allProducts, user, orders, "category");
    }
    
    // ЗАКРЫТ для изменений
    public static List<Product> getRecommendations(List<Product> allProducts, User user, List<Order> orders, 
                                                   String strategy) {
        List<Product> recommendations = new ArrayList<>();
        Set<String> userCategories = getUserCategories(user, orders);
        
        for (Product product : allProducts) {
            if (recommendations.size() >= MAX_RECOMMENDATIONS) break;
            
            boolean shouldAdd = false;
            
            //ОТКРЫТО для модификации через новый case
            switch (strategy) {
                case "category":
                    shouldAdd = userCategories.contains(product.getCategory()) && product.isAvailable();
                    break;
                case "rating":
                    shouldAdd = product.getAverageRating() >= GOOD_RATING && product.isAvailable();
                    break;
                case "cheap":
                    shouldAdd = product.getPrice() < 1000 && product.isAvailable();
                    break;
                // МОЖНО ДОБАВИТЬ НОВУЮ МОДИФИКАЦИЮ
                default:
                    shouldAdd = false;
            }
            
            if (shouldAdd) {
                recommendations.add(product);
            }
        }
        
        return recommendations;
    }
    
    // НОВЫЙ метод как модификация 
    public static List<Product> getCheapRecommendations(List<Product> allProducts, User user, 
                                                       List<Order> orders, double maxPrice) {
        // Используем основной метод с новой логикой
        List<Product> recommendations = new ArrayList<>();
        Set<String> userCategories = getUserCategories(user, orders);
        
        for (Product product : allProducts) {
            if (recommendations.size() >= MAX_RECOMMENDATIONS) break;
            
            // дешевые из любимых категорий
            if (userCategories.contains(product.getCategory()) && 
                product.getPrice() <= maxPrice && 
                product.isAvailable()) {
                recommendations.add(product);
            }
        }
        
        return recommendations;
    }
    
  
  public static void showRecommendations(User user, List<Product> products, List<Order> orders) {
    if (user == null || orders.isEmpty()) {
        System.out.println("\n=== ПОПУЛЯРНЫЕ ТОВАРЫ ===");
        List<Product> popular = getRecommendations(products, null, null, "rating");
        for (Product p : popular) {
            System.out.println("★ " + p.getName() + " - " + p.getPrice() + " руб.");
        }
    } else {
        System.out.println("\n=== ВАМ МОГУТ ПОНРАВИТЬСЯ ===");
        List<Product> recommendations = getRecommendations(products, user, orders, "category");
        for (Product p : recommendations) {
            System.out.println("✓ " + p.getName() + " - " + p.getPrice() + " руб. [" + p.getCategory() + "]");
        }
    }
}              
    
    //метод вывода (расширение без изменений старого)
    public static void showCheapRecommendations(User user, List<Product> products, List<Order> orders, 
                                                double maxPrice) {
        System.out.println("\n=== ДЕШЕВЫЕ ТОВАРЫ ИЗ ВАШИХ КАТЕГОРИЙ ===");
        List<Product> recommendations = getCheapRecommendations(products, user, orders, maxPrice);
        for (Product p : recommendations) {
            System.out.println("Дешовые товары" + p.getName() + " - " + p.getPrice() + " руб. [" + p.getCategory() + "]");
        }
    }
}
