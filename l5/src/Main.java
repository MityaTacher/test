import java.sql.*;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Main main = new Main();

        try {
            main.create_database();

            try (Connection connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/currency_db",
                    "root",
                    "root")) {

                main.create_table(connection);

                while (true) {
                    System.out.println();
                    System.out.println("1 - show");
                    System.out.println("2 - add");
                    System.out.println("3 - edit");
                    System.out.println("4 - delete");
                    System.out.println("0 - exit");
                    System.out.print("enter: ");

                    int choice = scanner.nextInt();
                    scanner.nextLine();

                    switch (choice) {
                        case 1:
                            main.select(connection);
                            break;
                        case 2:
                            main.add_currency(connection, scanner);
                            break;
                        case 3:
                            main.edit_currency(connection, scanner);
                            break;
                        case 4:
                            main.delete_currency(connection, scanner);
                            break;
                        case 0:
                            return;
                        default:
                            System.out.println("durak");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("err: " + e.getMessage());
        }
    }

    public void create_database() throws SQLException {
        String sql = "CREATE DATABASE IF NOT EXISTS currency_db";

        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306",
                "root",
                "root");
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);
        }
    }

    public void create_table(Connection connection) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS currency (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    name VARCHAR(45) NOT NULL,
                    rate DECIMAL(10,4) NOT NULL,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                        ON UPDATE CURRENT_TIMESTAMP
                )
                """;

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    public void select(Connection connection) throws SQLException {
        String sql = "SELECT * FROM currency";

        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                System.out.println(
                        result.getInt("id") + " " +
                                result.getString("name") + " " +
                                result.getDouble("rate") + " " +
                                result.getTimestamp("updated_at")
                );
            }
        }
    }

    public void add_currency(
            Connection connection,
            Scanner scanner
    ) throws SQLException {

        System.out.print("name: ");
        String name = scanner.nextLine();

        System.out.print("kurs: ");
        double rate = scanner.nextDouble();
        scanner.nextLine();

        String sql = "INSERT INTO currency (name, rate) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setDouble(2, rate);

            statement.executeUpdate();
        }
    }

    public void edit_currency(
            Connection connection,
            Scanner scanner
    ) throws SQLException {

        System.out.print("id: ");
        int id = scanner.nextInt();

        System.out.print("new kurs: ");
        double rate = scanner.nextDouble();
        scanner.nextLine();

        String sql = "UPDATE currency SET rate = ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, rate);
            statement.setInt(2, id);

            int rows = statement.executeUpdate();

            if (rows == 0) {
                System.out.println("not found");
            }
        }
    }

    public void delete_currency(
            Connection connection,
            Scanner scanner
    ) throws SQLException {

        System.out.print("id: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        String sql = "DELETE FROM currency WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int rows = statement.executeUpdate();

            if (rows == 0) {
                System.out.println("not found");
            }
        }
    }
}