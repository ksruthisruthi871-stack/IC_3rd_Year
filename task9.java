
import java.sql.*;
import java.util.Scanner;

public class task9 {

    static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/online_order_db");
    static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    static final String PASSWORD = System.getenv("DB_PASSWORD");

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        if (PASSWORD == null || PASSWORD.isBlank()) {
            System.out.println("Set DB_PASSWORD before running this program.");
            return;
        }

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Connected to Online Order Database");

            int choice;

            do {
                System.out.println("\n===== ONLINE ORDER MANAGEMENT =====");
                System.out.println("1. Insert New Order");
                System.out.println("2. Display All Orders");
                System.out.println("3. Search Order By ID");
                System.out.println("4. Display Orders By Customer");
                System.out.println("5. Update Order Status");
                System.out.println("6. Display Pending Orders");
                System.out.println("7. Delete Cancelled Order");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");

                choice = sc.nextInt();
                sc.nextLine();

                try {
                    switch (choice) {
                        case 1:
                            insertOrder(con);
                            break;
                        case 2:
                            displayAllOrders(con);
                            break;
                        case 3:
                            searchOrderById(con);
                            break;
                        case 4:
                            displayOrdersByCustomer(con);
                            break;
                        case 5:
                            updateOrderStatus(con);
                            break;
                        case 6:
                            displayPendingOrders(con);
                            break;
                        case 7:
                            deleteCancelledOrder(con);
                            break;
                        case 8:
                            System.out.println("Thank you for using Online Order Management!");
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

    static void insertOrder(Connection con) throws SQLException {

        System.out.print("Enter Order ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Customer Name: ");
        String customer = sc.nextLine();

        System.out.print("Enter Product Name: ");
        String product = sc.nextLine();

        System.out.print("Enter Quantity: ");
        int quantity = sc.nextInt();

        System.out.print("Enter Total Amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        if (quantity <= 0 || amount < 0) {
            System.out.println("Quantity must be positive and amount cannot be negative.");
            return;
        }

        String sql = "INSERT INTO orders VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, customer);
            ps.setString(3, product);
            ps.setInt(4, quantity);
            ps.setDouble(5, amount);
            ps.setString(6, "Pending");

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Order inserted successfully!");
            }
        }
    }

    static void displayAllOrders(Connection con) throws SQLException {

        String sql = "SELECT * FROM orders";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayOrder(rs);
            }

            if (!found) {
                System.out.println("No orders found.");
            }
        }
    }

    static void searchOrderById(Connection con) throws SQLException {

        System.out.print("Enter Order ID: ");
        int id = sc.nextInt();

        String sql = "SELECT * FROM orders WHERE order_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    displayOrder(rs);
                } else {
                    System.out.println("Order not found.");
                }
            }
        }
    }

    static void displayOrdersByCustomer(Connection con) throws SQLException {

        System.out.print("Enter Customer Name: ");
        String customer = sc.nextLine();

        String sql = "SELECT * FROM orders WHERE customer_name = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customer);

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;

                while (rs.next()) {
                    found = true;
                    displayOrder(rs);
                }

                if (!found) {
                    System.out.println("No orders found for this customer.");
                }
            }
        }
    }

    static void updateOrderStatus(Connection con) throws SQLException {

        System.out.print("Enter Order ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.println("Available Statuses: Pending, Shipped, Delivered, Cancelled");
        System.out.print("Enter New Order Status: ");
        String status = sc.nextLine().trim();

        if (!status.equalsIgnoreCase("Pending")
                && !status.equalsIgnoreCase("Shipped")
                && !status.equalsIgnoreCase("Delivered")
                && !status.equalsIgnoreCase("Cancelled")) {
            System.out.println("Invalid order status.");
            return;
        }

        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Order status updated successfully!");
            } else {
                System.out.println("Order ID not found.");
            }
        }
    }

    static void displayPendingOrders(Connection con) throws SQLException {

        String sql = "SELECT * FROM orders WHERE LOWER(order_status) = 'pending'";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayOrder(rs);
            }

            if (!found) {
                System.out.println("No pending orders found.");
            }
        }
    }

    static void deleteCancelledOrder(Connection con) throws SQLException {

        System.out.print("Enter Order ID to delete: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM orders WHERE order_id = ? AND LOWER(order_status) = 'cancelled'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Cancelled order deleted successfully!");
            } else {
                System.out.println("Order not found or its status is not Cancelled.");
            }
        }
    }

    static void displayOrder(ResultSet rs) throws SQLException {

        System.out.println("\nOrder ID: " + rs.getInt("order_id"));
        System.out.println("Customer Name: " + rs.getString("customer_name"));
        System.out.println("Product Name: " + rs.getString("product_name"));
        System.out.println("Quantity: " + rs.getInt("quantity"));
        System.out.println("Total Amount: " + rs.getDouble("total_amount"));
        System.out.println("Order Status: " + rs.getString("order_status"));
        System.out.println("--------------------------------");
    }
}
