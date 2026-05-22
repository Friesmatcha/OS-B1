package com.ldlhome.b1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class BoundedBufferTest {
    @Test
    void takeReturnsProducedItemInFifoOrder() throws InterruptedException {
        BoundedBuffer buffer = new BoundedBuffer(2);

        buffer.put("P1-Item-1", "P1");
        buffer.put("P2-Item-1", "P2");

        assertEquals("P1-Item-1", buffer.take("C1"));
        assertEquals("P2-Item-1", buffer.take("C2"));
    }

    @Test
    @Timeout(3)
    void putWaitsWhenBufferIsFullUntilAnItemIsConsumed() throws Exception {
        BoundedBuffer buffer = new BoundedBuffer(1);
        buffer.put("P1-Item-1", "P1");
        CountDownLatch putStarted = new CountDownLatch(1);
        AtomicBoolean putCompleted = new AtomicBoolean(false);

        Thread producer = new Thread(() -> {
            try {
                putStarted.countDown();
                buffer.put("P2-Item-1", "P2");
                putCompleted.set(true);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();

        assertTrue(putStarted.await(300, TimeUnit.MILLISECONDS));
        Thread.sleep(Duration.ofMillis(150));
        assertFalse(putCompleted.get());

        assertEquals("P1-Item-1", buffer.take("C1"));
        producer.join(1_000);

        assertFalse(producer.isAlive());
        assertTrue(putCompleted.get());
        assertEquals("P2-Item-1", buffer.take("C2"));
    }

    @Test
    @Timeout(3)
    void takeWaitsWhenBufferIsEmptyUntilAnItemIsProduced() throws Exception {
        BoundedBuffer buffer = new BoundedBuffer(1);
        CountDownLatch takeStarted = new CountDownLatch(1);
        AtomicBoolean takeCompleted = new AtomicBoolean(false);
        String[] consumed = new String[1];

        Thread consumer = new Thread(() -> {
            try {
                takeStarted.countDown();
                consumed[0] = buffer.take("C1");
                takeCompleted.set(true);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        consumer.start();

        assertTrue(takeStarted.await(300, TimeUnit.MILLISECONDS));
        Thread.sleep(Duration.ofMillis(150));
        assertFalse(takeCompleted.get());

        buffer.put("P1-Item-1", "P1");
        consumer.join(1_000);

        assertFalse(consumer.isAlive());
        assertTrue(takeCompleted.get());
        assertEquals("P1-Item-1", consumed[0]);
    }
}
