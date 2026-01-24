import java.util.*;

public class RecommendationService {

    public static List<Product> getRecommendations(List<Product> allProducts, User user, List<Order> orders) {
        List<Product> recommendations = new ArrayList<>();

        // Находим категории, которые покупал пользователь, ЗАКРЫТО для изменений, Логика сбора истории покупок
        Set<String> userCategories = new HashSet<>();
        for (Order order : orders) {
            if (order.getUser().getName().equals(user.getName())) {
                for (OrderItem item : order.getItems()) {
                    userCategories.add(item.getProduct().getCategory());
                }
            }
        }

        // Рекомендуем товары той же категорий
        for (Product product : allProducts) {
            if (userCategories.contains(product.getCategory()) && product.isAvailable()) {
                recommendations.add(product);
                if (recommendations.size() >= 5) break; // не более 5 рекомендаций
            }
        }

        // Если рекомендаций мало, добавляем популярные товары
        if (recommendations.size() < 3) {
            for (Product product : allProducts) {
                if (product.getAverageRating() >= 4.0 && product.isAvailable() &&
                        !recommendations.contains(product)) {
                    recommendations.add(product);
                    if (recommendations.size() >= 5) break;
                }
            }
        }

        return recommendations;
    }
   //ЗАКРЫТО для изменений, Логика вывода рекомендаций
    public static void showRecommendations(User user, List<Product> products, List<Order> orders) {
        if (user == null || orders.isEmpty()) {
            System.out.println("\n=== ПОПУЛЯРНЫЕ ТОВАРЫ ===");
            // Показываем товары с высоким рейтингом. ОТКРЫТО для расширения, можно добавлять новые форматы вывода
            for (Product p : products) {
                if (p.getAverageRating() >= 4.0 && p.isAvailable()) {
                    System.out.println("★ " + p.getName() + " - " + p.getPrice() + " руб.");
                }
            }
        } else {
            System.out.println("\n=== ВАМ МОГУТ ПОНРАВИТЬСЯ ===");
            List<Product> recommendations = getRecommendations(products, user, orders);
            //ОТКРЫТО для расширения. Можно менять формат отображения
            for (Product p : recommendations) {
                System.out.println("✓ " + p.getName() + " - " + p.getPrice() + " руб. [" + p.getCategory() + "]");
            }
        }
    }
}
