import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class InsertEmployeeSampleData {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/employeedb?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345";

    public static void main(String[] args) {
        String insertSQL = "INSERT INTO employees (name, id, dob, gender, contact, email, department, position) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String[][] sampleData = {
            {"Alice Johnson", "E001", "1985-01-15", "Female", "1234567890", "alice.johnson@example.com", "HR", "Manager"},
            {"Bob Smith", "E002", "1979-05-22", "Male", "2345678901", "bob.smith@example.com", "IT", "Developer"},
            {"Carol White", "E003", "1990-03-10", "Female", "3456789012", "carol.white@example.com", "Finance", "Analyst"},
            {"David Brown", "E004", "1982-07-30", "Male", "4567890123", "david.brown@example.com", "Marketing", "Executive"},
            {"Eva Green", "E005", "1988-12-05", "Female", "5678901234", "eva.green@example.com", "Sales", "Representative"},
            {"Frank Harris", "E006", "1975-11-11", "Male", "6789012345", "frank.harris@example.com", "Operations", "Supervisor"},
            {"Grace Lee", "E007", "1992-09-19", "Female", "7890123456", "grace.lee@example.com", "IT", "Support"},
            {"Henry King", "E008", "1980-04-25", "Male", "8901234567", "henry.king@example.com", "HR", "Recruiter"},
            {"Ivy Scott", "E009", "1987-06-14", "Female", "9012345678", "ivy.scott@example.com", "Finance", "Accountant"},
            {"Jack Turner", "E010", "1991-08-08", "Male", "0123456789", "jack.turner@example.com", "Marketing", "Coordinator"}
        };

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                 PreparedStatement pst = connection.prepareStatement(insertSQL)) {

                for (String[] employee : sampleData) {
                    for (int i = 0; i < employee.length; i++) {
                        pst.setString(i + 1, employee[i]);
                    }
                    pst.executeUpdate();
                }
                System.out.println("Successfully inserted 10 sample employee records.");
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
