package lab28;

import common.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Labs 28-30: Connect with DriverManager and use Statement for INSERT and SELECT. */
public class JdbcStatementDemo {
    public static void main(String[] args) {
        String createTable = "CREATE TABLE IF NOT EXISTS Student ("
                + "id INT PRIMARY KEY, name VARCHAR(100) NOT NULL, "
                + "course VARCHAR(100) NOT NULL, marks DOUBLE NOT NULL)";
        String insert = "INSERT INTO Student (id, name, course, marks) VALUES "
                + "(9001, 'Demo Student', 'Java', 88.5) "
                + "ON DUPLICATE KEY UPDATE name='Demo Student', course='Java', marks=88.5";
        String select = "SELECT id, name, course, marks FROM Student ORDER BY id";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(createTable);
            System.out.println("Student table is ready.");
            int affected = statement.executeUpdate(insert);
            System.out.println("INSERT/UPSERT affected rows: " + affected);
            try (ResultSet resultSet = statement.executeQuery(select)) {
                System.out.println("\nStudent records:");
                while (resultSet.next()) {
                    System.out.printf("%d | %s | %s | %.2f%n",
                            resultSet.getInt("id"), resultSet.getString("name"),
                            resultSet.getString("course"), resultSet.getDouble("marks"));
                }
            }
        } catch (SQLException ex) {
            printSqlError(ex);
        }
    }

    static void printSqlError(SQLException ex) {
        System.err.println("Database error: " + ex.getMessage());
        System.err.println("SQL state: " + ex.getSQLState() + ", error code: " + ex.getErrorCode());
    }
}
