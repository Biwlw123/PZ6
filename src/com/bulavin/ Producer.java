package com.bulavin;

import java.util.List;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

class Producer extends Thread { // Убрал public
    private final int producerId;
    private final BlockingQueue<Product> queue;
    private final ProductGenerator generator;
    private final Random random = new Random();
    private volatile boolean running = true;

    public Producer(int producerId, BlockingQueue<Product> queue) {
        this.producerId = producerId;
        this.queue = queue;
        this.generator = new ProductGenerator(1, 5); // Генерируем 1-5 товаров за раз
        setName("Producer-" + producerId);
    }

    @Override
    public void run() {
        System.out.printf("🚀 Производитель %d начал работу%n", producerId);

        try {
            while (running && !Thread.currentThread().isInterrupted()) {
                // Случайная задержка от 100 мс до 10 секунд
                int delay = 100 + random.nextInt(9900);
                TimeUnit.MILLISECONDS.sleep(delay);

                if (!running) break;

                // Генерация товаров
                List<Product> products = generator.generateProducts();

                for (Product product : products) {
                    if (!running) break;

                    // Отправка товара в очередь
                    boolean offered = queue.offer(product, 1, TimeUnit.SECONDS);
                    if (offered) {
                        System.out.printf("📦 Производитель %d: Отправил товар '%s' (%.2f руб.) [Очередь: %d]%n",
                                producerId, product.getName(), product.getPrice(), queue.size());
                    } else {
                        System.out.printf("⚠️  Производитель %d: Не удалось отправить товар (очередь переполнена)%n", producerId);
                    }
                }
            }
        } catch (InterruptedException e) {
            System.out.printf("⏹️  Производитель %d: Работа прервана%n", producerId);
            Thread.currentThread().interrupt();
        }

        System.out.printf("🛑 Производитель %d: Завершил работу%n", producerId);
    }

    public void stopProducer() {
        running = false;
        interrupt();
    }
}