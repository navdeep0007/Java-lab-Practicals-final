package lab01;

import java.util.*;

/** Labs 1-3: ArrayList, HashSet, HashMap and Comparator. */
public class StudentRecordManager {
    private static final Scanner SC = new Scanner(System.in);
    private final List<Student> students = new ArrayList<>();
    private final Set<Integer> uniqueIds = new HashSet<>();
    private final Set<String> uniqueNames = new HashSet<>();
    private final Map<Integer, Student> byId = new HashMap<>();

    private static final class Student {
        private final int rollNo;
        private String name;
        private double marks;

        Student(int rollNo, String name, double marks) {
            this.rollNo = rollNo;
            this.name = name;
            this.marks = marks;
        }
        int getRollNo() { return rollNo; }
        String getName() { return name; }
        double getMarks() { return marks; }
        void setName(String name) { this.name = name; }
        void setMarks(double marks) { this.marks = marks; }
        @Override public String toString() {
            return String.format("Roll No: %d | Name: %s | Marks: %.2f", rollNo, name, marks);
        }
    }

    private void addStudent() {
        int id = readInt("Enter roll number: ");
        String name = readText("Enter student name: ");
        double marks = readDouble("Enter marks: ");
        if (uniqueIds.contains(id)) {
            System.out.println("A student with this roll number already exists.");
            return;
        }
        if (uniqueNames.contains(name.toLowerCase(Locale.ROOT))) {
            System.out.println("A student with this name already exists (names are treated as unique).");
            return;
        }
        Student student = new Student(id, name, marks);
        students.add(student);
        uniqueIds.add(id);
        uniqueNames.add(name.toLowerCase(Locale.ROOT));
        byId.put(id, student);
        System.out.println("Student added successfully.");
    }

    private void displayStudents() {
        if (students.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }
        students.forEach(System.out::println);
    }

    private void searchStudent() {
        int id = readInt("Enter roll number to search: ");
        Student student = byId.get(id);
        System.out.println(student == null ? "Student not found." : student);
    }

    private void updateStudent() {
        int id = readInt("Enter roll number to update: ");
        Student student = byId.get(id);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        String newName = readText("Enter new name: ");
        String normalized = newName.toLowerCase(Locale.ROOT);
        if (!student.getName().equalsIgnoreCase(newName) && uniqueNames.contains(normalized)) {
            System.out.println("Another student already uses that name.");
            return;
        }
        uniqueNames.remove(student.getName().toLowerCase(Locale.ROOT));
        student.setName(newName);
        uniqueNames.add(normalized);
        student.setMarks(readDouble("Enter new marks: "));
        System.out.println("Student updated successfully.");
    }

    private void deleteStudent() {
        int id = readInt("Enter roll number to delete: ");
        Student student = byId.remove(id);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        students.remove(student);
        uniqueIds.remove(id);
        uniqueNames.remove(student.getName().toLowerCase(Locale.ROOT));
        System.out.println("Student deleted successfully.");
    }

    private void sortByMarks() {
        students.sort(Comparator.comparingDouble(Student::getMarks).reversed()
                .thenComparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
        System.out.println("Records sorted by marks (highest first).");
        displayStudents();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(SC.nextLine().trim()); }
            catch (NumberFormatException ex) { System.out.println("Please enter a valid whole number."); }
        }
    }
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(SC.nextLine().trim());
                if (Double.isFinite(value) && value >= 0 && value <= 100) return value;
                System.out.println("Marks must be between 0 and 100.");
            } catch (NumberFormatException ex) { System.out.println("Please enter a valid number."); }
        }
    }
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SC.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Value cannot be empty.");
        }
    }

    public static void main(String[] args) {
        StudentRecordManager app = new StudentRecordManager();
        while (true) {
            System.out.println("\n=== STUDENT RECORD MANAGER (Labs 1-3) ===");
            System.out.println("1. Add  2. Display  3. Search  4. Update  5. Delete  6. Sort by marks  0. Exit");
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> app.addStudent();
                case 2 -> app.displayStudents();
                case 3 -> app.searchStudent();
                case 4 -> app.updateStudent();
                case 5 -> app.deleteStudent();
                case 6 -> app.sortByMarks();
                case 0 -> { System.out.println("Goodbye."); return; }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }
}
