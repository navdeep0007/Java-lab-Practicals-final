package lab16;

/** Labs 16-18: Compare a synchronized block with a synchronized method. */
public class SynchronizedBlockDemo {
    private static class BlockBasedService {
        private int total;
        void addWithBlock(int amount) {
            System.out.println(Thread.currentThread().getName() + " is preparing an update.");
            synchronized (this) { // Only the shared-state operation is locked.
                total += amount;
                System.out.println(Thread.currentThread().getName() + " updated total to " + total);
            }
            System.out.println(Thread.currentThread().getName() + " finished non-critical work.");
        }
        int getTotal() { synchronized (this) { return total; } }
    }

    private static class MethodBasedService {
        private int total;
        synchronized void add(int amount) { // The whole method is protected.
            System.out.println(Thread.currentThread().getName() + " updated total to " + (total + amount));
            total += amount;
        }
        synchronized int getTotal() { return total; }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- Synchronized block: lock only the critical section ---");
        BlockBasedService blockService = new BlockBasedService();
        Thread a = new Thread(() -> blockService.addWithBlock(10), "Block-A");
        Thread b = new Thread(() -> blockService.addWithBlock(20), "Block-B");
        a.start(); b.start(); a.join(); b.join();
        System.out.println("Final block-based total: " + blockService.getTotal());

        System.out.println("\n--- Synchronized method: lock the complete method ---");
        MethodBasedService methodService = new MethodBasedService();
        Thread c = new Thread(() -> methodService.add(10), "Method-A");
        Thread d = new Thread(() -> methodService.add(20), "Method-B");
        c.start(); d.start(); c.join(); d.join();
        System.out.println("Final method-based total: " + methodService.getTotal());
    }
}
