package com.bulavin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class ProductGenerator { // Убрал public
    private static final int DEFAULT_MIN_COUNT = 1;
    private static final int DEFAULT_MAX_COUNT = 10;
    private static final double MIN_PRICE = 10.0;
    private static final double MAX_PRICE = 1000.0;
    private static final long MIN_EXPIRATION = 60; // минимум 60 секунд

    private int minCount = DEFAULT_MIN_COUNT;
    private int maxCount = DEFAULT_MAX_COUNT;
    private final Random random = new Random();

    // Список возможных названий товаров
    private final String[] productNames = {
            "Вода", "Шоколадка", "Чипсы", "Кофе", "Бутерброд",
            "Сок", "Печенье", "Энергетик", "Сигареты", "Жвачка",
            "Мороженое", "Пирожок", "Чай", "Лимонад", "Орешки"
    };

    public ProductGenerator() {}

    public ProductGenerator(int minCount, int maxCount) {
        setCountRange(minCount, maxCount);
    }

    // Метод для изменения интервала количества товаров
    public void setCountRange(int minCount, int maxCount) {
        if (minCount < 1 || maxCount < minCount) {
            throw new IllegalArgumentException("Неверный диапазон количества товаров");
        }
        this.minCount = minCount;
        this.maxCount = maxCount;
    }

    // Генерация списка товаров
    public List<Product> generateProducts() {
        int count = random.nextInt(maxCount - minCount + 1) + minCount;
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String name = productNames[random.nextInt(productNames.length)];
            double price = MIN_PRICE + (MAX_PRICE - MIN_PRICE) * random.nextDouble();
            // Срок годности от 60 до 300 секунд
            long expiration = MIN_EXPIRATION + random.nextInt(240);

            Product product = new Product(name, price, expiration);
            products.add(product);
        }

        return products;
    }

    // Получение ссылки на сгенерированный список (для тестирования)
    public List<Product> getGeneratedProducts() {
        return generateProducts();
    }

    // Геттеры для текущих настроек
    public int getMinCount() { return minCount; }
    public int getMaxCount() { return maxCount; }
}