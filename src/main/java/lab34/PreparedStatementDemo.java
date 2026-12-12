package lab34;

import common.DBConnection;
import java.sql.*;
import java.util.Scanner;

/** Labs 34-36: Use PreparedStatement placeholders and typed parameter setters. */
public class PreparedStatementDemo {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in); Connection con = DBConnection.getConnection()) {
            DBConnection.ensureStudentTable(con);
            System.out.println("1. Insert  2. Search by ID  3. Update marks");
            System.out.print("Choose: "); int choice = Integer.parseInt(sc.nextLine().trim());
            switch (choice) {
                case 1 -> {
                    System.out.print("ID: "); int id = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Name: "); String name = sc.nextLine().trim();
                    System.out.print("Course: "); String course = sc.nextLine().trim();
                    System.out.print("Marks: "); double marks = Double.parseDouble(sc.nextLine().trim());
                    String sql = "INSERT INTO Student(id, name, course, marks) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setInt(1, id); ps.setString(2, name); ps.setString(3, course); ps.setDouble(4, marks);
                        System.out.println("Rows inserted: " + ps.executeUpdate());
                    }
                }
                case 2 -> {
                    System.out.print("ID to search: "); int id = Integer.parseInt(sc.nextLine().trim());
                    try (PreparedStatement ps = con.prepareStatement("SELECT * FROM Student WHERE id=?")) {
                        ps.setInt(1, id);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) System.out.printf("%d | %s | %s | %.2f%n",
                                    rs.getInt("id"), rs.getString("name"), rs.getString("course"), rs.getDouble("marks"));
                            else System.out.println("Student not found.");
                        }
                    }
                }
                case 3 -> {
                    System.out.print("ID to update: "); int id = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("New marks: "); double marks = Double.parseDouble(sc.nextLine().trim());
                    try (PreparedStatement ps = con.prepareStatement("UPDATE Student SET marks=? WHERE id=?")) {
                        ps.setDouble(1, marks); ps.setInt(2, id);
                        System.out.println("Rows updated: " + ps.executeUpdate());
                    }
                }
                default -> System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException ex) {
            System.err.println("Please enter a valid number: " + ex.getMessage());
        } catch (SQLException ex) {
            System.err.println("SQL error [" + ex.getSQLState() + "/" + ex.getErrorCode() + "]: " + ex.getMessage());
        }
    }
}
