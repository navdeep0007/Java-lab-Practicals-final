package lab04;

/** Labs 4-6: Create threads by extending Thread and implementing Runnable. */
public class ThreadCreationDemo {
    private static class MyThread extends Thread {
        MyThread() { super("Thread-Subclass"); }
        @Override public void run() {
            for (int i = 1; i <= 5; i++) {
                System.out.println(getName() + " -> " + i);
                try { Thread.sleep(150); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); return; }
            }
        }
    }

    private static class MyRunnable implements Runnable {
        @Override public void run() {
            for (int i = 1; i <= 5; i++) {
                System.out.println(Thread.currentThread().getName() + " -> " + i);
                try { Thread.sleep(150); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); return; }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = new MyThread();
        Thread second = new Thread(new MyRunnable(), "Runnable-Thread");
        System.out.println("Starting both threads. Their output may interleave.");
        first.start();
        second.start();
        first.join();
        second.join();
        System.out.println("Both threads have completed.");
    }
}
