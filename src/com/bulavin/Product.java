package com.bulavin;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

public class Product implements Serializable {
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    private final int id;
    private final String name;
    private final double price;
    private final LocalDateTime expirationDate;
    private final LocalDateTime creationDate;

    public Product(String name, double price, long expirationSeconds) {
        this.id = idCounter.getAndIncrement();
        this.name = name;
        this.price = price;
        this.creationDate = LocalDateTime.now();
        this.expirationDate = creationDate.plusSeconds(expirationSeconds);
    }

    // Геттеры
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public LocalDateTime getExpirationDate() { return expirationDate; }
    public LocalDateTime getCreationDate() { return creationDate; }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expirationDate);
    }

    public long getSecondsUntilExpiration() {
        return java.time.Duration.between(LocalDateTime.now(), expirationDate).getSeconds();
    }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', price=%.2f, expiresIn=%dsec}",
                id, name, price, getSecondsUntilExpiration());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Product product = (Product) obj;
        return id == product.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}