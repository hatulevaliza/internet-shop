package shop;

import shop.model.*;
import shop.repository.*;
import shop.service.ConfigReader;
import shop.service.NotificationService;
import shop.service.OrderService;

public class Application {
    public static void main(String[] args) throws InterruptedException {
        MetricsServer.start();

        // Загружаем конфигурацию (dev.properties по умолчанию, можно передать через -Dapp.config)
        String configPath = System.getProperty("app.config", "config/dev.properties");
        ApplicationConfig appConfig = new ApplicationConfig(configPath);
        System.out.println("Окружение: " + appConfig.getEnvironment());
        System.out.println("Минимальная сумма заказа: " + appConfig.getMinOrderAmount());
        System.out.println("Максимум товаров в заказе: " + appConfig.getMaxItemsPerOrder());

        // Читаем настройки магазина (имя и т.д.) из ConfigReader
        ConfigReader config = new ConfigReader();
        System.out.println("=".repeat(50));
        System.out.println("  " + config.getShopName());
        System.out.println("  Окружение: " + config.getEnv());
        System.out.println("=".repeat(50));

        ProductRepository productRepo = new InMemoryProductRepository();
        OrderRepository orderRepo = new InMemoryOrderRepository();
        NotificationService notificationService = new NotificationService();
        // Передаем конфигурацию в OrderService
        OrderService service = new OrderService(orderRepo, productRepo, notificationService, appConfig);

        Product laptop = new Product(1, "Ноутбук", 1000, 100);
        Product phone = new Product(2, "Смартфон", 700, 100);
        productRepo.save(laptop);
        productRepo.save(phone);

        Customer customer = new Customer(1, "Иван Петров", "ivan@example.com");

        System.out.println("\nНачинаем создавать заказы для графиков...");

        for (int i = 1; i <= 5; i++) {
            System.out.println("--- Итерация #" + i + " ---");

            try {
                Order order = service.createOrder(customer, laptop, 1);
                service.processPayment(order, new Payment(order.getTotal(), "CARD"));
                System.out.println("Успешный заказ #" + order.getId() + " создан.");
            } catch (Exception e) {
                System.out.println("Поймана ошибка: " + e.getMessage());
            }

            // Ошибки на определенных итерациях
            if (i == 3) {
                System.out.println(">>> Добавляем ОШИБКУ: нехватка наушников");
                try {
                    Product headphones = new Product(3, "Наушники", 150, 0);
                    productRepo.save(headphones);
                    service.createOrder(customer, headphones, 1);
                } catch (Exception e) {
                    System.out.println("Поймана ошибка: " + e.getMessage());
                }
            }

            if (i == 7) {
                System.out.println(">>> Добавляем ОШИБКУ: попытка купить 5 планшетов (есть 1)");
                try {
                    Product limitedItem = new Product(4, "Планшет", 500, 1);
                    productRepo.save(limitedItem);
                    service.createOrder(customer, limitedItem, 5);
                } catch (Exception e) {
                    System.out.println("Поймана ошибка: " + e.getMessage());
                }
            }

            if (i == 11) {
                System.out.println(">>> Добавляем ОШИБКУ: нехватка смартфонов");
                try {
                    Product phoneForError = new Product(5, "Смартфон для ошибки", 700, 0);
                    productRepo.save(phoneForError);
                    service.createOrder(customer, phoneForError, 1);
                } catch (Exception e) {
                    System.out.println("Поймана ошибка: " + e.getMessage());
                }
            }

            Thread.sleep(3000);
        }

        System.out.println("\nСервер работает! Проверяй http://localhost:8081/metrics");
        Thread.sleep(600000);
    }
}