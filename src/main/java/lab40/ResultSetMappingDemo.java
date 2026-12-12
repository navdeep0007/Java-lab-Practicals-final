package lab40;

import common.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Labs 40-42: Read ResultSet rows, map each row to a Java object and store in ArrayList. */
public class ResultSetMappingDemo {
    private record Student(int id, String name, String course, double marks, Date recordDate) {
        @Override public String toString() {
            return String.format("Student{id=%d, name='%s', course='%s', marks=%.2f, recordDate=%s}",
                    id, name, course, marks, recordDate);
        }
    }

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, name, course, marks, CURRENT_DATE AS record_date FROM Student ORDER BY id";
        try (Connection con = DBConnection.getConnection()) {
            DBConnection.ensureStudentTable(con);
            try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Student student = new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("course"),
                            rs.getDouble("marks"),
                            rs.getDate("record_date"));
                    students.add(student);
                }
            }
            System.out.println("Mapped " + students.size() + " row(s) into Java Student objects:");
            students.forEach(System.out::println);
        } catch (SQLException ex) {
            System.err.println("SQL error [" + ex.getSQLState() + "]: " + ex.getMessage());
        }
    }
}
