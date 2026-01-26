import java.util.*;

public class RecommendationService {
    
    private static final int MAX_RECOMMENDATIONS = 5;
    private static final double GOOD_RATING = 4.0;
    
    //закрыто для расширения, Общая логика сбора истории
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
    
    //открыто для расширения, Базовый класс для стратегий
    public static abstract class RecommendationRule {
        public abstract boolean shouldRecommend(Product product, User user, Set<String> userCategories);
    }
    
    //правила (можно добавлять новые без изменений)
    public static class CategoryRule extends RecommendationRule {
        public boolean shouldRecommend(Product product, User user, Set<String> userCategories) {
            return userCategories.contains(product.getCategory()) && product.isAvailable();
        }
    }
    
    public static class RatingRule extends RecommendationRule {
        public boolean shouldRecommend(Product product, User user, Set<String> userCategories) {
            return product.getAverageRating() >= GOOD_RATING && product.isAvailable();
        }
    }
    
    public static class CheapRule extends RecommendationRule {
        private double maxPrice;
        
        public CheapRule(double maxPrice) {
            this.maxPrice = maxPrice;
        }
        
        public boolean shouldRecommend(Product product, User user, Set<String> userCategories) {
            return product.getPrice() <= maxPrice && product.isAvailable();
        }
    }
    
    //закрыто для изменений, Основной метод
    public static List<Product> getRecommendations(List<Product> allProducts, User user, 
                                                   List<Order> orders, RecommendationRule rule) {
        List<Product> recommendations = new ArrayList<>();
        Set<String> userCategories = getUserCategories(user, orders);
        
        for (Product product : allProducts) {
            if (recommendations.size() >= MAX_RECOMMENDATIONS) break;
            
            if (rule.shouldRecommend(product, user, userCategories)) {
                recommendations.add(product);
            }
        }
        
        return recommendations;
    }
    // Для обратной совместимости
    public static List<Product> getRecommendations(List<Product> allProducts, User user, List<Order> orders) {
        return getRecommendations(allProducts, user, orders, new CategoryRule());
    }
    
    //Новый метод как расширение, без изменений старого
    public static List<Product> getCheapRecommendations(List<Product> allProducts, User user, 
                                                       List<Order> orders, double maxPrice) {
        return getRecommendations(allProducts, user, orders, new CheapRule(maxPrice));
    }
    
    //Старый вывод 
    public static void showRecommendations(User user, List<Product> products, List<Order> orders) {
        if (user == null || orders.isEmpty()) {
            System.out.println("\n=== ПОПУЛЯРНЫЕ ТОВАРЫ ===");
            List<Product> popular = getRecommendations(products, null, null, new RatingRule());
            for (Product p : popular) {
                System.out.println("★ " + p.getName() + " - " + p.getPrice() + " руб.");
            }
        } else {
            System.out.println("\n=== ВАМ МОГУТ ПОНРАВИТЬСЯ ===");
            List<Product> recommendations = getRecommendations(products, user, orders, new CategoryRule());
            for (Product p : recommendations) {
                System.out.println("✓ " + p.getName() + " - " + p.getPrice() + " руб. [" + p.getCategory() + "]");
            }
        }
    }
    
    //Новый вывод как расширение, без изменений старого
    public static void showCheapRecommendations(User user, List<Product> products, List<Order> orders, 
                                                double maxPrice) {
        System.out.println("\n=== ДЕШЕВЫЕ ТОВАРЫ ИЗ ВАШИХ КАТЕГОРИЙ ===");
        List<Product> recommendations = getCheapRecommendations(products, user, orders, maxPrice);
        for (Product p : recommendations) {
            System.out.println("дешовые товары " + p.getName() + " - " + p.getPrice() + " руб. [" + p.getCategory() + "]");
        }
    }
}
