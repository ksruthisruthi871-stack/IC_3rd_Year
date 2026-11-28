import java.sql.*;
import java.util.Scanner;

public class Hello1 {

    static final String URL = "jdbc:mysql://localhost:3306/electricity_db";
    static final String USER = "root";
    static final String PASSWORD = "Admin@123";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Connected to Electricity Database");

            int choice;

            do {
                System.out.println("\n===== ELECTRICITY BILL MANAGEMENT =====");
                System.out.println("1. Insert Electricity Bill");
                System.out.println("2. Display All Bills");
                System.out.println("3. Search Bill By ID");
                System.out.println("4. Display Unpaid Bills");
                System.out.println("5. Display Customers Consuming More Than 200 Units");
                System.out.println("6. Update Payment Status");
                System.out.println("7. Display Total Unpaid Amount");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");

                choice = sc.nextInt();
                sc.nextLine();

                try {
                    switch (choice) {
                        case 1:
                            insertBill(con);
                            break;
                        case 2:
                            displayAllBills(con);
                            break;
                        case 3:
                            searchBillById(con);
                            break;
                        case 4:
                            displayUnpaidBills(con);
                            break;
                        case 5:
                            displayHighConsumptionCustomers(con);
                            break;
                        case 6:
                            updatePaymentStatus(con);
                            break;
                        case 7:
                            displayTotalUnpaidAmount(con);
                            break;
                        case 8:
                            System.out.println("Thank you for using Electricity Bill Management!");
                            break;
                        default:
                            System.out.println("Invalid choice. Try again.");
                    }
                } catch (SQLException e) {
                    System.out.println("Database Error: " + e.getMessage());
                }

            } while (choice != 8);

        } catch (SQLException e) {
            System.out.println("Connection Error: " + e.getMessage());
        }

        sc.close();
    }

    static void insertBill(Connection con) throws SQLException {

        System.out.print("Enter Bill ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Units Consumed: ");
        int units = sc.nextInt();

        System.out.print("Enter Bill Amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        if (units < 0 || amount < 0) {
            System.out.println("Units and amount cannot be negative.");
            return;
        }

        String sql = "INSERT INTO electricity_bills VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, units);
            ps.setDouble(4, amount);
            ps.setString(5, "Unpaid");

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Electricity bill inserted successfully!");
            }
        }
    }

    static void displayAllBills(Connection con) throws SQLException {

        String sql = "SELECT * FROM electricity_bills";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayBill(rs);
            }

            if (!found) {
                System.out.println("No electricity bills found.");
            }
        }
    }

    static void searchBillById(Connection con) throws SQLException {

        System.out.print("Enter Bill ID: ");
        int id = sc.nextInt();

        String sql = "SELECT * FROM electricity_bills WHERE bill_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    displayBill(rs);
                } else {
                    System.out.println("Bill not found.");
                }
            }
        }
    }

    static void displayUnpaidBills(Connection con) throws SQLException {

        String sql = "SELECT * FROM electricity_bills WHERE LOWER(payment_status) = 'unpaid'";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayBill(rs);
            }

            if (!found) {
                System.out.println("No unpaid bills found.");
            }
        }
    }

    static void displayHighConsumptionCustomers(Connection con) throws SQLException {

        String sql = "SELECT * FROM electricity_bills WHERE units_consumed > 200";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayBill(rs);
            }

            if (!found) {
                System.out.println("No customers consumed more than 200 units.");
            }
        }
    }

    static void updatePaymentStatus(Connection con) throws SQLException {

        System.out.print("Enter Bill ID: ");
        int id = sc.nextInt();

        String sql = "UPDATE electricity_bills SET payment_status = 'Paid' WHERE bill_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Payment status updated successfully!");
            } else {
                System.out.println("Bill ID not found.");
            }
        }
    }

    static void displayTotalUnpaidAmount(Connection con) throws SQLException {

        String sql = "SELECT SUM(amount) AS total_unpaid FROM electricity_bills WHERE LOWER(payment_status) = 'unpaid'";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                double total = rs.getDouble("total_unpaid");
                System.out.println("Total Unpaid Amount: " + total);
            }
        }
    }

    static void displayBill(ResultSet rs) throws SQLException {

        System.out.println("\nBill ID: " + rs.getInt("bill_id"));
        System.out.println("Customer Name: " + rs.getString("customer_name"));
        System.out.println("Units Consumed: " + rs.getInt("units_consumed"));
        System.out.println("Amount: " + rs.getDouble("amount"));
        System.out.println("Payment Status: " + rs.getString("payment_status"));
        System.out.println("--------------------------------");
    }
}
