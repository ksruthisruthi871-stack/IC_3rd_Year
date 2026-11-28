import java.sql.*;

import java.util.Scanner;

public class JDBC {

    public static void main(String[] args) {

        String url = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/hack");
        String username = System.getenv().getOrDefault("DB_USER", "root");
        String password = System.getenv("DB_PASSWORD");

        Scanner sc = new Scanner(System.in);

        if (password == null || password.isBlank()) {
            System.out.println("Set DB_PASSWORD before running this program.");
            sc.close();
            return;
        }

        try {

            Connection con = DriverManager.getConnection(url, username, password);

            System.out.println("Database Connected !!!!!!");

            String insertQuery = "INSERT INTO customers VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(insertQuery);

            ps.setInt(1, 121);

            ps.setString(2, "Sruthi");

            ps.setString(3, "sruthi@123gmail.com");

            ps.setString(4, "9087654376");

            ps.setString(5, "Chennai");

            ps.executeUpdate();

            System.out.println("Customer inserted successfully!");

            System.out.print("\nEnter Customer ID to Search: ");

            int searchId = sc.nextInt();

            String searchQuery = "SELECT * FROM customers WHERE customer_id = ?";

            PreparedStatement ps2 = con.prepareStatement(searchQuery);

            ps2.setInt(1, searchId);

            ResultSet rs2 = ps2.executeQuery();

            if (rs2.next()) {

                System.out.println("Customer Found:");

                System.out.println("Customer ID: " + rs2.getInt("customer_id"));

                System.out.println("Customer Name: " + rs2.getString("customer_name"));

                System.out.println("Email: " + rs2.getString("email"));

            } else {

                System.out.println("Customer ID does not exist.");

            }

            sc.nextLine();

            System.out.print("\nEnter Customer Phone Number: ");

            String phone = sc.nextLine();

            String phoneQuery = "SELECT * FROM customers WHERE phone = ?";

            PreparedStatement ps3 = con.prepareStatement(phoneQuery);

            ps3.setString(1, phone);

            ResultSet rs3 = ps3.executeQuery();

            if (rs3.next()) {

                System.out.println("Customer Found:");

                System.out.println("Customer ID: " + rs3.getInt("customer_id"));

                System.out.println("Customer Name: " + rs3.getString("customer_name"));

                System.out.println("Phone: " + rs3.getString("phone"));

                System.out.println("City: " + rs3.getString("city"));

            } else {

                System.out.println("Customer not found.");

            }

            System.out.print("\nEnter City: ");

            String city = sc.nextLine();

            String cityQuery = "SELECT * FROM customers WHERE city = ?";

            PreparedStatement ps4 = con.prepareStatement(cityQuery);

            ps4.setString(1, city);

            ResultSet rs4 = ps4.executeQuery();

            boolean found = false;

            while (rs4.next()) {

                found = true;

                System.out.println("Customer ID: " + rs4.getInt("customer_id"));

                System.out.println("Customer Name: " + rs4.getString("customer_name"));

                System.out.println("Phone: " + rs4.getString("phone"));

                System.out.println("City: " + rs4.getString("city"));

            }

            if (!found) {

                System.out.println("No customers found in this city.");

            }

            rs4.close();

            ps4.close();

            rs3.close();

            ps3.close();

            rs2.close();

            ps2.close();

            ps.close();

            con.close();

        } catch (Exception e) {

            System.out.println(e);

        }

        sc.close();

    }

}