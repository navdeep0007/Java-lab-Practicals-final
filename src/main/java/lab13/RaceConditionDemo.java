package lab13;

/** Labs 13-15: Compare unsynchronized and synchronized counter updates. */
public class RaceConditionDemo {
    private static class UnsafeCounter {
        private int value;
        void increment() {
            int current = value;
            if ((current & 255) == 0) Thread.yield();
            value = current + 1;
        }
        int getValue() { return value; }
    }

    private static class SafeCounter {
        private int value;
        synchronized void increment() { value++; }
        synchronized int getValue() { return value; }
    }

    private static void runThreads(Runnable increment, int threadCount, int repetitions) throws InterruptedException {
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < repetitions; j++) increment.run();
            }, "Counter-" + (i + 1));
            threads[i].start();
        }
        for (Thread thread : threads) thread.join();
    }

    public static void main(String[] args) throws InterruptedException {
        int workers = 6, repetitions = 100_000;
        UnsafeCounter unsafe = new UnsafeCounter();
        runThreads(unsafe::increment, workers, repetitions);
        int expected = workers * repetitions;
        System.out.println("Expected count: " + expected);
        System.out.println("Without synchronization: " + unsafe.getValue());
        System.out.println("A race condition may cause a lost update; the exact result can vary.");

        SafeCounter safe = new SafeCounter();
        runThreads(safe::increment, workers, repetitions);
        System.out.println("With synchronized method: " + safe.getValue());
    }
}
