package com.ldlhome.b1;

import java.util.Arrays;

public class BoundedBuffer {
    private final String[] buffer;
    private int in;
    private int out;
    private int count;

    public BoundedBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Buffer capacity must be greater than 0.");
        }
        this.buffer = new String[capacity];
    }

    public synchronized void put(String item, String producerId) throws InterruptedException {
        while (count == buffer.length) {
            System.out.println("线程 " + producerId + " 等待：缓冲区已满");
            wait();
        }

        buffer[in] = item;
        in = (in + 1) % buffer.length;
        count++;
        printState(producerId, "生产", item);
        notifyAll();
    }

    public synchronized String take(String consumerId) throws InterruptedException {
        while (count == 0) {
            System.out.println("线程 " + consumerId + " 等待：缓冲区为空");
            wait();
        }

        String item = buffer[out];
        buffer[out] = null;
        out = (out + 1) % buffer.length;
        count--;
        printState(consumerId, "消费", item);
        notifyAll();
        return item;
    }

    private void printState(String threadId, String action, String item) {
        System.out.println("线程 " + threadId + " " + action + "数据：" + item);
        System.out.println("缓冲区内容：" + Arrays.toString(buffer));
        System.out.println("写指针位置：" + in);
        System.out.println("读指针位置：" + out);
        System.out.println("当前数据数量：" + count);
        System.out.println("--------------------------------");
    }
}
