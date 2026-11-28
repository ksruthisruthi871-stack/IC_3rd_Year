import java.sql.*;
import java.util.Scanner;

public class Main4 {

    static final String URL = "jdbc:mysql://localhost:3306/customer_db";
    static final String USER = "root";
    static final String PASSWORD = "Admin@123";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Database Connected Successfully!");

            System.out.print("Enter Customer ID: ");
            int customerId = Integer.parseInt(sc.nextLine());

            String selectSql = "SELECT * FROM customers WHERE customer_id = ?";

            try (PreparedStatement ps = con.prepareStatement(selectSql)) {

                ps.setInt(1, customerId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        System.out.println("\n===== EXISTING CUSTOMER DETAILS =====");
                        System.out.println("Customer ID: " +
                                rs.getInt("customer_id"));
                        System.out.println("Customer Name: " +
                                rs.getString("customer_name"));
                        System.out.println("Existing Email: " +
                                rs.getString("email"));
                        System.out.println("Existing Phone: " +
                                rs.getString("phone"));

                        System.out.print("\nEnter New Email: ");
                        String newEmail = sc.nextLine();

                        System.out.print("Enter New Phone Number: ");
                        String newPhone = sc.nextLine();

                        if (newEmail.isBlank() || newPhone.isBlank()) {
                            System.out.println("Email and Phone are required!");
                            return;
                        }

                        String updateSql =
                                "UPDATE customers SET email = ?, phone = ? " +
                                "WHERE customer_id = ?";

                        try (PreparedStatement updatePs =
                                     con.prepareStatement(updateSql)) {

                            updatePs.setString(1, newEmail);
                            updatePs.setString(2, newPhone);
                            updatePs.setInt(3, customerId);

                            int rows = updatePs.executeUpdate();

                            if (rows > 0) {
                                System.out.println(
                                        "\nCustomer Details Updated Successfully!");
                            } else {
                                System.out.println("No Changes Were Made!");
                            }
                        }

                        displayUpdatedDetails(con, customerId);

                    } else {
                        System.out.println("Customer ID Not Found!");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Please Enter a Valid Customer ID!");
        }

        sc.close();
    }

    static void displayUpdatedDetails(Connection con, int customerId)
            throws SQLException {

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("\n===== UPDATED CUSTOMER DETAILS =====");
                    System.out.println("Customer ID: " +
                            rs.getInt("customer_id"));
                    System.out.println("Customer Name: " +
                            rs.getString("customer_name"));
                    System.out.println("Updated Email: " +
                            rs.getString("email"));
                    System.out.println("Updated Phone: " +
                            rs.getString("phone"));
                }
            }
        }
    }
}