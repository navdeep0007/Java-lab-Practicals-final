package lab37;

import common.DBConnection;
import java.sql.*;
import java.util.Scanner;

/** Labs 37-39: Menu-driven JDBC CRUD application using PreparedStatement. */
public class JdbcCrudMenu {
    private static void add(Connection con, Scanner sc) throws SQLException {
        int id = readInt(sc, "ID: ");
        System.out.print("Name: "); String name = sc.nextLine().trim();
        System.out.print("Course: "); String course = sc.nextLine().trim();
        double marks = readDouble(sc, "Marks: ");
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO Student(id,name,course,marks) VALUES(?,?,?,?)")) {
            ps.setInt(1, id); ps.setString(2, name); ps.setString(3, course); ps.setDouble(4, marks);
            System.out.println("Rows added: " + ps.executeUpdate());
        }
    }
    private static void display(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM Student ORDER BY id"); ResultSet rs = ps.executeQuery()) {
            System.out.println("ID | Name | Course | Marks");
            while (rs.next()) System.out.printf("%d | %s | %s | %.2f%n", rs.getInt("id"), rs.getString("name"), rs.getString("course"), rs.getDouble("marks"));
        }
    }
    private static void search(Connection con, Scanner sc) throws SQLException {
        int id = readInt(sc, "ID to search: ");
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM Student WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) System.out.printf("%d | %s | %s | %.2f%n", rs.getInt("id"), rs.getString("name"), rs.getString("course"), rs.getDouble("marks"));
                else System.out.println("Student not found.");
            }
        }
    }
    private static void update(Connection con, Scanner sc) throws SQLException {
        int id = readInt(sc, "ID to update: ");
        System.out.print("New name: "); String name = sc.nextLine().trim();
        System.out.print("New course: "); String course = sc.nextLine().trim();
        double marks = readDouble(sc, "New marks: ");
        try (PreparedStatement ps = con.prepareStatement("UPDATE Student SET name=?, course=?, marks=? WHERE id=?")) {
            ps.setString(1, name); ps.setString(2, course); ps.setDouble(3, marks); ps.setInt(4, id);
            System.out.println("Rows updated: " + ps.executeUpdate());
        }
    }
    private static void delete(Connection con, Scanner sc) throws SQLException {
        int id = readInt(sc, "ID to delete: ");
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM Student WHERE id=?")) {
            ps.setInt(1, id); System.out.println("Rows deleted: " + ps.executeUpdate());
        }
    }
    private static int readInt(Scanner sc, String prompt) {
        while (true) { try { System.out.print(prompt); return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid integer."); } }
    }
    private static double readDouble(Scanner sc, String prompt) {
        while (true) { try { System.out.print(prompt); return Double.parseDouble(sc.nextLine().trim()); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid number."); } }
    }

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in); Connection con = DBConnection.getConnection()) {
            DBConnection.ensureStudentTable(con);
            while (true) {
                System.out.println("\n=== JDBC STUDENT CRUD ===");
                System.out.println("1-Add  2-Display All  3-Search by ID  4-Update  5-Delete  0-Exit");
                int choice = readInt(sc, "Choose: ");
                try {
                    switch (choice) {
                        case 1 -> add(con, sc);
                        case 2 -> display(con);
                        case 3 -> search(con, sc);
                        case 4 -> update(con, sc);
                        case 5 -> delete(con, sc);
                        case 0 -> { System.out.println("Exiting CRUD application."); return; }
                        default -> System.out.println("Invalid option.");
                    }
                } catch (SQLException ex) {
                    System.err.println("Database operation failed: " + ex.getMessage());
                }
            }
        } catch (SQLException ex) {
            System.err.println("Could not connect to database: " + ex.getMessage());
        }
    }
}
