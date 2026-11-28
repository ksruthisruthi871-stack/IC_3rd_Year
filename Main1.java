import java.sql.*;
import java.util.Scanner;

public class Main1 {

    static final String URL = "jdbc:mysql://localhost:3306/company_db";
    static final String USER = "root";
    static final String PASSWORD = "Admin@123";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Connected to Company Database");

            int choice;

            do {
                System.out.println("\n===== EMPLOYEE DEPARTMENT REPORT =====");
                System.out.println("1. Display Employees By Department");
                System.out.println("2. Count Employees In Each Department");
                System.out.println("3. Calculate Average Salary");
                System.out.println("4. Exit");
                System.out.print("Enter your choice: ");

                choice = sc.nextInt();
                sc.nextLine();

                try {
                    switch (choice) {
                        case 1:
                            displayEmployeesByDepartment(con);
                            break;
                        case 2:
                            countEmployeesByDepartment(con);
                            break;
                        case 3:
                            calculateAverageSalary(con);
                            break;
                        case 4:
                            System.out.println("Thank you for using Employee Department Report!");
                            break;
                        default:
                            System.out.println("Invalid choice. Try again.");
                    }
                } catch (SQLException e) {
                    System.out.println("Database Error: " + e.getMessage());
                }

            } while (choice != 4);

        } catch (SQLException e) {
            System.out.println("Connection Error: " + e.getMessage());
        }

        sc.close();
    }

    static void displayEmployeesByDepartment(Connection con) throws SQLException {

        System.out.print("Enter Department Name: ");
        String department = sc.nextLine();

        String sql = "SELECT * FROM employees WHERE department = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, department);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("\nEmployee ID: " + rs.getInt("employee_id"));
                    System.out.println("Employee Name: " + rs.getString("employee_name"));
                    System.out.println("Department: " + rs.getString("department"));
                    System.out.println("Salary: " + rs.getDouble("salary"));
                    System.out.println("--------------------------------");
                }

                if (!found) {
                    System.out.println("No employees found in this department.");
                }
            }
        }
    }

    static void countEmployeesByDepartment(Connection con) throws SQLException {

        String sql = "SELECT department, COUNT(*) AS employee_count " +
                     "FROM employees GROUP BY department";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== DEPARTMENT-WISE EMPLOYEE COUNT =====");

            while (rs.next()) {
                System.out.println("Department: " + rs.getString("department"));
                System.out.println("Total Employees: " + rs.getInt("employee_count"));
                System.out.println("--------------------------------");
            }
        }
    }

    static void calculateAverageSalary(Connection con) throws SQLException {

        String sql = "SELECT AVG(salary) AS average_salary FROM employees";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                double average = rs.getDouble("average_salary");
                System.out.printf("Average Employee Salary: Rs. %.2f%n", average);
            }
        }
    }
}
