import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class CreateEmployeeDatabase {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345";

    public static void main(String[] args) {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to MySQL server without specifying a database
            try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                 Statement statement = connection.createStatement()) {

                // Create database if not exists
                String createDatabaseSQL = "CREATE DATABASE IF NOT EXISTS employeedb";
                statement.executeUpdate(createDatabaseSQL);
                System.out.println("Database 'employeedb' created or already exists.");

                // Use the database
                String useDatabaseSQL = "USE employeedb";
                statement.executeUpdate(useDatabaseSQL);

                // Create employees table if not exists
                String createTableSQL = "CREATE TABLE IF NOT EXISTS employees (" +
                        "name VARCHAR(100) NOT NULL," +
                        "id VARCHAR(50) NOT NULL PRIMARY KEY," +
                        "dob DATE NOT NULL," +
                        "gender VARCHAR(10) NOT NULL," +
                        "contact VARCHAR(15) NOT NULL," +
                        "email VARCHAR(100) NOT NULL," +
                        "department VARCHAR(100) NOT NULL," +
                        "position VARCHAR(100) NOT NULL" +
                        ")";
                statement.executeUpdate(createTableSQL);
                System.out.println("Table 'employees' created or already exists.");
            }

        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("SQL Exception:");
            e.printStackTrace();
        }
    }
}
