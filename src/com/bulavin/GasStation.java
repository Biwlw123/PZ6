package com.bulavin;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

class GasStation implements Serializable { // Убрал public
    private final int id;
    private final String name;
    private final List<Product> products;

    public GasStation(int id, String name) {
        this.id = id;
        this.name = name;
        this.products = new ArrayList<>();
    }

    // Добавление товара в ассортимент
    public synchronized void addProduct(Product product) {
        products.add(product);
    }

    // Удаление просроченных товаров
    public synchronized int removeExpiredProducts() {
        int removedCount = 0;
        List<Product> toRemove = new ArrayList<>();

        for (Product product : products) {
            if (product.isExpired()) {
                toRemove.add(product);
                removedCount++;
            }
        }

        products.removeAll(toRemove);
        return removedCount;
    }

    // Получение количества товаров
    public synchronized int getProductCount() {
        return products.size();
    }

    // Расчет средней стоимости
    public synchronized double getAveragePrice() {
        if (products.isEmpty()) {
            return 0.0;
        }

        double total = 0.0;
        for (Product product : products) {
            total += product.getPrice();
        }
        return total / products.size();
    }

    // Получение списка товаров (защищенная копия)
    public synchronized List<Product> getProducts() {
        return new ArrayList<>(products);
    }

    // Геттеры
    public int getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return String.format("GasStation{id=%d, name='%s', products=%d, avgPrice=%.2f}",
                id, name, getProductCount(), getAveragePrice());
    }

    // Вывод информации о заправке
    public synchronized void printInfo() {
        System.out.printf("Автозаправка %d (%s):%n", id, name);
        System.out.printf("  Товаров: %d, Средняя цена: %.2f руб.%n",
                getProductCount(), getAveragePrice());

        if (!products.isEmpty()) {
            System.out.println("  Ассортимент:");
            for (Product product : products) {
                System.out.printf("    - %s (%.2f руб.), срок: %d сек.%n",
                        product.getName(), product.getPrice(),
                        product.getSecondsUntilExpiration());
            }
        }
        System.out.println();
    }
}