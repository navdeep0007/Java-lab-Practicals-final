package lab50;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Labs 50-51: Lambda expressions, Comparator and common functional interfaces. */
public class LambdaFunctionalDemo {
    private record Employee(int id, String name, double salary) { }

    public static void main(String[] args) {
        List<Employee> employees = new ArrayList<>(List.of(
                new Employee(103, "Meera", 72000),
                new Employee(101, "Arjun", 54000),
                new Employee(104, "Zoya", 88000),
                new Employee(102, "Kabir", 64000)));

        System.out.println("--- Sort using anonymous Comparator class ---");
        employees.sort(new Comparator<Employee>() {
            @Override public int compare(Employee a, Employee b) {
                return Double.compare(a.salary(), b.salary());
            }
        });
        employees.forEach(System.out::println);

        System.out.println("\n--- Sort using lambda expression ---");
        employees.sort((a, b) -> Double.compare(b.salary(), a.salary()));
        employees.forEach(System.out::println);

        Predicate<Employee> highSalary = employee -> employee.salary() >= 65_000;
        Function<Employee, String> employeeLabel = employee -> employee.name() + " (₹" + employee.salary() + ")";
        Consumer<String> printer = System.out::println;
        Supplier<Employee> sampleEmployee = () -> new Employee(999, "New Employee", 50_000);

        System.out.println("\nEmployees with salary >= 65000:");
        employees.stream().filter(highSalary).map(employeeLabel).forEach(printer);
        System.out.println("Supplier created: " + sampleEmployee.get());
    }
}
