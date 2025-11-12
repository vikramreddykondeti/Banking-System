package banking_system;

import java.sql.*;
import java.util.Scanner;

public class Accounts {
    private Connection conn;
    private Scanner scanner;

    public Accounts(Connection conn, Scanner scanner) {
        this.conn = conn;
        this.scanner = scanner;
    }

    // Open new bank account
    public void openAccount(String email, String fullName) {
        try {
            if (accountExists(email)) {
                System.out.println("❌ Account already exists for this user!");
                return;
            }

            System.out.print("Enter initial deposit: ");
            double balance = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("Set a 4-digit security PIN: ");
            String pin = scanner.nextLine();

            long accountNumber = generateAccountNumber();

            String sql = "INSERT INTO accounts(account_number, full_name, email, balance, security_pin) VALUES(?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, accountNumber);
            pstmt.setString(2, fullName);
            pstmt.setString(3, email);
            pstmt.setDouble(4, balance);
            pstmt.setString(5, pin);
            pstmt.executeUpdate();

            System.out.println("✅ Account created successfully! Your Account No: " + accountNumber);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Get account number by email
    public long getAccountNumber(String email) {
        try {
            String sql = "SELECT account_number FROM accounts WHERE email = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getLong("account_number");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // Check if account exists
    public boolean accountExists(String email) {
        try {
            String sql = "SELECT * FROM accounts WHERE email = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Generate account number
    private long generateAccountNumber() {
        try {
            String sql = "SELECT MAX(account_number) AS max_acc FROM accounts";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next() && rs.getLong("max_acc") != 0) {
                return rs.getLong("max_acc") + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 1000000001L; // starting account number
    }
}
