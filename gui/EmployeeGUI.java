package gui;

import entity.Employee;
import fileio.EmployeeFileIO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class EmployeeGUI extends JFrame {

    private JTextField idField;
    private JTextField nameField;
    private JTextField designationField;
    private JTextField salaryField;
    private JTextField searchField;

    private JTable table;
    private DefaultTableModel tableModel;

    public EmployeeGUI() {

        setTitle("Employee Management System");

        setSize(850, 550);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout(15, 15));

        // ================= PINK COLOR =================
        Color pinkColor = new Color(255, 182, 193);
        getContentPane().setBackground(pinkColor);

        // ================= INPUT PANEL =================
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        inputPanel.setBackground(pinkColor);

        inputPanel.setBorder(BorderFactory.createTitledBorder("Employee Details"));

        inputPanel.add(new JLabel("ID(Must be at least 8 digits):"));
        idField = new JTextField(15);
        inputPanel.add(idField);

        inputPanel.add(new JLabel("Name:"));
        nameField = new JTextField(15);
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Designation:"));
        designationField = new JTextField(15);
        inputPanel.add(designationField);

        inputPanel.add(new JLabel("Salary(Only in digits):"));
        salaryField = new JTextField(15);
        inputPanel.add(salaryField);

        // ================= SEARCH PANEL =================
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(pinkColor);

        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Employee"));

        searchField = new JTextField();

        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(Color.PINK);

        searchPanel.add(searchBtn, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        // ================= BUTTON PANEL =================
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 12));
        buttonPanel.setBackground(pinkColor);

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton viewAllBtn = new JButton("View All");
        JButton clearBtn = new JButton("Clear");

        addBtn.setBackground(Color.PINK);
        updateBtn.setBackground(Color.PINK);
        deleteBtn.setBackground(Color.PINK);
        viewAllBtn.setBackground(Color.PINK);
        clearBtn.setBackground(Color.PINK);

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(viewAllBtn);
        buttonPanel.add(clearBtn);

        // ================= TOP PANEL =================
        JPanel topPanel = new JPanel(new BorderLayout(15, 15));
        topPanel.setBackground(pinkColor);

        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.CENTER);

        // ================= NORTH PANEL =================
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(pinkColor);

        northPanel.add(buttonPanel, BorderLayout.NORTH);
        northPanel.add(topPanel, BorderLayout.CENTER);

        // ================= TABLE =================
        String[] columns = { "ID", "Name", "Designation", "Salary" };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);

        table.setRowHeight(25);

        table.setBackground(new Color(255, 240, 245));

        table.getTableHeader().setBackground(Color.PINK);

        table.getTableHeader().setForeground(Color.BLACK);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.getViewport().setBackground(pinkColor);

        scrollPane.setBorder(BorderFactory.createTitledBorder("Employee Records"));

        // ================= FRAME ADD =================
        add(northPanel, BorderLayout.NORTH);

        add(scrollPane, BorderLayout.CENTER);

        // ================= BUTTON ACTION =================
        addBtn.addActionListener(e -> addEmployee());

        updateBtn.addActionListener(e -> updateEmployee());

        deleteBtn.addActionListener(e -> deleteEmployee());

        searchBtn.addActionListener(e -> searchEmployee());

        viewAllBtn.addActionListener(e -> {
            searchField.setText("");
            viewAll();
        });

        clearBtn.addActionListener(e -> clearFields());

        // ================= TABLE SELECT =================
        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (row >= 0) {

                idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));

                nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));

                designationField.setText(String.valueOf(tableModel.getValueAt(row, 2)));

                salaryField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
            }
        });

        // ================= FILE CREATE =================
        try {

            EmployeeFileIO.createFileIfNotExists();

        } catch (IOException ex) {

            showError("Error creating file: " + ex.getMessage());
        }

        viewAll();

        setLocationRelativeTo(null);

        setVisible(true);
    }

    // ================= VALIDATION =================
    private boolean isValidId(String id) {

        if (id.isEmpty()) {

            showError("ID is required!");

            return false;
        }

        if (!id.matches("\\d{8}")) {

            showError("ID must be exactly 8 digits.");

            return false;
        }
        

        return true;
    }

    private boolean isValidAllFields(String id, String name, String designation, String salary) {

        if (name.isEmpty() || designation.isEmpty() || salary.isEmpty()) {

            showError("All fields are required!");

            return false;
        }

        if (!isValidId(id))

            return false;

        if (name.contains(",") || designation.contains(",") || salary.contains(",")) {

            showError("Commas are not allowed!");

            return false;
        }
                // salary must be a valid Number (e.g. "20", not "twenty")
        try {
            Float.parseFloat(salary); // Attempt to parse; exception means it's not a number
        } catch (NumberFormatException ex) {
            showError("salary must be a number!");
            return false;
        }

        return true;
    }

    // ================= ADD EMPLOYEE =================
    private void addEmployee() {

        String id = idField.getText().trim();

        String name = nameField.getText().trim();

        String designation = designationField.getText().trim();

        String salary = salaryField.getText().trim();

        if (!isValidAllFields(id, name, designation, salary))

            return;

        if (EmployeeFileIO.idExists(id)) {

            showError("Duplicate ID!");

            return;
        }

        try {

            EmployeeFileIO.addEmployee(new Employee(id, name, designation, salary));

            showInfo("Employee added successfully!");

            clearFields();

            viewAll();

        } catch (IOException ex) {

            showError("Error: " + ex.getMessage());
        }
    }

    // ================= UPDATE EMPLOYEE =================
    private void updateEmployee() {

        String id = idField.getText().trim();

        String name = nameField.getText().trim();

        String designation = designationField.getText().trim();

        String salary = salaryField.getText().trim();

        if (!isValidAllFields(id, name, designation, salary))

            return;

        try {

            boolean updated = EmployeeFileIO.updateEmployee(
                    new Employee(id, name, designation, salary));

            if (updated) {

                showInfo("Employee updated successfully!");

                clearFields();

                viewAll();

            } else {

                showError("Employee ID not found!");
            }

        } catch (IOException ex) {

            showError("Error: " + ex.getMessage());
        }
    }

    // ================= DELETE EMPLOYEE =================
    private void deleteEmployee() {

        String id = idField.getText().trim();

        if (!isValidId(id))

            return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete employee ID: " + id + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION)

            return;

        try {

            boolean deleted = EmployeeFileIO.deleteEmployee(id);

            if (deleted) {

                showInfo("Employee deleted successfully!");

                clearFields();

                viewAll();

            } else {

                showError("Employee ID not found!");
            }

        } catch (IOException ex) {

            showError("Error: " + ex.getMessage());
        }
    }

    // ================= SEARCH EMPLOYEE =================
    private void searchEmployee() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {

            showError("Enter ID or Name to search!");

            return;
        }

        Object[][] results = EmployeeFileIO.searchEmployee(keyword);

        tableModel.setRowCount(0);

        for (int i = 0; i < results.length; i++) {

            tableModel.addRow(results[i]);
        }

        if (results.length == 0)

            showInfo("No matching employee found.");
    }

    // ================= VIEW ALL =================
    private void viewAll() {

        Object[][] rows = EmployeeFileIO.getAllEmployee();

        tableModel.setRowCount(0);

        for (int i = 0; i < rows.length; i++) {

            if (rows[i][0] != null)

                tableModel.addRow(rows[i]);
        }
    }

    // ================= CLEAR =================
    private void clearFields() {

        idField.setText("");

        nameField.setText("");

        designationField.setText("");

        salaryField.setText("");

        searchField.setText("");

        table.clearSelection();
    }

    // ================= INFO MESSAGE =================
    private void showInfo(String msg) {

        JOptionPane.showMessageDialog(this, msg, "Info",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= ERROR MESSAGE =================
    private void showError(String msg) {

        JOptionPane.showMessageDialog(this, msg, "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}