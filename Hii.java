
import java.sql.*;
import java.util.Scanner;

public class Hii {

    static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/library_db");
    static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    static final String PASSWORD = System.getenv("DB_PASSWORD");

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        if (PASSWORD == null || PASSWORD.isBlank()) {
            System.out.println("Set DB_PASSWORD before running this program.");
            return;
        }

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Connected to Library Database");

            int choice;

            do {
                System.out.println("\n===== LIBRARY BOOK MANAGEMENT =====");
                System.out.println("1. Add New Book");
                System.out.println("2. Display All Books");
                System.out.println("3. Search Book By ID");
                System.out.println("4. Search Books By Author");
                System.out.println("5. Display Books By Category");
                System.out.println("6. Update Available Copies");
                System.out.println("7. Display Books With Zero Copies");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");

                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1:
                        addBook(con);
                        break;
                    case 2:
                        displayAllBooks(con);
                        break;
                    case 3:
                        searchBookById(con);
                        break;
                    case 4:
                        searchBooksByAuthor(con);
                        break;
                    case 5:
                        displayBooksByCategory(con);
                        break;
                    case 6:
                        updateAvailableCopies(con);
                        break;
                    case 7:
                        displayUnavailableBooks(con);
                        break;
                    case 8:
                        System.out.println("Thank you for using Library Management System!");
                        break;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }

            } while (choice != 8);

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }

        sc.close();
    }

    static void addBook(Connection con) throws SQLException {

        System.out.print("Enter Book ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Book Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Author Name: ");
        String author = sc.nextLine();

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        System.out.print("Enter Available Copies: ");
        int copies = sc.nextInt();

        if (copies < 0) {
            System.out.println("Available copies cannot be negative.");
            return;
        }

        String sql = "INSERT INTO books VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, author);
            ps.setString(4, category);
            ps.setInt(5, copies);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Book added successfully!");
            }
        }
    }

    static void displayAllBooks(Connection con) throws SQLException {

        String sql = "SELECT book_id, book_name, author, category, available_copies FROM books";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayBook(rs);
            }

            if (!found) {
                System.out.println("No books found.");
            }
        }
    }

    static void searchBookById(Connection con) throws SQLException {

        System.out.print("Enter Book ID: ");
        int id = sc.nextInt();

        String sql = "SELECT book_id, book_name, author, category, available_copies "
                + "FROM books WHERE book_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    displayBook(rs);
                } else {
                    System.out.println("Book not found.");
                }
            }
        }
    }

    static void searchBooksByAuthor(Connection con) throws SQLException {

        System.out.print("Enter Author Name: ");
        String author = sc.nextLine();

        String sql = "SELECT book_id, book_name, author, category, available_copies "
                + "FROM books WHERE author LIKE ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + author + "%");

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;

                while (rs.next()) {
                    found = true;
                    displayBook(rs);
                }

                if (!found) {
                    System.out.println("No books found for this author.");
                }
            }
        }
    }

    static void displayBooksByCategory(Connection con) throws SQLException {

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        String sql = "SELECT book_id, book_name, author, category, available_copies "
                + "FROM books WHERE category = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, category);

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;

                while (rs.next()) {
                    found = true;
                    displayBook(rs);
                }

                if (!found) {
                    System.out.println("No books found in this category.");
                }
            }
        }
    }

    static void updateAvailableCopies(Connection con) throws SQLException {

        System.out.print("Enter Book ID: ");
        int id = sc.nextInt();

        System.out.print("Enter New Available Copies: ");
        int copies = sc.nextInt();

        if (copies < 0) {
            System.out.println("Available copies cannot be negative.");
            return;
        }

        String sql = "UPDATE books SET available_copies = ? WHERE book_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, copies);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Available copies updated successfully!");
            } else {
                System.out.println("Book ID not found.");
            }
        }
    }

    static void displayUnavailableBooks(Connection con) throws SQLException {

        String sql = "SELECT book_id, book_name, author, category, available_copies "
                + "FROM books WHERE available_copies = 0";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                displayBook(rs);
            }

            if (!found) {
                System.out.println("All books have available copies.");
            }
        }
    }

    static void displayBook(ResultSet rs) throws SQLException {

        System.out.println("\nBook ID: " + rs.getInt("book_id"));
        System.out.println("Book Name: " + rs.getString("book_name"));
        System.out.println("Author: " + rs.getString("author"));
        System.out.println("Category: " + rs.getString("category"));
        System.out.println("Available Copies: " + rs.getInt("available_copies"));
        System.out.println("--------------------------------");
    }
}
