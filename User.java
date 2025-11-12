package banking_system;

import java.sql.*;
import java.util.Scanner;

public class User {
    private Connection conn;
    private Scanner scanner;

    public User(Connection conn, Scanner scanner) {
        this.conn = conn;
        this.scanner = scanner;
    }

    // Register new user
    public void register() {
        try {
            System.out.print("Enter full name: ");
            String name = scanner.nextLine();
            System.out.print("Enter email: ");
            String email = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            if (userExists(email)) {
                System.out.println("❌ User already exists with this email!");
                return;
            }

            String sql = "INSERT INTO user(full_name, email, password) VALUES(?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, password);
            pstmt.executeUpdate();
            System.out.println("✅ Registration successful!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Login
    public String login() {
        try {
            System.out.print("Enter email: ");
            String email = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            String sql = "SELECT * FROM user WHERE email = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("✅ Login successful! Welcome " + rs.getString("full_name"));
                return email;
            } else {
                System.out.println("❌ Invalid credentials!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Check if user exists
    public boolean userExists(String email) {
        try {
            String sql = "SELECT * FROM user WHERE email = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
