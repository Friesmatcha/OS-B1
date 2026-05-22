package com.ldlhome.b1;

public class Producer implements Runnable {
    private final String producerId;
    private final BoundedBuffer buffer;
    private final int itemCount;
    private final long sleepMillis;

    public Producer(String producerId, BoundedBuffer buffer, int itemCount, long sleepMillis) {
        this.producerId = producerId;
        this.buffer = buffer;
        this.itemCount = itemCount;
        this.sleepMillis = sleepMillis;
    }

    @Override
    public void run() {
        for (int i = 1; i <= itemCount; i++) {
            String item = producerId + "-Item-" + i;
            try {
                buffer.put(item, producerId);
                Thread.sleep(sleepMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
