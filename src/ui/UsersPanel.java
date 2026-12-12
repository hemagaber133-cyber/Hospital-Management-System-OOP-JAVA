// اسند ضهرك
package ui;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import models.Person;
import models.Admin;
import models.Doctor;
import models.Employee;
import models.Patient;
import storage.FileManager;
import storage.HospitalData;

public class UsersPanel extends JPanel {

    private final HospitalData data;

    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JComboBox<String> cmbRole;
    private JTextField txtSearch;

    private JTable table;
    private DefaultTableModel tableModel;

    public UsersPanel(HospitalData data) {
        this.data = data;

        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_COLOR);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        initHeader();
        initFormAndActions();
        initTable();
        initSearchPanel();

        refreshTable("");
    }

    private void initHeader() {
        JLabel lblTitle = new JLabel("Users Management");
        lblTitle.setFont(UIStyle.HEADER_FONT);
        lblTitle.setForeground(UIStyle.SIDEBAR_COLOR);
        add(lblTitle, BorderLayout.NORTH);
    }

    private void initFormAndActions() {
        JPanel topContainer = new JPanel(new BorderLayout(10, 10));
        topContainer.setOpaque(false);

        JPanel fieldsPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        fieldsPanel.setOpaque(false);
        fieldsPanel.setBorder(BorderFactory.createTitledBorder("User Information"));

        txtId = new JTextField();
        txtName = new JTextField();
        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        txtPhone = new JTextField();
        txtEmail = new JTextField();
        cmbRole = new JComboBox<>(new String[]{"ADMIN", "DOCTOR", "PATIENT", "EMPLOYEE"});

        setFieldFont(txtId, txtName, txtUsername, txtPassword, txtPhone, txtEmail);
        cmbRole.setFont(UIStyle.REGULAR_FONT);

        fieldsPanel.add(createLabel("User ID:"));
        fieldsPanel.add(txtId);
        fieldsPanel.add(createLabel("Full Name:"));
        fieldsPanel.add(txtName);

        fieldsPanel.add(createLabel("Username:"));
        fieldsPanel.add(txtUsername);
        fieldsPanel.add(createLabel("Password:"));
        fieldsPanel.add(txtPassword);

        fieldsPanel.add(createLabel("Phone:"));
        fieldsPanel.add(txtPhone);
        fieldsPanel.add(createLabel("Email:"));
        fieldsPanel.add(txtEmail);

        fieldsPanel.add(createLabel("Role:"));
        fieldsPanel.add(cmbRole);
        fieldsPanel.add(new JLabel(""));
        fieldsPanel.add(new JLabel(""));

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        actionsPanel.setOpaque(false);

        JButton btnAdd = UIStyle.createPrimaryButton("Add User");
        JButton btnUpdate = UIStyle.createPrimaryButton("Update User");
        JButton btnDelete = UIStyle.createDangerButton("Delete User");
        JButton btnClear = UIStyle.createPrimaryButton("Clear");

        btnAdd.addActionListener(e -> addUser());
        btnUpdate.addActionListener(e -> updateUser());
        btnDelete.addActionListener(e -> deleteUser());
        btnClear.addActionListener(e -> clearForm());

        actionsPanel.add(btnAdd);
        actionsPanel.add(btnUpdate);
        actionsPanel.add(btnDelete);
        actionsPanel.add(btnClear);

        topContainer.add(fieldsPanel, BorderLayout.CENTER);
        topContainer.add(actionsPanel, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);
    }

    private void initTable() {
        String[] columns = {"User ID", "Full Name", "Username", "Role", "Phone", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(UIStyle.REGULAR_FONT);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(UIStyle.BUTTON_FONT);
        table.getTableHeader().setBackground(UIStyle.SIDEBAR_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                populateFormFromSelectedRow(table.getSelectedRow());
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void initSearchPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        bottomPanel.setOpaque(false);

        txtSearch = new JTextField(18);
        txtSearch.setFont(UIStyle.REGULAR_FONT);

        JButton btnSearch = UIStyle.createPrimaryButton("Search");
        JButton btnRefresh = UIStyle.createPrimaryButton("Show All / Refresh");

        btnSearch.addActionListener(e -> refreshTable(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            refreshTable("");
        });

        bottomPanel.add(createLabel("Search (ID, Name, Username, Role):"));
        bottomPanel.add(txtSearch);
        bottomPanel.add(btnSearch);
        bottomPanel.add(btnRefresh);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void populateFormFromSelectedRow(int row) {
        String userId = tableModel.getValueAt(row, 0).toString();
        txtId.setText(userId);
        txtId.setEditable(false);

        if (data == null || data.users == null) {
            return;
        }

        for (Person user : data.users) {
            if (user.getId().equals(userId)) {
                txtName.setText(user.getName());
                txtUsername.setText(user.getUsername());
                txtPassword.setText(user.getPassword());
                txtPhone.setText(user.getPhone());
                txtEmail.setText(user.getEmail());
                cmbRole.setSelectedItem(user.getRole());
                cmbRole.setEnabled(false);
                return;
            }
        }
    }

    private void addUser() {
        if (data == null) {
            return;
        }
        if (data.users == null) {
            data.users = new ArrayList<>();
        }

        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String role = cmbRole.getSelectedItem().toString();

        if (id.isEmpty() || name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please fill in User ID, Full Name, Username, and Password.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        for (Person existing : data.users) {
            if (existing.getId().equalsIgnoreCase(id)) {
                JOptionPane.showMessageDialog(
                    this,
                    "User ID already exists!",
                    "Duplicate ID",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            if (existing.getUsername().equalsIgnoreCase(username)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Username already exists!",
                    "Duplicate Username",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }
        Person newUser;
        switch (role) {
            case "ADMIN":
                newUser = new Admin(id, name, phone, email, username, password);
                break;
            case "DOCTOR":
                newUser = new Doctor(id, name, phone, email, username, password, "General", "Unassigned");
                break;
            case "PATIENT":
                newUser = new Patient(id, name, phone, email, username, password, 25, "Not Specified", "O+");
                break;
            case "EMPLOYEE":
            default:
                newUser = new Employee(id, name, phone, email, username, password, "Morning");
                break;
        }
        data.users.add(newUser);

        FileManager.saveData(data);
        refreshTable(txtSearch.getText().trim());
        clearForm();
        JOptionPane.showMessageDialog(this, "User added successfully!");
    }

    private void updateUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a user from the table first.",
                "No User Selected",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String id = tableModel.getValueAt(selectedRow, 0).toString();
        String name = txtName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String role = cmbRole.getSelectedItem().toString();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Full Name, Username, and Password cannot be empty.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (data == null || data.users == null) {
            return;
        }

        for (Person existing : data.users) {
            if (!existing.getId().equals(id) && existing.getUsername().equalsIgnoreCase(username)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Another user already uses this username!",
                    "Duplicate Username",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        for (Person user : data.users) {
            if (user.getId().equals(id)) {
                user.setName(name);
                user.setUsername(username);
                user.setPassword(password);
                user.setPhone(phone);
                user.setEmail(email);
                user.setRole(role);

                FileManager.saveData(data);
                refreshTable(txtSearch.getText().trim());
                clearForm();
                JOptionPane.showMessageDialog(this, "User updated successfully!");
                return;
            }
        }
    }

    private void deleteUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a user to delete.",
                "No User Selected",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String id = tableModel.getValueAt(selectedRow, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete user ID: " + id + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION || data == null || data.users == null) {
            return;
        }

        data.users.removeIf(u -> u.getId().equals(id));
        FileManager.saveData(data);
        refreshTable(txtSearch.getText().trim());
        clearForm();
        JOptionPane.showMessageDialog(this, "User deleted successfully!");
    }

    public void refreshTable(String keyword) {
        tableModel.setRowCount(0);
        if (data == null || data.users == null) {
            return;
        }

        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Person user : data.users) {
            boolean matches = q.isEmpty()
                || safe(user.getId()).toLowerCase().contains(q)
                || safe(user.getName()).toLowerCase().contains(q)
                || safe(user.getUsername()).toLowerCase().contains(q)
                || safe(user.getRole()).toLowerCase().contains(q);

            if (matches) {
                tableModel.addRow(new Object[]{
                    user.getId(),
                    user.getName(),
                    user.getUsername(),
                    user.getRole(),
                    user.getPhone(),
                    user.getEmail()
                });
            }
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtId.setEditable(true);
        txtName.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        cmbRole.setSelectedIndex(0);
        cmbRole.setEnabled(true);
        table.clearSelection();
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIStyle.REGULAR_FONT);
        return lbl;
    }

    private void setFieldFont(JComponent... comps) {
        for (JComponent c : comps) {
            c.setFont(UIStyle.REGULAR_FONT);
        }
    }

    private String safe(String val) {
        return val == null ? "" : val;
    }
}