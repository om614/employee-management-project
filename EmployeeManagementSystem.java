import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Properties;
import java.util.regex.Pattern;
import org.jdatepicker.impl.UtilDateModel;
import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.DateComponentFormatter;

public class EmployeeManagementSystem extends JFrame {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/employeedb?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345";
    private Connection connection;

    public EmployeeManagementSystem() {
        setTitle("Employee Management System");
        setSize(500, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Employee Management System", SwingConstants.CENTER);
        titleLabel.setFont(new java.awt.Font("Serif", java.awt.Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout());

        JButton addEmployeeButton = new JButton("Add Employee");
        JButton deleteEmployeeButton = new JButton("Delete Employee");
        JButton updateEmployeeButton = new JButton("Update Employee");
        JButton searchEmployeeButton = new JButton("Search Employee");
        JButton showAllEmployeesButton = new JButton("Show All Employees");

        addEmployeeButton.addActionListener(e -> new AddEmployeeWindow());
        deleteEmployeeButton.addActionListener(e -> new DeleteEmployeeWindow());
        updateEmployeeButton.addActionListener(e -> new UpdateEmployeeWindow());
        searchEmployeeButton.addActionListener(e -> new SearchEmployeeWindow());
        showAllEmployeesButton.addActionListener(e -> new ShowAllEmployeesWindow());

        panel.add(addEmployeeButton);
        panel.add(deleteEmployeeButton);
        panel.add(updateEmployeeButton);
        panel.add(searchEmployeeButton);
        panel.add(showAllEmployeesButton);

        add(panel, BorderLayout.CENTER);

        connectToDatabase();

        setVisible(true);
    }

    private void connectToDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, " Database connection failed: " + e.getMessage());
            System.exit(0);
        }
    }

    // Add Employee Window
    class AddEmployeeWindow extends JFrame implements ActionListener {
        JLabel employeeName, employeeID, dobLabel, genderLabel, contactLabel, emailLabel;
        JLabel departmentLabel, positionLabel;
        JTextField jemployeeName, jemployeeID, contactField, emailField;
        JTextField departmentField, positionField;
        JRadioButton maleRadio, femaleRadio;
        ButtonGroup genderGroup;
        JButton addEmployee, reset;
        JDatePickerImpl datePicker;

        public AddEmployeeWindow() {
            setTitle("Add Employee");
            setSize(500, 500);
            setLocationRelativeTo(null);
            setLayout(null);

            employeeName = new JLabel("Employee Name");
            employeeName.setBounds(50, 20, 150, 30);
            add(employeeName);

            jemployeeName = new JTextField();
            jemployeeName.setBounds(250, 20, 200, 30);
            add(jemployeeName);

            employeeID = new JLabel("Employee ID");
            employeeID.setBounds(50, 60, 150, 30);
            add(employeeID);

            jemployeeID = new JTextField();
            jemployeeID.setBounds(250, 60, 200, 30);
            add(jemployeeID);

            dobLabel = new JLabel("Date of Birth");
            dobLabel.setBounds(50, 100, 150, 30);
            add(dobLabel);

            UtilDateModel model = new UtilDateModel();
            Properties p = new Properties();
            p.put("text.today", "Today");
            p.put("text.month", "Month");
            p.put("text.year", "Year");
            JDatePanelImpl datePanel = new JDatePanelImpl(model, p);
            datePicker = new JDatePickerImpl(datePanel, new DateComponentFormatter());
            datePicker.setBounds(250, 100, 200, 30);
            add(datePicker);

            genderLabel = new JLabel("Gender");
            genderLabel.setBounds(50, 140, 150, 30);
            add(genderLabel);

            maleRadio = new JRadioButton("Male");
            femaleRadio = new JRadioButton("Female");
            genderGroup = new ButtonGroup();
            genderGroup.add(maleRadio);
            genderGroup.add(femaleRadio);
            maleRadio.setBounds(250, 140, 70, 30);
            femaleRadio.setBounds(320, 140, 80, 30);
            add(maleRadio);
            add(femaleRadio);

            contactLabel = new JLabel("Contact");
            contactLabel.setBounds(50, 180, 150, 30);
            add(contactLabel);

            contactField = new JTextField();
            contactField.setBounds(250, 180, 200, 30);
            add(contactField);
            contactField.addKeyListener(new KeyAdapter() {
                public void keyTyped(KeyEvent e) {
                    char ch = e.getKeyChar();
                    if (!Character.isDigit(ch) || contactField.getText().length() >= 10) {
                        e.consume();
                    }
                }
            });

            emailLabel = new JLabel("Email");
            emailLabel.setBounds(50, 220, 150, 30);
            add(emailLabel);

            emailField = new JTextField();
            emailField.setBounds(250, 220, 200, 30);
            add(emailField);

            departmentLabel = new JLabel("Department");
            departmentLabel.setBounds(50, 260, 150, 30);
            add(departmentLabel);

            departmentField = new JTextField();
            departmentField.setBounds(250, 260, 200, 30);
            add(departmentField);

            positionLabel = new JLabel("Position");
            positionLabel.setBounds(50, 300, 150, 30);
            add(positionLabel);

            positionField = new JTextField();
            positionField.setBounds(250, 300, 200, 30);
            add(positionField);

            addEmployee = new JButton("Add Employee");
            addEmployee.setBounds(150, 350, 150, 30);
            add(addEmployee);
            addEmployee.addActionListener(this);

            reset = new JButton("Reset");
            reset.setBounds(320, 350, 100, 30);
            add(reset);
            reset.addActionListener(e -> clearFields());

            setVisible(true);
        }

        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == addEmployee) {
                addEmployee();
            }
        }

        private void addEmployee() {
            String name = jemployeeName.getText().trim();
            String id = jemployeeID.getText().trim();
            java.util.Date selectedDate = (java.util.Date) datePicker.getModel().getValue();
            String dob = (selectedDate != null) ? new SimpleDateFormat("yyyy-MM-dd").format(selectedDate) : "";
            String gender = maleRadio.isSelected() ? "Male" : (femaleRadio.isSelected() ? "Female" : "");
            String contact = contactField.getText().trim();
            String email = emailField.getText().trim();
            String department = departmentField.getText().trim();
            String position = positionField.getText().trim();

            if (name.isEmpty() || id.isEmpty() || dob.isEmpty() || gender.isEmpty() || contact.isEmpty() ||
                    email.isEmpty() || department.isEmpty() || position.isEmpty()) {
                JOptionPane.showMessageDialog(this, " Please fill in all fields before adding an employee.");
                return;
            }

            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(this, " Invalid email format.");
                return;
            }

            if (employeeExists(id)) {
                JOptionPane.showMessageDialog(this, " Employee with this ID already exists.");
                return;
            }

            try {
                String query = "INSERT INTO employees (name, id, dob, gender, contact, email, department, position) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = connection.prepareStatement(query);
                pst.setString(1, name);
                pst.setString(2, id);
                pst.setString(3, dob);
                pst.setString(4, gender);
                pst.setString(5, contact);
                pst.setString(6, email);
                pst.setString(7, department);
                pst.setString(8, position);
                pst.executeUpdate();
                pst.close();

                JOptionPane.showMessageDialog(this, " Employee added successfully!");
                clearFields();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, " Error adding employee: " + ex.getMessage());
            }
        }

        private void clearFields() {
            jemployeeName.setText("");
            jemployeeID.setText("");
            datePicker.getModel().setSelected(false);
            genderGroup.clearSelection();
            contactField.setText("");
            emailField.setText("");
            departmentField.setText("");
            positionField.setText("");
        }
    }

    // Update Employee Window
    class UpdateEmployeeWindow extends JFrame implements ActionListener {
        JLabel employeeIDLabel, employeeNameLabel, dobLabel, genderLabel, contactLabel, emailLabel;
        JLabel departmentLabel, positionLabel;
        JTextField employeeIDField, employeeNameField, contactField, emailField;
        JTextField departmentField, positionField;
        JRadioButton maleRadio, femaleRadio;
        ButtonGroup genderGroup;
        JButton loadButton, updateButton, resetButton;
        JDatePickerImpl datePicker;

        public UpdateEmployeeWindow() {
            setTitle("Update Employee");
            setSize(500, 550);
            setLocationRelativeTo(null);
            setLayout(null);

            employeeIDLabel = new JLabel("Employee ID");
            employeeIDLabel.setBounds(50, 20, 150, 30);
            add(employeeIDLabel);

            employeeIDField = new JTextField();
            employeeIDField.setBounds(250, 20, 200, 30);
            add(employeeIDField);

            loadButton = new JButton("Load Employee");
            loadButton.setBounds(150, 60, 150, 30);
            add(loadButton);
            loadButton.addActionListener(this);

            employeeNameLabel = new JLabel("Employee Name");
            employeeNameLabel.setBounds(50, 100, 150, 30);
            add(employeeNameLabel);

            employeeNameField = new JTextField();
            employeeNameField.setBounds(250, 100, 200, 30);
            add(employeeNameField);

            dobLabel = new JLabel("Date of Birth");
            dobLabel.setBounds(50, 140, 150, 30);
            add(dobLabel);

            UtilDateModel model = new UtilDateModel();
            Properties p = new Properties();
            p.put("text.today", "Today");
            p.put("text.month", "Month");
            p.put("text.year", "Year");
            JDatePanelImpl datePanel = new JDatePanelImpl(model, p);
            datePicker = new JDatePickerImpl(datePanel, new DateComponentFormatter());
            datePicker.setBounds(250, 140, 200, 30);
            add(datePicker);

            genderLabel = new JLabel("Gender");
            genderLabel.setBounds(50, 180, 150, 30);
            add(genderLabel);

            maleRadio = new JRadioButton("Male");
            femaleRadio = new JRadioButton("Female");
            genderGroup = new ButtonGroup();
            genderGroup.add(maleRadio);
            genderGroup.add(femaleRadio);
            maleRadio.setBounds(250, 180, 70, 30);
            femaleRadio.setBounds(320, 180, 80, 30);
            add(maleRadio);
            add(femaleRadio);

            contactLabel = new JLabel("Contact");
            contactLabel.setBounds(50, 220, 150, 30);
            add(contactLabel);

            contactField = new JTextField();
            contactField.setBounds(250, 220, 200, 30);
            add(contactField);
            contactField.addKeyListener(new KeyAdapter() {
                public void keyTyped(KeyEvent e) {
                    char ch = e.getKeyChar();
                    if (!Character.isDigit(ch) || contactField.getText().length() >= 10) {
                        e.consume();
                    }
                }
            });

            emailLabel = new JLabel("Email");
            emailLabel.setBounds(50, 260, 150, 30);
            add(emailLabel);

            emailField = new JTextField();
            emailField.setBounds(250, 260, 200, 30);
            add(emailField);

            departmentLabel = new JLabel("Department");
            departmentLabel.setBounds(50, 300, 150, 30);
            add(departmentLabel);

            departmentField = new JTextField();
            departmentField.setBounds(250, 300, 200, 30);
            add(departmentField);

            positionLabel = new JLabel("Position");
            positionLabel.setBounds(50, 340, 150, 30);
            add(positionLabel);

            positionField = new JTextField();
            positionField.setBounds(250, 340, 200, 30);
            add(positionField);

            updateButton = new JButton("Update Employee");
            updateButton.setBounds(150, 390, 150, 30);
            add(updateButton);
            updateButton.addActionListener(this);

            resetButton = new JButton("Reset");
            resetButton.setBounds(320, 390, 100, 30);
            add(resetButton);
            resetButton.addActionListener(e -> clearFields());

            setVisible(true);
        }

        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == loadButton) {
                loadEmployee();
            } else if (e.getSource() == updateButton) {
                updateEmployee();
            }
        }

        private void loadEmployee() {
            String id = employeeIDField.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, " Please enter an Employee ID to load.");
                return;
            }

            try {
                String query = "SELECT * FROM employees WHERE id=?";
                PreparedStatement pst = connection.prepareStatement(query);
                pst.setString(1, id);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    employeeNameField.setText(rs.getString("name"));
                    java.util.Date dob = new SimpleDateFormat("yyyy-MM-dd").parse(rs.getString("dob"));
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.setTime(dob);
                    datePicker.getModel().setDate(cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH));
                    datePicker.getModel().setSelected(true);
                    String gender = rs.getString("gender");
                    if ("Male".equalsIgnoreCase(gender)) {
                        maleRadio.setSelected(true);
                    } else if ("Female".equalsIgnoreCase(gender)) {
                        femaleRadio.setSelected(true);
                    } else {
                        genderGroup.clearSelection();
                    }
                    contactField.setText(rs.getString("contact"));
                    emailField.setText(rs.getString("email"));
                    departmentField.setText(rs.getString("department"));
                    positionField.setText(rs.getString("position"));
                } else {
                    JOptionPane.showMessageDialog(this, " Employee not found.");
                    clearFields();
                }
                rs.close();
                pst.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, " Error loading employee: " + ex.getMessage());
            }
        }

        private void updateEmployee() {
            String id = employeeIDField.getText().trim();
            String name = employeeNameField.getText().trim();
            java.util.Date selectedDate = (java.util.Date) datePicker.getModel().getValue();
            String dob = (selectedDate != null) ? new SimpleDateFormat("yyyy-MM-dd").format(selectedDate) : "";
            String gender = maleRadio.isSelected() ? "Male" : (femaleRadio.isSelected() ? "Female" : "");
            String contact = contactField.getText().trim();
            String email = emailField.getText().trim();
            String department = departmentField.getText().trim();
            String position = positionField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || dob.isEmpty() || gender.isEmpty() || contact.isEmpty() ||
                    email.isEmpty() || department.isEmpty() || position.isEmpty()) {
                JOptionPane.showMessageDialog(this, " Please fill in all fields before updating an employee.");
                return;
            }

            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(this, " Invalid email format.");
                return;
            }

            try {
                String query = "UPDATE employees SET name=?, dob=?, gender=?, contact=?, email=?, department=?, position=? WHERE id=?";
                PreparedStatement pst = connection.prepareStatement(query);
                pst.setString(1, name);
                pst.setString(2, dob);
                pst.setString(3, gender);
                pst.setString(4, contact);
                pst.setString(5, email);
                pst.setString(6, department);
                pst.setString(7, position);
                pst.setString(8, id);
                int rowsUpdated = pst.executeUpdate();
                pst.close();

                if (rowsUpdated > 0) {
                    JOptionPane.showMessageDialog(this, " Employee updated successfully!");
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, " Employee not found or update failed.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, " Error updating employee: " + ex.getMessage());
            }
        }

        private void clearFields() {
            employeeIDField.setText("");
            employeeNameField.setText("");
            datePicker.getModel().setSelected(false);
            genderGroup.clearSelection();
            contactField.setText("");
            emailField.setText("");
            departmentField.setText("");
            positionField.setText("");
        }
    }

    // Delete Employee Window
    class DeleteEmployeeWindow extends JFrame implements ActionListener {
        JTable employeeTable;
        DefaultTableModel tableModel;
        JButton deleteButton, refreshButton;

        public DeleteEmployeeWindow() {
            setTitle("Delete Employee");
            setSize(800, 400);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            String[] columnNames = {"Name", "ID", "DOB", "Gender", "Contact", "Email", "Department", "Position"};
            tableModel = new DefaultTableModel(columnNames, 0);
            employeeTable = new JTable(tableModel);
            JScrollPane scrollPane = new JScrollPane(employeeTable);
            add(scrollPane, BorderLayout.CENTER);

            JPanel buttonPanel = new JPanel();
            deleteButton = new JButton("Delete Selected Employee");
            refreshButton = new JButton("Refresh");
            buttonPanel.add(deleteButton);
            buttonPanel.add(refreshButton);
            add(buttonPanel, BorderLayout.SOUTH);

            deleteButton.addActionListener(this);
            refreshButton.addActionListener(e -> loadAllEmployees());

            loadAllEmployees();

            setVisible(true);
        }

        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == deleteButton) {
                int selectedRow = employeeTable.getSelectedRow();
                if (selectedRow < 0) {
                    JOptionPane.showMessageDialog(this, " Please select an employee record to delete.");
                    return;
                }

                int confirmation = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this employee?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirmation != JOptionPane.YES_OPTION) {
                    return;
                }

                String id = (String) tableModel.getValueAt(selectedRow, 1);
                try {
                    String query = "DELETE FROM employees WHERE id=?";
                    PreparedStatement pst = connection.prepareStatement(query);
                    pst.setString(1, id);
                    pst.executeUpdate();
                    pst.close();

                    JOptionPane.showMessageDialog(this, " Employee record deleted.");
                    loadAllEmployees();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, " Error deleting employee: " + ex.getMessage());
                }
            }
        }

        private void loadAllEmployees() {
            try {
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM employees");
                tableModel.setRowCount(0);
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getString("name"),
                            rs.getString("id"),
                            rs.getString("dob"),
                            rs.getString("gender"),
                            rs.getString("contact"),
                            rs.getString("email"),
                            rs.getString("department"),
                            rs.getString("position")
                    });
                }
                rs.close();
                stmt.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, " Error loading employee data: " + ex.getMessage());
            }
        }
    }

    // Search Employee Window
    class SearchEmployeeWindow extends JFrame implements ActionListener {
        JTextField searchField;
        JButton searchButton;
        JTable employeeTable;
        DefaultTableModel tableModel;

        public SearchEmployeeWindow() {
            setTitle("Search Employee");
            setSize(800, 400);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            JPanel topPanel = new JPanel();
            searchField = new JTextField(30);
            searchButton = new JButton("Search");
            topPanel.add(searchField);
            topPanel.add(searchButton);
            add(topPanel, BorderLayout.NORTH);

            String[] columnNames = {"Name", "ID", "DOB", "Gender", "Contact", "Email", "Department", "Position"};
            tableModel = new DefaultTableModel(columnNames, 0);
            employeeTable = new JTable(tableModel);
            JScrollPane scrollPane = new JScrollPane(employeeTable);
            add(scrollPane, BorderLayout.CENTER);

        searchButton.addActionListener(this);

        setVisible(true);
    }

        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == searchButton) {
                searchEmployees();
            }
        }

        private void searchEmployees() {
            String searchText = searchField.getText().trim();
            if (searchText.isEmpty()) {
                JOptionPane.showMessageDialog(this, " Please enter an Employee ID or Name to search.");
                return;
            }

            try {
                String query = "SELECT * FROM employees WHERE id LIKE ? OR name LIKE ?";
                PreparedStatement pst = connection.prepareStatement(query);
                pst.setString(1, "%" + searchText + "%");
                pst.setString(2, "%" + searchText + "%");
                ResultSet rs = pst.executeQuery();

                tableModel.setRowCount(0);
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    tableModel.addRow(new Object[]{
                            rs.getString("name"),
                            rs.getString("id"),
                            rs.getString("dob"),
                            rs.getString("gender"),
                            rs.getString("contact"),
                            rs.getString("email"),
                            rs.getString("department"),
                            rs.getString("position")
                    });
                }
                if (!found) {
                    JOptionPane.showMessageDialog(this, " No records found for the search.");
                }
                rs.close();
                pst.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, " Error searching employees: " + ex.getMessage());
            }
        }
    }

    // Show All Employees Window
    class ShowAllEmployeesWindow extends JFrame {
        JTable employeeTable;
        DefaultTableModel tableModel;

        public ShowAllEmployeesWindow() {
            setTitle("All Employees");
            setSize(800, 400);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            String[] columnNames = {"Name", "ID", "DOB", "Gender", "Contact", "Email", "Department", "Position"};
            tableModel = new DefaultTableModel(columnNames, 0);
            employeeTable = new JTable(tableModel);
            JScrollPane scrollPane = new JScrollPane(employeeTable);
            add(scrollPane, BorderLayout.CENTER);

            loadAllEmployees();

            setVisible(true);
        }

        private void loadAllEmployees() {
            try {
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM employees");
                tableModel.setRowCount(0);
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getString("name"),
                            rs.getString("id"),
                            rs.getString("dob"),
                            rs.getString("gender"),
                            rs.getString("contact"),
                            rs.getString("email"),
                            rs.getString("department"),
                            rs.getString("position")
                    });
                }
                rs.close();
                stmt.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, " Error loading employee data: " + ex.getMessage());
            }
        }
    }

    private boolean isValidEmail(String email) {
        String regex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return Pattern.matches(regex, email);
    }

    private boolean employeeExists(String id) {
        try {
            String query = "SELECT id FROM employees WHERE id=?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();
            boolean exists = rs.next();
            rs.close();
            pst.close();
            return exists;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EmployeeManagementSystem());
    }
}
