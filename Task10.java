
import java.sql.*;
import java.util.Scanner;

public class Task10 {

    static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/hospital_db");
    static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    static final String PASSWORD = System.getenv("DB_PASSWORD");

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        if (PASSWORD == null || PASSWORD.isBlank()) {
            System.out.println("Set DB_PASSWORD before running this program.");
            return;
        }

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Connected to Hospital Database");

            int choice;

            do {
                System.out.println("\n===== HOSPITAL PATIENT REGISTRATION =====");
                System.out.println("1. Register New Patient");
                System.out.println("2. Display All Patients");
                System.out.println("3. Search Patient By ID");
                System.out.println("4. Search Patients By Disease");
                System.out.println("5. Update Assigned Doctor");
                System.out.println("6. Delete Patient Record");
                System.out.println("7. Display Patients By Doctor");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");

                choice = sc.nextInt();
                sc.nextLine();

                try {
                    switch (choice) {
                        case 1:
                            registerPatient(con);
                            break;
                        case 2:
                            displayAllPatients(con);
                            break;
                        case 3:
                            searchPatientById(con);
                            break;
                        case 4:
                            searchPatientsByDisease(con);
                            break;
                        case 5:
                            updateDoctor(con);
                            break;
                        case 6:
                            deletePatient(con);
                            break;
                        case 7:
                            displayPatientsByDoctor(con);
                            break;
                        case 8:
                            System.out.println("Thank you for using Hospital Patient Registration System!");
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

    static void registerPatient(Connection con) throws SQLException {

        System.out.print("Enter Patient ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Patient Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Age: ");
        int age = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Disease: ");
        String disease = sc.nextLine();

        System.out.print("Enter Doctor Name: ");
        String doctor = sc.nextLine();

        if (age <= 0) {
            System.out.println("Please enter a valid age.");
            return;
        }

        String sql = "INSERT INTO patients VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, age);
            ps.setString(4, disease);
            ps.setString(5, doctor);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient registered successfully!");
            }
        }
    }

    static void displayAllPatients(Connection con) throws SQLException {

        String sql = "SELECT * FROM patients";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayPatient(rs);
            }

            if (!found) {
                System.out.println("No patient records found.");
            }
        }
    }

    static void searchPatientById(Connection con) throws SQLException {

        System.out.print("Enter Patient ID: ");
        int id = sc.nextInt();

        String sql = "SELECT * FROM patients WHERE patient_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    displayPatient(rs);
                } else {
                    System.out.println("Patient not found.");
                }
            }
        }
    }

    static void searchPatientsByDisease(Connection con) throws SQLException {

        System.out.print("Enter Disease Name: ");
        String disease = sc.nextLine();

        String sql = "SELECT * FROM patients WHERE disease LIKE ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + disease + "%");

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;

                while (rs.next()) {
                    found = true;
                    displayPatient(rs);
                }

                if (!found) {
                    System.out.println("No patients found with this disease.");
                }
            }
        }
    }

    static void updateDoctor(Connection con) throws SQLException {

        System.out.print("Enter Patient ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter New Doctor Name: ");
        String doctor = sc.nextLine();

        String sql = "UPDATE patients SET doctor_name = ? WHERE patient_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, doctor);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Assigned doctor updated successfully!");
            } else {
                System.out.println("Patient ID not found.");
            }
        }
    }

    static void deletePatient(Connection con) throws SQLException {

        System.out.print("Enter Patient ID to Delete: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM patients WHERE patient_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient record deleted successfully!");
            } else {
                System.out.println("Patient ID not found.");
            }
        }
    }

    static void displayPatientsByDoctor(Connection con) throws SQLException {

        System.out.print("Enter Doctor Name: ");
        String doctor = sc.nextLine();

        String sql = "SELECT * FROM patients WHERE doctor_name = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, doctor);

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;

                while (rs.next()) {
                    found = true;
                    displayPatient(rs);
                }

                if (!found) {
                    System.out.println("No patients assigned to this doctor.");
                }
            }
        }
    }

    static void displayPatient(ResultSet rs) throws SQLException {

        System.out.println("\nPatient ID: " + rs.getInt("patient_id"));
        System.out.println("Patient Name: " + rs.getString("patient_name"));
        System.out.println("Age: " + rs.getInt("age"));
        System.out.println("Disease: " + rs.getString("disease"));
        System.out.println("Doctor Name: " + rs.getString("doctor_name"));
        System.out.println("--------------------------------");
    }
}
