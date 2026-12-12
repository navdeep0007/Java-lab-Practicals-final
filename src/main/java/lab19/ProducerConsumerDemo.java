package lab19;

import java.util.ArrayDeque;
import java.util.Queue;

/** Labs 19-21: Bounded-buffer producer-consumer using wait(), notify() and notifyAll(). */
public class ProducerConsumerDemo {
    private static final class BoundedBuffer {
        private final Queue<Integer> queue = new ArrayDeque<>();
        private final int capacity;
        BoundedBuffer(int capacity) { this.capacity = capacity; }

        public synchronized void put(int item, boolean useNotifyAll) throws InterruptedException {
            while (queue.size() == capacity) {
                System.out.println("Producer: buffer full; waiting.");
                wait();
            }
            queue.add(item);
            System.out.println("Produced " + item + " | buffer=" + queue);
            signal(useNotifyAll);
        }

        public synchronized int take(boolean useNotifyAll) throws InterruptedException {
            while (queue.isEmpty()) {
                System.out.println("Consumer: buffer empty; waiting.");
                wait();
            }
            int item = queue.remove();
            System.out.println("Consumed " + item + " | buffer=" + queue);
            signal(useNotifyAll);
            return item;
        }

        private void signal(boolean useNotifyAll) {
            if (useNotifyAll) notifyAll();
            else notify();
        }
    }

    private static void runExample(boolean useNotifyAll) throws InterruptedException {
        System.out.println("\n=== Running with " + (useNotifyAll ? "notifyAll()" : "notify()") + " ===");
        BoundedBuffer buffer = new BoundedBuffer(3);
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 8; i++) {
                    buffer.put(i, useNotifyAll);
                    Thread.sleep(120);
                }
            } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        }, "Producer");
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 8; i++) {
                    buffer.take(useNotifyAll);
                    Thread.sleep(220);
                }
            } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        }, "Consumer");
        producer.start(); consumer.start();
        producer.join(); consumer.join();
    }

    public static void main(String[] args) throws InterruptedException {
        runExample(false);
        runExample(true);
        System.out.println("Both producer-consumer demonstrations completed.");
    }
}
