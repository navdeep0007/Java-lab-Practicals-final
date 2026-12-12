package lab47;

import common.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

/** Labs 47-49: Transfer money using a transaction, commit and rollback. */
public class TransactionDemo {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in); Connection con = DBConnection.getConnection()) {
            DBConnection.ensureAccountsTable(con);
            System.out.println("Demo accounts: 1001 (Aarav) and 1002 (Ishita). Check balances in database first.");
            System.out.print("Source account ID: "); int from = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Destination account ID: "); int to = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Amount to transfer: "); BigDecimal amount = new BigDecimal(sc.nextLine().trim());
            if (from == to || amount.signum() <= 0) {
                System.out.println("Use two different accounts and an amount greater than zero.");
                return;
            }

            con.setAutoCommit(false);
            try {
                int debited;
                try (PreparedStatement debit = con.prepareStatement(
                        "UPDATE Accounts SET balance = balance - ? WHERE id = ? AND balance >= ?")) {
                    debit.setBigDecimal(1, amount); debit.setInt(2, from); debit.setBigDecimal(3, amount);
                    debited = debit.executeUpdate();
                }
                if (debited != 1) throw new SQLException("Source account not found or has insufficient balance.");

                int credited;
                try (PreparedStatement credit = con.prepareStatement(
                        "UPDATE Accounts SET balance = balance + ? WHERE id = ?")) {
                    credit.setBigDecimal(1, amount); credit.setInt(2, to);
                    credited = credit.executeUpdate();
                }
                if (credited != 1) throw new SQLException("Destination account does not exist.");

                con.commit();
                System.out.println("Transfer committed successfully.");
                displayBalances(con);
            } catch (SQLException ex) {
                try { con.rollback(); System.out.println("Transaction rolled back; no partial transfer was saved."); }
                catch (SQLException rollbackEx) { ex.addSuppressed(rollbackEx); }
                System.err.println("SQL state: " + ex.getSQLState());
                System.err.println("Error code: " + ex.getErrorCode());
                System.err.println("Message: " + ex.getMessage());
            } finally {
                try { con.setAutoCommit(true); }
                catch (SQLException ex) { System.err.println("Could not restore auto-commit: " + ex.getMessage()); }
            }
        } catch (NumberFormatException ex) {
            System.err.println("Invalid numeric input: " + ex.getMessage());
        } catch (SQLException ex) {
            System.err.println("Connection/setup error: " + ex.getMessage());
        }
    }

    private static void displayBalances(Connection con) throws SQLException {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT id, holder, balance FROM Accounts ORDER BY id")) {
            while (rs.next()) System.out.printf("%d | %s | %s%n", rs.getInt("id"), rs.getString("holder"), rs.getBigDecimal("balance"));
        }
    }
}
