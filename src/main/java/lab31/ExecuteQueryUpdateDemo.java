package lab31;

import common.DBConnection;
import java.sql.*;
import java.util.Scanner;

/** Labs 31-33: executeUpdate() for INSERT/UPDATE/DELETE and executeQuery() for SELECT. */
public class ExecuteQueryUpdateDemo {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in); Connection con = DBConnection.getConnection()) {
            DBConnection.ensureStudentTable(con);
            System.out.print("Student ID to insert: "); int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Name: "); String name = sc.nextLine().trim();
            System.out.print("Course: "); String course = sc.nextLine().trim();
            System.out.print("Marks: "); double marks = Double.parseDouble(sc.nextLine().trim());

            String insert = "INSERT INTO Student(id, name, course, marks) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                ps.setInt(1, id); ps.setString(2, name); ps.setString(3, course); ps.setDouble(4, marks);
                System.out.println("Rows inserted: " + ps.executeUpdate());
            }

            System.out.print("ID whose marks should be updated: "); int updateId = Integer.parseInt(sc.nextLine().trim());
            System.out.print("New marks: "); double newMarks = Double.parseDouble(sc.nextLine().trim());
            try (PreparedStatement ps = con.prepareStatement("UPDATE Student SET marks=? WHERE id=?")) {
                ps.setDouble(1, newMarks); ps.setInt(2, updateId);
                System.out.println("Rows updated: " + ps.executeUpdate());
            }

            System.out.print("ID to delete (enter -1 to skip): "); int deleteId = Integer.parseInt(sc.nextLine().trim());
            if (deleteId != -1) {
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM Student WHERE id=?")) {
                    ps.setInt(1, deleteId);
                    System.out.println("Rows deleted: " + ps.executeUpdate());
                }
            }

            try (PreparedStatement ps = con.prepareStatement("SELECT id, name, course, marks FROM Student ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                System.out.println("\nCurrent student records:");
                while (rs.next()) System.out.printf("%d | %s | %s | %.2f%n",
                        rs.getInt("id"), rs.getString("name"), rs.getString("course"), rs.getDouble("marks"));
            }
        } catch (NumberFormatException ex) {
            System.err.println("Invalid numeric input: " + ex.getMessage());
        } catch (SQLException ex) {
            System.err.println("SQL error [" + ex.getSQLState() + "/" + ex.getErrorCode() + "]: " + ex.getMessage());
        }
    }
}
