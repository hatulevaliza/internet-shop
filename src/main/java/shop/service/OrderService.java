package shop.service;

import shop.model.Customer;
import shop.model.Order;
import shop.model.Payment;
import shop.model.Product;
import shop.repository.OrderRepository;
import shop.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.micrometer.core.instrument.Counter;
import shop.MetricsServer;
import shop.ApplicationConfig;

public class OrderService {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final NotificationService notificationService;
    private final ApplicationConfig config;

    private final Counter totalOrdersCounter;
    private final Counter successOrdersCounter;
    private final Counter errorOrdersCounter;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        NotificationService notificationService,
                        ApplicationConfig config) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.notificationService = notificationService;
        this.config = config;

        this.totalOrdersCounter = MetricsServer.REGISTRY.counter("application_operations_total");
        this.successOrdersCounter = MetricsServer.REGISTRY.counter("application_operations_success_total");
        this.errorOrdersCounter = MetricsServer.REGISTRY.counter("application_operations_error_total");
    }

    public Order createOrder(Customer customer, Product product, int quantity) {
        totalOrdersCounter.increment();
        LOGGER.info("Получен запрос на оформление заказа от клиента: {}", customer.getName());

        // 1. Проверка максимального количества товаров в одном заказе
        if (quantity > config.getMaxItemsPerOrder()) {
            errorOrdersCounter.increment();
            LOGGER.error("Превышен лимит товаров в одном заказе: {}", config.getMaxItemsPerOrder());
            throw new IllegalArgumentException("Превышен лимит товаров в одном заказе: "
                    + config.getMaxItemsPerOrder());
        }

        // 2. Проверка наличия на складе
        if (!product.hasEnoughStock(quantity)) {
            errorOrdersCounter.increment();
            LOGGER.error("Недостаточно товара '{}' на складе", product.getName());
            throw new IllegalArgumentException("Недостаточно товара на складе");
        }

        // 3. Создаём заказ (ОДИН раз!)
        int orderId = orderRepository.findAll().size() + 1;
        Order order = new Order(orderId, customer);
        order.addItem(product, quantity);

        // 4. Проверка минимальной суммы заказа
        if (order.getTotal() < config.getMinOrderAmount()) {
            errorOrdersCounter.increment();
            LOGGER.error("Сумма заказа меньше минимальной: {}", config.getMinOrderAmount());
            throw new IllegalArgumentException("Сумма заказа меньше минимальной: " + config.getMinOrderAmount());
        }

        // 5. Сохраняем и уведомляем
        product.reduceStock(quantity);
        productRepository.update(product);
        orderRepository.save(order);
        customer.addOrder(order);
        notificationService.sendNotification(customer.getEmail(),
                "Заказ #" + order.getId() + " создан. Сумма: " + order.getTotal());
        successOrdersCounter.increment();
        LOGGER.info("Заказ #{} успешно оформлен. Сумма: {}", order.getId(), order.getTotal());
        return order;
    }

    public Order processPayment(Order order, Payment payment) {
        if (order.isPaid()) {
            throw new IllegalStateException("Заказ уже оплачен");
        }
        payment.process();
        if (payment.isSuccessful()) {
            order.setPayment(payment);
            order.setStatus(Order.OrderStatus.PAID);
            orderRepository.save(order);
            notificationService.sendNotification(order.getCustomer().getEmail(),
                    "Заказ #" + order.getId() + " оплачен. Спасибо за покупку!");
            LOGGER.info("Заказ #{} успешно оплачен.", order.getId());
        }
        return order;
    }

    public Order findOrder(int id) {
        Order order = orderRepository.findById(id);
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден");
        }
        return order;
    }

    public void cancelOrder(int orderId) {
        Order order = findOrder(orderId);
        if (order.isPaid()) {
            throw new IllegalStateException("Нельзя отменить оплаченный заказ");
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);
        LOGGER.info("Заказ #{} успешно отменен", orderId);
    }

    // --- ЧАСТЬ 4. Административное изменение статуса (через секрет) ---
    public void changeOrderStatus(int orderId, String newStatus, String secretKey) {
        // Проверка секретного ключа (в реальном проекте секрет передается из ApplicationConfig)
        if (!"super-secret-token".equals(secretKey)) {
            LOGGER.warn("Попытка несанкционированного изменения статуса заказа #{}", orderId);
            throw new SecurityException("Доступ запрещен: неверный секретный ключ!");
        }
        Order order = findOrder(orderId);
        order.setStatus(newStatus);
        orderRepository.save(order);
        LOGGER.info("Статус заказа #{} изменен на {}", orderId, newStatus);
    }
}