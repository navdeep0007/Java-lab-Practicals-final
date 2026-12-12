package lab56;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.DoubleSummaryStatistics;

/** Labs 56-57: Collectors and grouped student analytics. */
public class CollectorsAnalyticsDemo {
    private record Student(int id, String name, String department, double marks) { }

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student(1, "Aarav", "CSE", 88),
                new Student(2, "Diya", "ECE", 72),
                new Student(3, "Kabir", "CSE", 39),
                new Student(4, "Meera", "IT", 91),
                new Student(5, "Zoya", "ECE", 56),
                new Student(6, "Rohan", "CSE", 67));

        List<Student> asList = students.stream().filter(s -> s.marks() >= 40).collect(Collectors.toList());
        Set<String> departments = students.stream().map(Student::department).collect(Collectors.toSet());
        String allNames = students.stream().map(Student::name).collect(Collectors.joining(", "));
        Map<String, List<Student>> byDepartment = students.stream().collect(Collectors.groupingBy(Student::department));
        Map<Boolean, List<Student>> passFail = students.stream().collect(Collectors.partitioningBy(s -> s.marks() >= 40));
        Map<String, Long> countByDepartment = students.stream().collect(Collectors.groupingBy(Student::department, Collectors.counting()));
        DoubleSummaryStatistics stats = students.stream().collect(Collectors.summarizingDouble(Student::marks));

        System.out.println("Passed students (toList): " + asList);
        System.out.println("Departments (toSet): " + departments);
        System.out.println("Names (joining): " + allNames);
        System.out.println("Group-wise records (groupingBy):");
        byDepartment.forEach((department, group) -> System.out.println(department + " -> " + group));
        System.out.println("Pass/fail groups (partitioningBy): " + passFail);
        System.out.println("Student count per department (counting): " + countByDepartment);
        System.out.printf("Marks summary: count=%d, average=%.2f, min=%.2f, max=%.2f, sum=%.2f%n",
                stats.getCount(), stats.getAverage(), stats.getMin(), stats.getMax(), stats.getSum());
    }
}
