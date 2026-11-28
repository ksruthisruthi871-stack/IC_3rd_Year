import java.sql.*;
import java.util.Scanner;

public class Main5 {

    static final String URL = "jdbc:mysql://localhost:3306/sales_db";
    static final String USER = "root";
    static final String PASSWORD = "Admin@123";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Database Connected Successfully!");

            int choice;

            do {
                System.out.println("\n===== SALES REVENUE REPORT =====");
                System.out.println("1. Display All Sales");
                System.out.println("2. Calculate Total Revenue");
                System.out.println("3. Calculate Average Sales Amount");
                System.out.println("4. Find Highest Sales Amount");
                System.out.println("5. Find Lowest Sales Amount");
                System.out.println("6. Count Total Transactions");
                System.out.println("7. Display Sales By Date");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");

                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        displayAllSales(con);
                        break;

                    case 2:
                        calculateTotalRevenue(con);
                        break;

                    case 3:
                        calculateAverageSales(con);
                        break;

                    case 4:
                        findHighestSale(con);
                        break;

                    case 5:
                        findLowestSale(con);
                        break;

                    case 6:
                        countTransactions(con);
                        break;

                    case 7:
                        displaySalesByDate(con);
                        break;

                    case 8:
                        System.out.println("Thank you!");
                        break;

                    default:
                        System.out.println("Invalid Choice!");
                }

            } while (choice != 8);

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Please Enter a Valid Choice!");
        }

        sc.close();
    }

    static void displayAllSales(Connection con) throws SQLException {

        String sql = "SELECT * FROM sales ORDER BY sale_id";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n===== ALL SALES RECORDS =====");

            while (rs.next()) {
                found = true;
                displayRecord(rs);
            }

            if (!found) {
                System.out.println("No Sales Records Found!");
            }
        }
    }

    static void calculateTotalRevenue(Connection con) throws SQLException {

        String sql = "SELECT SUM(sales_amount) AS total_revenue FROM sales";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                double total = rs.getDouble("total_revenue");
                System.out.printf("Total Revenue: Rs. %.2f\n", total);
            }
        }
    }

    static void calculateAverageSales(Connection con) throws SQLException {

        String sql = "SELECT AVG(sales_amount) AS average_sales FROM sales";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                double average = rs.getDouble("average_sales");
                System.out.printf("Average Sales Amount: Rs. %.2f\n", average);
            }
        }
    }

    static void findHighestSale(Connection con) throws SQLException {

        String sql = "SELECT MAX(sales_amount) AS highest_sale FROM sales";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.printf("Highest Sales Amount: Rs. %.2f\n",
                        rs.getDouble("highest_sale"));
            }
        }
    }

    static void findLowestSale(Connection con) throws SQLException {

        String sql = "SELECT MIN(sales_amount) AS lowest_sale FROM sales";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.printf("Lowest Sales Amount: Rs. %.2f\n",
                        rs.getDouble("lowest_sale"));
            }
        }
    }

    static void countTransactions(Connection con) throws SQLException {

        String sql = "SELECT COUNT(*) AS total_transactions FROM sales";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("Total Transactions: " +
                        rs.getInt("total_transactions"));
            }
        }
    }

    static void displaySalesByDate(Connection con) throws SQLException {

        System.out.print("Enter Sale Date (YYYY-MM-DD): ");
        String saleDate = sc.nextLine();

        String sql = "SELECT * FROM sales WHERE sale_date = ? ORDER BY sale_id";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(saleDate));

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                System.out.println("\n===== SALES ON " + saleDate + " =====");

                while (rs.next()) {
                    found = true;
                    displayRecord(rs);
                }

                if (!found) {
                    System.out.println("No Sales Found For This Date!");
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid Date! Use YYYY-MM-DD format.");
        }
    }

    static void displayRecord(ResultSet rs) throws SQLException {

        System.out.println("\nSale ID: " + rs.getInt("sale_id"));
        System.out.println("Product Name: " + rs.getString("product_name"));
        System.out.println("Quantity: " + rs.getInt("quantity"));
        System.out.printf("Sales Amount: Rs. %.2f\n",
                rs.getDouble("sales_amount"));
        System.out.println("Sale Date: " + rs.getDate("sale_date"));
    }
}