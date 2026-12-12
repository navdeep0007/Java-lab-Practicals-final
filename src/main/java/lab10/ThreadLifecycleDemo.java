package lab10;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

/** Labs 10-12: Thread states, daemon thread and thread priorities. */
public class ThreadLifecycleDemo {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch waitingGate = new CountDownLatch(1);
        CountDownLatch waitingStarted = new CountDownLatch(1);
        Thread waitingThread = new Thread(() -> {
            waitingStarted.countDown();
            try { waitingGate.await(); }
            catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        }, "Waiting-Thread");

        System.out.println("State before start: " + waitingThread.getState()); // NEW

        AtomicBoolean keepRunning = new AtomicBoolean(true);
        CountDownLatch runnableStarted = new CountDownLatch(1);
        Thread runnableThread = new Thread(() -> {
            runnableStarted.countDown();
            while (keepRunning.get()) Thread.onSpinWait();
        }, "Runnable-State-Thread");
        runnableThread.start();
        runnableStarted.await();
        waitUntilState(runnableThread, Thread.State.RUNNABLE);
        System.out.println("State while executing: " + runnableThread.getState()); // RUNNABLE
        keepRunning.set(false);
        runnableThread.join();

        waitingThread.start();
        waitingStarted.await();
        waitUntilState(waitingThread, Thread.State.WAITING);
        System.out.println("State while waiting on latch: " + waitingThread.getState());
        waitingGate.countDown();
        waitingThread.join();
        System.out.println("State after completion: " + waitingThread.getState()); // TERMINATED

        CountDownLatch sleepingStarted = new CountDownLatch(1);
        Thread timedThread = new Thread(() -> {
            sleepingStarted.countDown();
            try { Thread.sleep(1_500); }
            catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        }, "Timed-Waiting-Thread");
        timedThread.start();
        sleepingStarted.await();
        waitUntilState(timedThread, Thread.State.TIMED_WAITING);
        System.out.println("State while sleeping: " + timedThread.getState());
        timedThread.join();
        System.out.println("State after sleep and completion: " + timedThread.getState());

        Thread daemon = new Thread(() -> {
            System.out.println("Daemon thread is running. Daemon=" + Thread.currentThread().isDaemon());
        }, "Demo-Daemon");
        daemon.setDaemon(true); // Must be set before start().
        daemon.setPriority(Thread.MIN_PRIORITY);
        Thread normal = new Thread(() -> System.out.println("Normal thread priority=" + Thread.currentThread().getPriority()), "Normal-Thread");
        normal.setPriority(Thread.MAX_PRIORITY);
        System.out.println("Daemon priority=" + daemon.getPriority() + ", normal priority=" + normal.getPriority());
        daemon.start();
        normal.start();
        daemon.join();
        normal.join();
        System.out.println("Note: priority is a scheduling hint; it does not guarantee execution order.");
    }

    private static void waitUntilState(Thread thread, Thread.State expected) throws InterruptedException {
        long deadline = System.nanoTime() + 2_000_000_000L;
        while (thread.getState() != expected && thread.isAlive() && System.nanoTime() < deadline) {
            Thread.sleep(5);
        }
    }
}
