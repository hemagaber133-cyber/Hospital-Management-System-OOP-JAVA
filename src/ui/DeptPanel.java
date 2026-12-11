// Ammar Yasser
package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import models.Department;
import models.Doctor;
import models.Person;
import storage.FileManager;
import storage.HospitalData;

public class DeptPanel extends JPanel {

    private HospitalData data;
    
    // Input Fields & Components
    private JTextField txtId, txtName, txtDesc, txtSearch;
    private JComboBox<Doctor> cmbDoctors;
    private JTable table;
    private DefaultTableModel tableModel;

    public DeptPanel(HospitalData data) {
        this.data = data;
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Section
        JPanel topContainer = new JPanel(new BorderLayout(10, 10));
        topContainer.setOpaque(false);

        JLabel lblTitle = new JLabel("Departments Management");
        lblTitle.setFont(UIStyle.HEADER_FONT);
        lblTitle.setForeground(UIStyle.SIDEBAR_COLOR);
        topContainer.add(lblTitle, BorderLayout.NORTH);

        JPanel formContainer = new JPanel(new GridLayout(2, 1, 10, 10));
        formContainer.setOpaque(false);

        // Department Input Fields
        JPanel fieldsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        fieldsPanel.setOpaque(false);

        txtId = new JTextField(6);
        txtId.setFont(UIStyle.REGULAR_FONT);
        txtName = new JTextField(11);
        txtName.setFont(UIStyle.REGULAR_FONT);
        txtDesc = new JTextField(13);
        txtDesc.setFont(UIStyle.REGULAR_FONT);

        fieldsPanel.add(createStyledLabel("Dept ID:"));
        fieldsPanel.add(txtId);
        fieldsPanel.add(createStyledLabel("Dept Name:"));
        fieldsPanel.add(txtName);
        fieldsPanel.add(createStyledLabel("Description:"));
        fieldsPanel.add(txtDesc);

        // Action Buttons
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        actionsPanel.setOpaque(false);

        JButton btnAdd = UIStyle.createPrimaryButton("Add Dept");
        JButton btnUpdate = UIStyle.createPrimaryButton("Update");
        JButton btnDelete = UIStyle.createDangerButton("Delete");
        JButton btnClear = UIStyle.createPrimaryButton("Clear");

        cmbDoctors = new JComboBox<>();
        cmbDoctors.setFont(UIStyle.REGULAR_FONT);
        cmbDoctors.setPreferredSize(new Dimension(120, 30)); // تثبيت عرض القائمة حتى وهي فاضية
        JButton btnAssign = UIStyle.createPrimaryButton("Assign");
        
        actionsPanel.add(btnAdd);
        actionsPanel.add(btnUpdate);
        actionsPanel.add(btnDelete);
        actionsPanel.add(btnClear);
        actionsPanel.add(createStyledLabel(" | Doctor:"));
        actionsPanel.add(cmbDoctors);
        actionsPanel.add(btnAssign);

        formContainer.add(fieldsPanel);
        formContainer.add(actionsPanel);
        topContainer.add(formContainer, BorderLayout.CENTER);

        add(topContainer, BorderLayout.NORTH);

        // Departments Table
        String[] columns = {"Dept ID", "Department Name", "Description", "Doctors Count", "Assigned Doctors (IDs)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(UIStyle.REGULAR_FONT);
        table.setRowHeight(28);
        table.getTableHeader().setFont(UIStyle.BUTTON_FONT);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Search Bar
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        bottomPanel.setOpaque(false);

        txtSearch = new JTextField(15);
        txtSearch.setFont(UIStyle.REGULAR_FONT);
        JButton btnSearch = UIStyle.createPrimaryButton("Search");
        JButton btnRefresh = UIStyle.createPrimaryButton("Show All / Refresh");

        bottomPanel.add(createStyledLabel("Search (ID or Name):"));
        bottomPanel.add(txtSearch);
        bottomPanel.add(btnSearch);
        bottomPanel.add(btnRefresh);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load data
        loadDoctorsCombo();
        refreshTable("");

        // --Event Listeners-- 

        // Select row from table to fill fields
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    txtId.setText(tableModel.getValueAt(row, 0).toString());
                    txtId.setEditable(false); 
                    txtName.setText(tableModel.getValueAt(row, 1).toString());
                    txtDesc.setText(tableModel.getValueAt(row, 2).toString());
                }
            }
        });

        // Add Department
        btnAdd.addActionListener(e -> {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String desc = txtDesc.getText().trim();

            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Department ID and Name!");
                return;
            }
            for (Department d : data.departments) {
                if (d.getDeptId().equalsIgnoreCase(id)) {
                    JOptionPane.showMessageDialog(this, "Department ID already exists!");
                    return;
                }
            }

            Department newDept = new Department(id, name, desc);
            data.departments.add(newDept);
            FileManager.saveData(data);
            refreshTable("");
            clearFields();
            JOptionPane.showMessageDialog(this, "Department Added Successfully!");
        });

        // Update Department
        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a department from the table first!");
                return;
            }
            String id = tableModel.getValueAt(row, 0).toString();
            for (Department d : data.departments) {
                if (d.getDeptId().equals(id)) {
                    d.setDeptName(txtName.getText().trim());
                    d.setDescription(txtDesc.getText().trim());
                    break;
                }
            }
            FileManager.saveData(data);
            refreshTable("");
            clearFields();
            JOptionPane.showMessageDialog(this, "Department Updated Successfully!");
        });

        // Delete Department
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a department to delete!");
                return;
            }
            String id = tableModel.getValueAt(row, 0).toString();
            data.departments.removeIf(d -> d.getDeptId().equals(id));
            FileManager.saveData(data);
            refreshTable("");
            clearFields();
            JOptionPane.showMessageDialog(this, "Department Deleted!");
        });

        // Assign Doctor
        btnAssign.addActionListener(e -> {
            int row = table.getSelectedRow();
            Doctor selectedDoc = (Doctor) cmbDoctors.getSelectedItem();

            if (row == -1 || selectedDoc == null) {
                JOptionPane.showMessageDialog(this, "Please select a department from the table and a doctor from the list!");
                return;
            }

            String deptId = tableModel.getValueAt(row, 0).toString();
            for (Department d : data.departments) {
                if (d.getDeptId().equals(deptId)) {
                    d.assignDoctor(selectedDoc.getId());
                    selectedDoc.setDepartmentId(deptId);
                    break;
                }
            }
            FileManager.saveData(data);
            refreshTable("");
            JOptionPane.showMessageDialog(this, "Dr. " + selectedDoc.getName() + " assigned to department successfully!");
        });

        // Search & Refresh
        btnSearch.addActionListener(e -> refreshTable(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadDoctorsCombo();
            refreshTable("");
        });
        btnClear.addActionListener(e -> clearFields());
    }

    private JLabel createStyledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIStyle.REGULAR_FONT);
        return lbl;
    }

    public void loadDoctorsCombo() {
        cmbDoctors.removeAllItems();
        for (Person p : data.users) {
            if (p instanceof Doctor) {
                cmbDoctors.addItem((Doctor) p);
            }
        }
    }

    public void refreshTable(String keyword) {
        tableModel.setRowCount(0);
        for (Department d : data.departments) {
            if (keyword.isEmpty() || 
                d.getDeptName().toLowerCase().contains(keyword.toLowerCase()) || 
                d.getDeptId().toLowerCase().contains(keyword.toLowerCase())) {
                
                tableModel.addRow(new Object[]{
                    d.getDeptId(),
                    d.getDeptName(),
                    d.getDescription(),
                    d.getDoctorIds().size(),
                    String.join(", ", d.getDoctorIds())
                });
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtId.setEditable(true);
        txtName.setText("");
        txtDesc.setText("");
        table.clearSelection();
    }
}
