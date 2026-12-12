package lab07;

/** Labs 7-9: Demonstrates sleep(), join() and interrupt(). */
public class ThreadControlDemo {
    public static void main(String[] args) throws InterruptedException {
        Thread sleeper = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                try {
                    System.out.println("Sleeper: working step " + i);
                    Thread.sleep(1_000);
                } catch (InterruptedException ex) {
                    System.out.println("Sleeper: interrupted while sleeping; stopping safely.");
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, "Sleeper");

        Thread task = new Thread(() -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println("Task thread: step " + i);
                try { Thread.sleep(250); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); return; }
            }
        }, "Task-Thread");

        sleeper.start();
        task.start();
        task.join(); // Main waits for Task-Thread to finish first.
        System.out.println("Main: Task-Thread finished because join() returned.");
        sleeper.interrupt(); // Interrupts the sleeping thread.
        sleeper.join();
        System.out.println("Main: both threads have finished.");
    }
}
