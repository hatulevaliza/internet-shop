package shop;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ApplicationConfig — тесты")
class ApplicationConfigTest {

    @Test
    @DisplayName("Тест 4: ошибка при некорректном min.order.amount")
    void test4_invalidMinAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ApplicationConfig("config/bad.properties");
        });
    }

    @Test
    @DisplayName("Тест 5: проверка минимальной суммы")
    void test5_minOrderAmount() {
        ApplicationConfig config = new ApplicationConfig("config/dev.properties");
        assertEquals(500.0, config.getMinOrderAmount(), 0.001);
    }

    @Test
    @DisplayName("Тест 6: проверка максимума товаров")
    void test6_maxItems() {
        ApplicationConfig config = new ApplicationConfig("config/test.properties");
        assertEquals(2, config.getMaxItemsPerOrder());
    }
}