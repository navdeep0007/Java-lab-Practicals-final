package lab43;

import common.DBConnection;
import java.sql.*;

/** Labs 43-46: ResultSetMetaData and DatabaseMetaData. */
public class JdbcMetadataDemo {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            DBConnection.ensureStudentTable(con);
            try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM Student")) {
                ResultSetMetaData meta = rs.getMetaData();
                System.out.println("--- ResultSetMetaData ---");
                System.out.println("Column count: " + meta.getColumnCount());
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    System.out.printf("Column %d: %s | SQL type: %s | Java class: %s%n",
                            i, meta.getColumnName(i), meta.getColumnTypeName(i), meta.getColumnClassName(i));
                }
            }

            DatabaseMetaData dbMeta = con.getMetaData();
            System.out.println("\n--- DatabaseMetaData ---");
            System.out.println("Database product: " + dbMeta.getDatabaseProductName());
            System.out.println("Database version: " + dbMeta.getDatabaseProductVersion());
            System.out.println("JDBC driver: " + dbMeta.getDriverName());
            System.out.println("Driver version: " + dbMeta.getDriverVersion());
            System.out.println("\nTables in current database:");
            try (ResultSet tables = dbMeta.getTables(con.getCatalog(), null, "%", new String[]{"TABLE"})) {
                while (tables.next()) System.out.println("- " + tables.getString("TABLE_NAME"));
            }
        } catch (SQLException ex) {
            System.err.println("Metadata query failed: " + ex.getMessage());
        }
    }
}
