import java.sql.*;
import java.util.Scanner;

public class Main2 {

    static final String URL = "jdbc:mysql://localhost:3306/attendance_db";
    static final String USER = "root";
    static final String PASSWORD = "Admin@123";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Database Connected Successfully!");

            int choice;

            do {
                System.out.println("\n===== STUDENT ATTENDANCE MANAGEMENT =====");
                System.out.println("1. Insert Attendance Details");
                System.out.println("2. Display All Attendance Records");
                System.out.println("3. Search Attendance By Student ID");
                System.out.println("4. Calculate Attendance Percentage");
                System.out.println("5. Update Attendance After New Class");
                System.out.println("6. Display Students Below 75%");
                System.out.println("7. Display Students Above 90%");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");

                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        insertAttendance(con);
                        break;

                    case 2:
                        displayAllAttendance(con);
                        break;

                    case 3:
                        searchAttendance(con);
                        break;

                    case 4:
                        calculateAttendance(con);
                        break;

                    case 5:
                        updateAttendance(con);
                        break;

                    case 6:
                        displayBelow75(con);
                        break;

                    case 7:
                        displayAbove90(con);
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
        }

        sc.close();
    }

    static void insertAttendance(Connection con) throws SQLException {

        System.out.print("Enter Attendance ID: ");
        int attendanceId = sc.nextInt();

        System.out.print("Enter Student ID: ");
        int studentId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Student Name: ");
        String studentName = sc.nextLine();

        System.out.print("Enter Total Classes: ");
        int totalClasses = sc.nextInt();

        System.out.print("Enter Attended Classes: ");
        int attendedClasses = sc.nextInt();

        if (totalClasses <= 0 || attendedClasses < 0 ||
                attendedClasses > totalClasses) {
            System.out.println("Invalid attendance details!");
            return;
        }

        double percentage = (attendedClasses * 100.0) / totalClasses;

        String sql = "INSERT INTO attendance VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, attendanceId);
            ps.setInt(2, studentId);
            ps.setString(3, studentName);
            ps.setInt(4, totalClasses);
            ps.setInt(5, attendedClasses);
            ps.setDouble(6, percentage);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Attendance Inserted Successfully!");
                System.out.printf("Attendance Percentage: %.2f%%\n", percentage);
            }
        }
    }

    static void displayAllAttendance(Connection con) throws SQLException {

        String sql = "SELECT * FROM attendance";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n===== ALL ATTENDANCE RECORDS =====");

            while (rs.next()) {
                found = true;
                displayRecord(rs);
            }

            if (!found) {
                System.out.println("No Attendance Records Found!");
            }
        }
    }

    static void searchAttendance(Connection con) throws SQLException {

        System.out.print("Enter Student ID: ");
        int studentId = sc.nextInt();

        String sql = "SELECT * FROM attendance WHERE student_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    found = true;
                    displayRecord(rs);
                }

                if (!found) {
                    System.out.println("Student Attendance Not Found!");
                }
            }
        }
    }

    static void calculateAttendance(Connection con) throws SQLException {

        System.out.print("Enter Student ID: ");
        int studentId = sc.nextInt();

        String sql = "SELECT student_name, total_classes, attended_classes " +
                     "FROM attendance WHERE student_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int total = rs.getInt("total_classes");
                    int attended = rs.getInt("attended_classes");

                    double percentage = (attended * 100.0) / total;

                    System.out.println("Student Name: " +
                            rs.getString("student_name"));
                    System.out.println("Total Classes: " + total);
                    System.out.println("Attended Classes: " + attended);
                    System.out.printf("Attendance Percentage: %.2f%%\n",
                            percentage);

                } else {
                    System.out.println("Student Attendance Not Found!");
                }
            }
        }
    }

    static void updateAttendance(Connection con) throws SQLException {

        System.out.print("Enter Student ID: ");
        int studentId = sc.nextInt();

        String selectSql = "SELECT total_classes, attended_classes " +
                           "FROM attendance WHERE student_id = ?";

        try (PreparedStatement selectPs = con.prepareStatement(selectSql)) {

            selectPs.setInt(1, studentId);

            try (ResultSet rs = selectPs.executeQuery()) {

                if (!rs.next()) {
                    System.out.println("Student Attendance Not Found!");
                    return;
                }

                int total = rs.getInt("total_classes");
                int attended = rs.getInt("attended_classes");

                System.out.println("Was the student present in the new class?");
                System.out.println("1. Yes");
                System.out.println("2. No");
                System.out.print("Enter choice: ");

                int present = sc.nextInt();

                if (present != 1 && present != 2) {
                    System.out.println("Invalid Choice!");
                    return;
                }

                total++;

                if (present == 1) {
                    attended++;
                }

                double percentage = (attended * 100.0) / total;

                String updateSql = "UPDATE attendance SET total_classes = ?, " +
                        "attended_classes = ?, attendance_percentage = ? " +
                        "WHERE student_id = ?";

                try (PreparedStatement updatePs =
                             con.prepareStatement(updateSql)) {

                    updatePs.setInt(1, total);
                    updatePs.setInt(2, attended);
                    updatePs.setDouble(3, percentage);
                    updatePs.setInt(4, studentId);

                    int rows = updatePs.executeUpdate();

                    if (rows > 0) {
                        System.out.println("Attendance Updated Successfully!");
                        System.out.println("Total Classes: " + total);
                        System.out.println("Attended Classes: " + attended);
                        System.out.printf("New Attendance Percentage: %.2f%%\n",
                                percentage);
                    }
                }
            }
        }
    }

    static void displayBelow75(Connection con) throws SQLException {

        String sql = "SELECT * FROM attendance " +
                     "WHERE attendance_percentage < 75";

        displayFilteredAttendance(con, sql, "STUDENTS BELOW 75% ATTENDANCE");
    }

    static void displayAbove90(Connection con) throws SQLException {

        String sql = "SELECT * FROM attendance " +
                     "WHERE attendance_percentage > 90";

        displayFilteredAttendance(con, sql, "STUDENTS ABOVE 90% ATTENDANCE");
    }

    static void displayFilteredAttendance(Connection con, String sql,
                                          String heading) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n===== " + heading + " =====");

            while (rs.next()) {
                found = true;
                displayRecord(rs);
            }

            if (!found) {
                System.out.println("No Matching Records Found!");
            }
        }
    }

    static void displayRecord(ResultSet rs) throws SQLException {

        System.out.println("\nAttendance ID: " +
                rs.getInt("attendance_id"));
        System.out.println("Student ID: " +
                rs.getInt("student_id"));
        System.out.println("Student Name: " +
                rs.getString("student_name"));
        System.out.println("Total Classes: " +
                rs.getInt("total_classes"));
        System.out.println("Attended Classes: " +
                rs.getInt("attended_classes"));
        System.out.printf("Attendance Percentage: %.2f%%\n",
                rs.getDouble("attendance_percentage"));
    }
}