package common;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Shared JDBC connection settings. Configure DB_URL, DB_USER and DB_PASSWORD environment variables. */
public final class DBConnection {
    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL",
                "jdbc:mysql://localhost:3306/java_lab?useSSL=false&serverTimezone=UTC");
        String user = System.getenv().getOrDefault("DB_USER", "root");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }

    public static void ensureStudentTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS Student ("
                + "id INT PRIMARY KEY, name VARCHAR(100) NOT NULL, "
                + "course VARCHAR(100) NOT NULL, marks DOUBLE NOT NULL)";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    public static void ensureAccountsTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS Accounts ("
                + "id INT PRIMARY KEY, holder VARCHAR(100) NOT NULL, balance DECIMAL(12,2) NOT NULL)";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
        String seed = "INSERT INTO Accounts (id, holder, balance) VALUES "
                + "(1001, 'Aarav', 5000.00), (1002, 'Ishita', 3000.00) "
                + "ON DUPLICATE KEY UPDATE id = id";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(seed);
        }
    }
}
