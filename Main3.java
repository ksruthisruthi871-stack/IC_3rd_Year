import java.sql.*;
import java.util.Scanner;
import java.security.SecureRandom;
import java.security.MessageDigest;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.SecretKeyFactory;
import java.util.Base64;

public class Main3 {

    static final String URL = "jdbc:mysql://localhost:3306/login_db";
    static final String USER = "root";
    static final String PASSWORD = "Admin@123";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Database Connected Successfully!");

            int choice;

            do {
                System.out.println("\n===== LOGIN AUTHENTICATION SYSTEM =====");
                System.out.println("1. User Registration");
                System.out.println("2. User Login");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");

                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        registerUser(con);
                        break;

                    case 2:
                        loginUser(con);
                        break;

                    case 3:
                        System.out.println("Thank you!");
                        break;

                    default:
                        System.out.println("Invalid Choice!");
                }

            } while (choice != 3);

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        sc.close();
    }

    static void registerUser(Connection con) throws Exception {

        System.out.print("Enter User ID: ");
        int userId = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        if (username.isBlank() || password.isBlank() || email.isBlank()) {
            System.out.println("All fields are required!");
            return;
        }

        String hashedPassword = hashPassword(password);

        String sql = "INSERT INTO users (user_id, username, password, email) " +
                     "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, username);
            ps.setString(3, hashedPassword);
            ps.setString(4, email);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("User Registered Successfully!");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("User ID or Username Already Exists!");
        }
    }

    static void loginUser(Connection con) throws Exception {

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String sql = "SELECT password FROM users WHERE username = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword = rs.getString("password");

                    if (verifyPassword(password, storedPassword)) {
                        System.out.println("Login Successful! Welcome " + username);
                    } else {
                        System.out.println("Invalid Username or Password!");
                    }

                } else {
                    System.out.println("Invalid Username or Password!");
                }
            }
        }
    }

    static String hashPassword(String password) throws Exception {

        int iterations = 65536;
        int keyLength = 256;

        byte[] salt = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, iterations, keyLength);

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();
        spec.clearPassword();

        return "PBKDF2$" + iterations + "$" +
                Base64.getEncoder().encodeToString(salt) + "$" +
                Base64.getEncoder().encodeToString(hash);
    }

    static boolean verifyPassword(String password, String storedPassword)
            throws Exception {

        String[] parts = storedPassword.split("\\$");

        if (parts.length != 4 || !parts[0].equals("PBKDF2")) {
            return false;
        }

        int iterations = Integer.parseInt(parts[1]);
        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] originalHash = Base64.getDecoder().decode(parts[3]);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, iterations, originalHash.length * 8);

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] newHash = factory.generateSecret(spec).getEncoded();
        spec.clearPassword();

        return MessageDigest.isEqual(originalHash, newHash);
    }
}