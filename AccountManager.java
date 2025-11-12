package banking_system;

import java.sql.*;
import java.util.Scanner;

public class AccountManager {
    private Connection conn;
    private Scanner scanner;

    public AccountManager(Connection conn, Scanner scanner) {
        this.conn = conn;
        this.scanner = scanner;
    }

    // Debit
    public void debitMoney(long accNo) {
        try {
            System.out.print("Enter amount to debit: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Enter your PIN: ");
            String pin = scanner.nextLine();

            conn.setAutoCommit(false);

            String sql = "SELECT balance, security_pin FROM accounts WHERE account_number = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, accNo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                String dbPin = rs.getString("security_pin");

                if (!dbPin.equals(pin)) {
                    System.out.println("❌ Invalid PIN!");
                    conn.rollback();
                    return;
                }

                if (balance < amount) {
                    System.out.println("❌ Insufficient balance!");
                    conn.rollback();
                    return;
                }

                sql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setDouble(1, amount);
                pstmt.setLong(2, accNo);
                pstmt.executeUpdate();

                conn.commit();
                System.out.println("✅ Debit successful! Remaining balance: " + (balance - amount));
            }

        } catch (Exception e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // Credit
    public void creditMoney(long accNo) {
        try {
            System.out.print("Enter amount to credit: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Enter your PIN: ");
            String pin = scanner.nextLine();

            String sql = "SELECT security_pin FROM accounts WHERE account_number = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, accNo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                if (!rs.getString("security_pin").equals(pin)) {
                    System.out.println("❌ Invalid PIN!");
                    return;
                }

                sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setDouble(1, amount);
                pstmt.setLong(2, accNo);
                pstmt.executeUpdate();

                System.out.println("✅ Credit successful!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Transfer
    public void transferMoney(long senderAccNo) {
        try {
            System.out.print("Enter receiver account number: ");
            long receiverAccNo = scanner.nextLong();
            System.out.print("Enter amount to transfer: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Enter your PIN: ");
            String pin = scanner.nextLine();

            conn.setAutoCommit(false);

            String sql = "SELECT balance, security_pin FROM accounts WHERE account_number = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, senderAccNo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                String dbPin = rs.getString("security_pin");

                if (!dbPin.equals(pin)) {
                    System.out.println("❌ Invalid PIN!");
                    conn.rollback();
                    return;
                }

                if (balance < amount) {
                    System.out.println("❌ Insufficient balance!");
                    conn.rollback();
                    return;
                }

                // Debit sender
                sql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setDouble(1, amount);
                pstmt.setLong(2, senderAccNo);
                pstmt.executeUpdate();

                // Credit receiver
                sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setDouble(1, amount);
                pstmt.setLong(2, receiverAccNo);
                pstmt.executeUpdate();

                conn.commit();
                System.out.println("✅ Transfer successful!");

            } else {
                System.out.println("❌ Sender account not found!");
                conn.rollback();
            }

        } catch (Exception e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // Balance
    public void getBalance(long accNo) {
        try {
            System.out.print("Enter your PIN: ");
            String pin = scanner.nextLine();

            String sql = "SELECT balance, security_pin FROM accounts WHERE account_number = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, accNo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                if (!rs.getString("security_pin").equals(pin)) {
                    System.out.println("❌ Invalid PIN!");
                    return;
                }
                System.out.println("💰 Current Balance: " + rs.getDouble("balance"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
