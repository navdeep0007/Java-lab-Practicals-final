package lab58;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Labs 58-60: Generic Box<T>, CSV reading, validation, search, update and writing. */
public class GenericsAndFileHandlingDemo {
    private static class Box<T> {
        private T value;
        void store(T value) { this.value = value; }
        T get() { return value; }
    }

    private record Student(int id, String name, String course, double marks) {
        Student withMarks(double newMarks) { return new Student(id, name, course, newMarks); }
        @Override public String toString() {
            return id + "," + name + "," + course + "," + marks;
        }
    }

    private static final Path DATA_FILE = Path.of("data", "students.csv");

    public static void main(String[] args) {
        demonstrateGenerics();
        try (Scanner sc = new Scanner(System.in)) {
            createSampleFileIfNeeded();
            List<Student> students = readStudents();
            System.out.println("\nStudents loaded from " + DATA_FILE + ":");
            students.forEach(System.out::println);

            System.out.print("Enter student ID to search: ");
            int searchId = Integer.parseInt(sc.nextLine().trim());
            Optional<Student> found = students.stream().filter(s -> s.id() == searchId).findFirst();
            System.out.println(found.map(s -> "Found: " + s).orElse("Student not found."));

            System.out.print("Enter student ID whose marks should be updated (or -1 to skip): ");
            int updateId = Integer.parseInt(sc.nextLine().trim());
            if (updateId != -1) {
                System.out.print("Enter new marks (0-100): ");
                double newMarks = Double.parseDouble(sc.nextLine().trim());
                if (newMarks < 0 || newMarks > 100) throw new IllegalArgumentException("Marks must be between 0 and 100.");
                boolean updated = false;
                for (int i = 0; i < students.size(); i++) {
                    if (students.get(i).id() == updateId) {
                        students.set(i, students.get(i).withMarks(newMarks));
                        updated = true;
                        break;
                    }
                }
                System.out.println(updated ? "Record updated." : "Student ID not found; no record changed.");
                writeStudents(students);
                System.out.println("Updated records saved to " + DATA_FILE.toAbsolutePath());
            }
        } catch (NumberFormatException ex) {
            System.err.println("Please enter valid numeric input: " + ex.getMessage());
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("File/data error: " + ex.getMessage());
        }
    }

    private static void demonstrateGenerics() {
        Box<String> stringBox = new Box<>();
        stringBox.store("Java Generics");
        Box<Integer> integerBox = new Box<>();
        integerBox.store(2026);
        Box<Student> studentBox = new Box<>();
        studentBox.store(new Student(50, "Sample Student", "Java", 90));
        System.out.println("Generic Box<String>: " + stringBox.get());
        System.out.println("Generic Box<Integer>: " + integerBox.get());
        System.out.println("Generic Box<Student>: " + studentBox.get());
    }

    private static void createSampleFileIfNeeded() throws IOException {
        Files.createDirectories(DATA_FILE.getParent());
        if (!Files.exists(DATA_FILE)) {
            try (BufferedWriter writer = Files.newBufferedWriter(DATA_FILE, StandardOpenOption.CREATE_NEW)) {
                writer.write("id,name,course,marks"); writer.newLine();
                writer.write("1,Aarav,Java,88.5"); writer.newLine();
                writer.write("2,Diya,DBMS,91.0"); writer.newLine();
                writer.write("3,Kabir,Python,76.5"); writer.newLine();
            }
        }
    }

    private static List<Student> readStudents() throws IOException {
        List<Student> students = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(DATA_FILE)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.toLowerCase().startsWith("id,")) continue;
                if (line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length != 4) {
                    System.out.println("Skipping invalid CSV row " + lineNumber + ": expected 4 columns.");
                    continue;
                }
                try {
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    String course = parts[2].trim();
                    double marks = Double.parseDouble(parts[3].trim());
                    if (id <= 0 || name.isEmpty() || course.isEmpty() || marks < 0 || marks > 100) {
                        System.out.println("Skipping invalid CSV values on row " + lineNumber + ".");
                        continue;
                    }
                    students.add(new Student(id, name, course, marks));
                } catch (NumberFormatException ex) {
                    System.out.println("Skipping row " + lineNumber + ": a numeric field is invalid.");
                }
            }
        }
        return students;
    }

    private static void writeStudents(List<Student> students) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(DATA_FILE)) {
            writer.write("id,name,course,marks");
            for (Student student : students) {
                writer.newLine();
                writer.write(student.toString());
            }
        }
    }
}
