package lab25;

import java.util.concurrent.*;

/** Labs 25-27: Callable, Future and ScheduledExecutorService. */
public class CallableFutureDemo {
    private static long factorial(int number) {
        long result = 1;
        for (int i = 2; i <= number; i++) result *= i;
        return result;
    }

    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        try {
            Future<Integer> square = pool.submit(() -> 7 * 7);
            Future<Long> factorial = pool.submit(() -> factorial(5));
            Future<Integer> sum = pool.submit(() -> {
                int total = 0;
                for (int i = 1; i <= 10; i++) total += i;
                return total;
            });
            System.out.println("Square of 7 = " + square.get());
            System.out.println("Factorial of 5 = " + factorial.get());
            System.out.println("Sum from 1 to 10 = " + sum.get());

            ScheduledFuture<?> scheduled = scheduler.schedule(
                    () -> System.out.println("Scheduled task executed after the delay."),
                    2, TimeUnit.SECONDS);
            scheduled.get(); // Wait so the scheduled message is visible before exit.
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException ex) {
            System.err.println("A submitted task failed: " + ex.getCause());
        } finally {
            pool.shutdown();
            scheduler.shutdown();
        }
    }
}
