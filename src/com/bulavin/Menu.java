package com.bulavin;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Menu {
    private final Scanner scanner;
    private final GasStationManager gasStationManager;

    // Многопоточные компоненты
    private List<Producer> producers;
    private List<Consumer> consumers;
    private BlockingQueue<Product> productQueue;
    private volatile boolean systemRunning = false;

    // Настройки по умолчанию
    private static final int DEFAULT_PRODUCERS = 2;
    private static final int DEFAULT_CONSUMERS = 4;
    private static final int QUEUE_CAPACITY = 100;

    public Menu() {
        this.scanner = new Scanner(System.in, "Cp866");
        this.gasStationManager = new GasStationManager();
        this.productQueue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);
    }

    public void showMainMenu() {
        while (true) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("    СИСТЕМА АВТОЗАПРАВОК - ПРОИЗВОДИТЕЛЬ/ПОТРЕБИТЕЛЬ");
            System.out.println("        Практическая работа №6");
            System.out.println("          Автор: Bulavin");
            System.out.println("=".repeat(50));
            System.out.println("1. Запуск потоков");
            System.out.println("2. Остановка потоков");
            System.out.println("3. Просмотр ассортиментов");
            System.out.println("4. Статус системы");
            System.out.println("5. Выход из программы");
            System.out.println("-".repeat(50));
            System.out.print("Выберите пункт меню: ");

            int choice = readIntInput();

            switch (choice) {
                case 1 -> startSystem();
                case 2 -> stopSystem();
                case 3 -> showAssortments();
                case 4 -> showSystemStatus();
                case 5 -> {
                    stopSystem();
                    System.out.println("Выход из программы...");
                    return;
                }
                default -> System.out.println("Неверный выбор! Попробуйте снова.");
            }
        }
    }

    private void startSystem() {
        if (systemRunning) {
            System.out.println("⚠️  Система уже запущена!");
            return;
        }

        System.out.println("\n=== ЗАПУСК СИСТЕМЫ ===");

        // Настройка параметров
        System.out.print("Введите количество производителей (по умолчанию " + DEFAULT_PRODUCERS + "): ");
        int producerCount = readIntInputWithDefault(DEFAULT_PRODUCERS);

        System.out.print("Введите количество потребителей (по умолчанию " + DEFAULT_CONSUMERS + "): ");
        int consumerCount = readIntInputWithDefault(DEFAULT_CONSUMERS);

        // Создание и запуск производителей
        producers = new ArrayList<>();
        for (int i = 1; i <= producerCount; i++) {
            Producer producer = new Producer(i, productQueue);
            producers.add(producer);
            producer.start();
        }

        // Создание и запуск потребителей
        consumers = new ArrayList<>();
        List<GasStation> stations = gasStationManager.getAllGasStations();
        for (int i = 1; i <= consumerCount; i++) {
            GasStation station = stations.get((i - 1) % stations.size());
            Consumer consumer = new Consumer(i, productQueue, station);
            consumers.add(consumer);
            consumer.start();
        }

        systemRunning = true;
        System.out.printf("✅ Система запущена! Производители: %d, Потребители: %d%n",
                producerCount, consumerCount);
        System.out.println("💡 Нажмите Enter в главном меню для остановки системы...");
    }

    private void stopSystem() {
        if (!systemRunning) {
            System.out.println("⚠️  Система не запущена!");
            return;
        }

        System.out.println("\n=== ОСТАНОВКА СИСТЕМЫ ===");

        // Остановка производителей
        if (producers != null) {
            System.out.println("Останавливаю производителей...");
            for (Producer producer : producers) {
                producer.stopProducer();
            }
        }

        // Остановка потребителей
        if (consumers != null) {
            System.out.println("Останавливаю потребителей...");
            for (Consumer consumer : consumers) {
                consumer.stopConsumer();
            }
        }

        // Ожидание завершения потоков
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        systemRunning = false;
        System.out.println("✅ Система остановлена!");

        // Показываем финальный ассортимент
        showAssortments();
    }

    private void showAssortments() {
        gasStationManager.printAllGasStations();
    }

    private void showSystemStatus() {
        System.out.println("\n=== СТАТУС СИСТЕМЫ ===");
        System.out.println("Система: " + (systemRunning ? "✅ ЗАПУЩЕНА" : "⏸️  ОСТАНОВЛЕНА"));

        if (systemRunning) {
            System.out.println("Размер очереди: " + productQueue.size());
            System.out.println("Производителей: " + (producers != null ? producers.size() : 0));
            System.out.println("Потребителей: " + (consumers != null ? consumers.size() : 0));

            // Статус потоков
            if (producers != null) {
                System.out.println("\nСтатус производителей:");
                for (Producer producer : producers) {
                    System.out.printf("  Производитель %d: %s%n",
                            producers.indexOf(producer) + 1,
                            producer.isAlive() ? "✅ Активен" : "❌ Не активен");
                }
            }

            if (consumers != null) {
                System.out.println("\nСтатус потребителей:");
                for (Consumer consumer : consumers) {
                    System.out.printf("  Потребитель %d: %s%n",
                            consumers.indexOf(consumer) + 1,
                            consumer.isAlive() ? "✅ Активен" : "❌ Не активен");
                }
            }
        }
    }

    private int readIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Введите целое число: ");
            }
        }
    }

    private int readIntInputWithDefault(int defaultValue) {
        String input = scanner.nextLine();
        if (input.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Неверный ввод, используется значение по умолчанию: " + defaultValue);
            return defaultValue;
        }
    }
}