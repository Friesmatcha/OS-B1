package com.ldlhome.b1;

import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final int BUFFER_CAPACITY = 5;
    private static final int PRODUCER_COUNT = 2;
    private static final int CONSUMER_COUNT = 2;
    private static final int ITEMS_PER_PRODUCER = 10;
    private static final int ITEMS_PER_CONSUMER = 10;
    private static final long SLEEP_MILLIS = 300;

    public static void main(String[] args) throws InterruptedException {
        BoundedBuffer buffer = new BoundedBuffer(BUFFER_CAPACITY);
        List<Thread> threads = new ArrayList<>();

        for (int i = 1; i <= PRODUCER_COUNT; i++) {
            String producerId = "P" + i;
            Thread producer = new Thread(
                    new Producer(producerId, buffer, ITEMS_PER_PRODUCER, SLEEP_MILLIS),
                    producerId);
            threads.add(producer);
        }

        for (int i = 1; i <= CONSUMER_COUNT; i++) {
            String consumerId = "C" + i;
            Thread consumer = new Thread(
                    new Consumer(consumerId, buffer, ITEMS_PER_CONSUMER, SLEEP_MILLIS),
                    consumerId);
            threads.add(consumer);
        }

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("所有生产者和消费者线程已执行完毕。");
    }
}
