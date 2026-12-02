package shop;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ApplicationConfig — тесты")
class ApplicationConfigTest {

    @Test
    @DisplayName("Тест 1: успешная загрузка конфигурации")
    void test1_successLoad() {
        ApplicationConfig config = new ApplicationConfig("config/dev.properties");
        assertEquals("dev", config.getEnvironment());
        assertEquals(5, config.getMaxOperations());
    }

    @Test
    @DisplayName("Тест 2: ошибка при отсутствии файла")
    void test2_fileNotFound() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ApplicationConfig("config/nonexistent.properties");
        });
    }

    @Test
    @DisplayName("Тест 3: ошибка при некорректном числе")
    void test3_invalidNumber() {
        // Создай файл config/bad.properties с текстом max.operations=abc
        assertThrows(IllegalArgumentException.class, () -> {
            new ApplicationConfig("config/bad.properties");
        });
    }
}