package banking_system;

import java.sql.*;
import java.util.Scanner;

public class BankingApp {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/banking";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "vikram";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Scanner scanner = new Scanner(System.in)) {

            User user = new User(conn, scanner);
            Accounts accounts = new Accounts(conn, scanner);
            AccountManager accountManager = new AccountManager(conn, scanner);

            while (true) {
                System.out.println("\n=== Welcome to Banking System ===");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine();

                if (choice == 1) {
                    user.register();
                } else if (choice == 2) {
                    String email = user.login();
                    if (email != null) {
                        // fetch full name for account creation
                        String fullName = null;
                        PreparedStatement pstmt = conn.prepareStatement("SELECT full_name FROM user WHERE email = ?");
                        pstmt.setString(1, email);
                        ResultSet rs = pstmt.executeQuery();
                        if (rs.next()) {
                            fullName = rs.getString("full_name");
                        }

                        if (!accounts.accountExists(email)) {
                            System.out.println("No bank account found! Do you want to open one? (yes/no): ");
                            String ans = scanner.nextLine();
                            if (ans.equalsIgnoreCase("yes")) {
                                accounts.openAccount(email, fullName);
                            }
                        }

                        long accNo = accounts.getAccountNumber(email);
                        if (accNo == -1) continue;

                        while (true) {
                            System.out.println("\n=== Dashboard ===");
                            System.out.println("1. Debit Money");
                            System.out.println("2. Credit Money");
                            System.out.println("3. Transfer Money");
                            System.out.println("4. Check Balance");
                            System.out.println("5. Logout");
                            System.out.print("Enter choice: ");
                            int ch = scanner.nextInt();
                            scanner.nextLine();

                            if (ch == 1) accountManager.debitMoney(accNo);
                            else if (ch == 2) accountManager.creditMoney(accNo);
                            else if (ch == 3) accountManager.transferMoney(accNo);
                            else if (ch == 4) accountManager.getBalance(accNo);
                            else if (ch == 5) break;
                            else System.out.println("❌ Invalid choice!");
                        }
                    }
                } else if (choice == 3) {
                    System.out.println("👋 Thank you for using our Banking System!");
                    break;
                } else {
                    System.out.println("❌ Invalid choice!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
