package lab52;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/** Labs 52-55: Intermediate and terminal operations from the Stream API. */
public class StreamOperationsDemo {
    public static void main(String[] args) {
        List<Integer> numbers = Arrays.asList(5, 2, 8, 2, 9, 1, 6, 9, 4, 3);
        System.out.println("Original list: " + numbers);

        System.out.println("filter(even) + map(square) + sorted: " +
                numbers.stream().filter(n -> n % 2 == 0).map(n -> n * n).sorted().toList());
        System.out.println("distinct: " + numbers.stream().distinct().toList());
        System.out.println("sorted descending: " + numbers.stream().sorted((a, b) -> b - a).toList());
        System.out.println("limit(4): " + numbers.stream().limit(4).toList());
        System.out.println("skip(4): " + numbers.stream().skip(4).toList());
        System.out.println("count: " + numbers.stream().count());
        OptionalInt minimum = numbers.stream().mapToInt(Integer::intValue).min();
        OptionalInt maximum = numbers.stream().mapToInt(Integer::intValue).max();
        System.out.println("min: " + (minimum.isPresent() ? minimum.getAsInt() : "none"));
        System.out.println("max: " + (maximum.isPresent() ? maximum.getAsInt() : "none"));
        System.out.println("findFirst after sorted: " + numbers.stream().sorted().findFirst().orElse(null));
        System.out.println("anyMatch(number > 8): " + numbers.stream().anyMatch(n -> n > 8));

        // Compare a stream operation with a conventional loop.
        long streamEvenCount = numbers.stream().filter(n -> n % 2 == 0).count();
        long loopEvenCount = 0;
        for (int number : numbers) if (number % 2 == 0) loopEvenCount++;
        System.out.println("Even count using Stream: " + streamEvenCount);
        System.out.println("Even count using loop: " + loopEvenCount);

        int sumOfSquares = IntStream.rangeClosed(1, 5).map(n -> n * n).sum();
        System.out.println("Sum of squares from 1 to 5: " + sumOfSquares);
    }
}
