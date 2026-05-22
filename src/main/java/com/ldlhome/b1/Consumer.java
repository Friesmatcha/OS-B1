package com.ldlhome.b1;

public class Consumer implements Runnable {
    private final String consumerId;
    private final BoundedBuffer buffer;
    private final int itemCount;
    private final long sleepMillis;

    public Consumer(String consumerId, BoundedBuffer buffer, int itemCount, long sleepMillis) {
        this.consumerId = consumerId;
        this.buffer = buffer;
        this.itemCount = itemCount;
        this.sleepMillis = sleepMillis;
    }

    @Override
    public void run() {
        for (int i = 0; i < itemCount; i++) {
            try {
                buffer.take(consumerId);
                Thread.sleep(sleepMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
