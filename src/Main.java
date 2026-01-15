import java.util.*;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static List<Product> products = new ArrayList<>();
    private static List<Order> orders = new ArrayList<>();
    private static User currentUser;

    public static void main(String[] args) {
        setupProducts();
        showMainMenu();
    }

    private static void setupProducts() {
        // Создаем несколько товаров для магазина
        products.add(new Product("Ноутбук", "Игровой ноутбук", 50000, 10, "Электроника"));
        products.add(new Product("Смартфон", "Феолетовый глянцовый смартфон", 80000, 5, "Электроника"));
        products.add(new Product("Худи", "Черная худи", 1500, 50, "Одежда"));
        products.add(new Product("Рубашка", "Синия рубашка", 1000, 30, "Одежда"));
        products.add(new Product("Начинаюший повар", "Книга самые популярные блюда", 1200, 20, "Книги"));
        products.add(new Product("Наушники", "Беспроводные наушники", 4000, 15, "Электроника"));
        products.add(new Product("Кроссовки", "Беговые кросовки", 5000, 25, "Одежда"));
        products.add(new Product("Клавиатура", "Проводная клавиатура", 800, 40, "Электроника"));
    }

    private static void showMainMenu() {
        while (true) {
            System.out.println("\n=== МАГАЗИН Онлайн ===");
            System.out.println("1. Показать все товары");
            System.out.println("2. Найти товар");
            System.out.println("3. Создать заказ");
            System.out.println("4. Показать мои заказы");
            System.out.println("5. Повторить заказ");
            System.out.println("6. Оценить товар");
            System.out.println("7. Выйти");
            System.out.print("Выберите действие: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    showAllProducts();
                    break;
                case 2:
                    searchProducts();
                    break;
                case 3:
                    createOrder();
                    break;
                case 4:
                    showMyOrders();
                    break;
                case 5:
                    repeatOrder();
                    break;
                case 6:
                    rateProduct();
                    break;
                case 7:
                    System.out.println("Спасибо за посещение!");
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private static void showAllProducts() {
        System.out.println("\n=== ВСЕ ТОВАРЫ ===");
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            System.out.println((i+1) + ". " + p.getName() + " - " + p.getPrice() + " руб. " +
                    "(Остаток: " + p.getStock() + ") ★ " + p.getAverageRating());
        }
    }

    private static void searchProducts() {
        System.out.print("Введите название или категорию для поиска: ");
        String keyword = scanner.nextLine().toLowerCase();

        System.out.println("\nРЕЗУЛЬТАТЫ ПОИСКА");
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(keyword) ||
                    p.getCategory().toLowerCase().contains(keyword)) {
                System.out.println(p.getName() + " - " + p.getPrice() + " руб. " +
                        "[" + p.getCategory() + "] ★ " + p.getAverageRating());
            }
        }
    }

    private static void createOrder() {
        if (currentUser == null) {
            System.out.print("Введите ваше имя: ");
            String name = scanner.nextLine();
            currentUser = new User(name);
        }

        Order newOrder = new Order(currentUser);
        boolean adding = true;

        while (adding) {
            showAllProducts();
            System.out.print("Введите номер товара для добавления (0 для завершения): ");
            int productIndex = scanner.nextInt() - 1;

            if (productIndex == -1) {
                adding = false;
                continue;
            }

            if (productIndex >= 0 && productIndex < products.size()) {
                Product selected = products.get(productIndex);
                System.out.print("Введите количество: ");
                int quantity = scanner.nextInt();

                if (selected.getStock() >= quantity) {
                    newOrder.addItem(selected, quantity);
                    selected.reduceStock(quantity);
                    System.out.println("Товар добавлен в заказ!");
                } else {
                    System.out.println("Недостаточно товара на складе!");
                }
            } else {
                System.out.println("Неверный номер товара!");
            }
        }

        if (!newOrder.getItems().isEmpty()) {
            orders.add(newOrder);
            System.out.println("Заказ создан! Номер заказа: " + newOrder.getId());
            System.out.println("Общая сумма: " + newOrder.getTotalPrice() + " руб.");
        }
    }

    private static void showMyOrders() {
        if (currentUser == null) {
            System.out.println("Сначала создайте заказ!");
            return;
        }

        System.out.println("\nВАШИ ЗАКАЗЫ");
        for (Order order : orders) {
            if (order.getUser().getName().equals(currentUser.getName())) {
                System.out.println("Заказ #" + order.getId() + " - " +
                        order.getStatus() + " - " + order.getTotalPrice() + " руб.");
                for (OrderItem item : order.getItems()) {
                    System.out.println("  " + item.getProduct().getName() + " x" +
                            item.getQuantity() + " = " + item.getTotalPrice() + " руб.");
                }
            }
        }
    }

    private static void repeatOrder() {
        if (orders.isEmpty()) {
            System.out.println("У вас нет заказов!");
            return;
        }

        System.out.println("Ваши последние заказы:");
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            System.out.println((i+1) + ". Заказ #" + order.getId() + " - " + order.getTotalPrice() + " руб.");
        }

        System.out.print("Выберите номер заказа для повторения: ");
        int orderIndex = scanner.nextInt() - 1;

        if (orderIndex >= 0 && orderIndex < orders.size()) {
            Order oldOrder = orders.get(orderIndex);
            Order newOrder = new Order(currentUser != null ? currentUser : new User("Повторный клиент"));

            for (OrderItem item : oldOrder.getItems()) {
                Product product = item.getProduct();
                if (product.getStock() >= item.getQuantity()) {
                    newOrder.addItem(product, item.getQuantity());
                    product.reduceStock(item.getQuantity());
                } else {
                    System.out.println("Товара '" + product.getName() + "' недостаточно на складе!");
                }
            }

            if (!newOrder.getItems().isEmpty()) {
                orders.add(newOrder);
                System.out.println("Заказ повторен! Новый номер: " + newOrder.getId());
            }
        }
    }

    private static void rateProduct() {
        showAllProducts();
        System.out.print("Введите номер товара для оценки: ");
        int productIndex = scanner.nextInt() - 1;
        scanner.nextLine();

        if (productIndex >= 0 && productIndex < products.size()) {
            Product product = products.get(productIndex);
            System.out.print("Введите оценку от 1 до 5: ");
            int rating = scanner.nextInt();

            if (rating >= 1 && rating <= 5) {
                product.addRating(rating);
                System.out.println("Спасибо за оценку!");
            } else {
                System.out.println("Оценка должна быть от 1 до 5!");
            }
        } else {
            System.out.println("Неверный номер товара!");
        }
    }
}3