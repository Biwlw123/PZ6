package com.bulavin;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

class Consumer extends Thread { // Убрал public
    private final int consumerId;
    private final BlockingQueue<Product> queue;
    private final GasStation gasStation;
    private volatile boolean running = true;

    public Consumer(int consumerId, BlockingQueue<Product> queue, GasStation gasStation) {
        this.consumerId = consumerId;
        this.queue = queue;
        this.gasStation = gasStation;
        setName("Consumer-" + consumerId);
    }

    @Override
    public void run() {
        System.out.printf("🛒 Потребитель %d (Заправка '%s') начал работу%n",
                consumerId, gasStation.getName());

        try {
            while (running && !Thread.currentThread().isInterrupted()) {
                // Получение товара из очереди с таймаутом
                Product product = queue.poll(2, TimeUnit.SECONDS);

                if (product != null) {
                    // Добавление товара на заправку
                    gasStation.addProduct(product);

                    System.out.printf("✅ Автозаправка %d: Добавлен товар '%s' по цене %.2f руб. сроком годности %d секунд.%n",
                            gasStation.getId(), product.getName(), product.getPrice(),
                            product.getSecondsUntilExpiration());
                    System.out.printf("   Общее количество товаров в ассортименте: %d.%n",
                            gasStation.getProductCount());
                    System.out.printf("   Средняя стоимость товаров в ассортименте: %.2f.%n%n",
                            gasStation.getAveragePrice());
                } else if (!running) {
                    break;
                }
            }
        } catch (InterruptedException e) {
            System.out.printf("⏹️  Потребитель %d: Работа прервана%n", consumerId);
            Thread.currentThread().interrupt();
        }

        System.out.printf("🛑 Потребитель %d (Заправка '%s'): Завершил работу%n",
                consumerId, gasStation.getName());
    }

    public void stopConsumer() {
        running = false;
        interrupt();
    }
}