package shop;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ApplicationConfig {
    private String environment;
    private int maxOperations;
    private String secret;

    public ApplicationConfig(String configPath) {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(configPath)) {
            props.load(input);
        } catch (IOException e) {
            throw new IllegalArgumentException("Не удалось загрузить конфигурацию: " + configPath, e);
        }

        this.environment = props.getProperty("app.environment");
        if (this.environment == null) {
            throw new IllegalArgumentException("Обязательный параметр 'app.environment' не задан!");
        }

        String maxOpsStr = props.getProperty("max.operations");
        if (maxOpsStr == null) {
            throw new IllegalArgumentException("Обязательный параметр 'max.operations' не задан!");
        }

        try {
            this.maxOperations = Integer.parseInt(maxOpsStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр 'max.operations' должен быть числом!");
        }

        if (this.maxOperations <= 0) {
            throw new IllegalArgumentException("Параметр 'max.operations' должен быть больше нуля!");
        }

        // --- Чтение секрета ---
        this.secret = System.getProperty("app.secret");
        if (this.secret == null || this.secret.isEmpty()) {
            System.out.println("Секрет не передан");
        } else {
            System.out.println("Секрет получен (длина: " + this.secret.length() + ")");
        }
    }

    public String getEnvironment() { return environment; }
    public int getMaxOperations() { return maxOperations; }
    public String getSecret() { return secret; }
}