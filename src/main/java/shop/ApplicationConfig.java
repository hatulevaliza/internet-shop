package shop;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ApplicationConfig {
    private String environment;
    private double minOrderAmount;
    private int maxItemsPerOrder;
    private String secret;

    public ApplicationConfig(String configPath) {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(configPath)) {
            props.load(input);
        } catch (IOException e) {
            throw new IllegalArgumentException("Не удалось загрузить конфигурацию: " + configPath, e);
        }

        // Окружение (обязательно)
        this.environment = props.getProperty("app.environment");
        if (this.environment == null) {
            throw new IllegalArgumentException("Обязательный параметр 'app.environment' не задан!");
        }

        // Минимальная сумма (обязательно)
        String minStr = props.getProperty("min.order.amount");
        if (minStr == null) {
            throw new IllegalArgumentException("Обязательный параметр 'min.order.amount' не задан!");
        }
        try {
            this.minOrderAmount = Double.parseDouble(minStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр 'min.order.amount' должен быть числом!");
        }
        if (this.minOrderAmount <= 0) {
            throw new IllegalArgumentException("Параметр 'min.order.amount' должен быть больше нуля!");
        }

        // Максимум товаров в заказе (обязательно)
        String maxItemsStr = props.getProperty("max.items.per.order");
        if (maxItemsStr == null) {
            throw new IllegalArgumentException("Обязательный параметр 'max.items.per.order' не задан!");
        }
        try {
            this.maxItemsPerOrder = Integer.parseInt(maxItemsStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр 'max.items.per.order' должен быть числом!");
        }
        if (this.maxItemsPerOrder <= 0) {
            throw new IllegalArgumentException("Параметр 'max.items.per.order' должен быть больше нуля!");
        }

        // Секрет (необязательный, но если передан — проверяем)
        this.secret = System.getProperty("app.secret");
        if (this.secret == null || this.secret.isEmpty()) {
            System.out.println("Секрет не передан");
        } else {
            System.out.println("Секрет получен (длина: " + this.secret.length() + ")");
        }
    }

    public String getEnvironment() { return environment; }
    public double getMinOrderAmount() { return minOrderAmount; }
    public int getMaxItemsPerOrder() { return maxItemsPerOrder; }
    public String getSecret() { return secret; }
}