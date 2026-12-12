// Abdelrahim Gaber
package ui;

import java.awt.*;
import java.util.Arrays;
import javax.swing.*;
import models.Person;
import storage.FileManager;
import storage.HospitalData;

public class MainDashboard extends JFrame {
    private HospitalData data;
    private Person currentUser;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    public MainDashboard(HospitalData data, Person currentUser) {
        this.data = data;
        this.currentUser = currentUser;

        setTitle("Hospital Management System - " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(230, 600));

        JLabel lblWelcome = new JLabel(
            "<html><center>Welcome,<br>" + currentUser.getName() + "<br>[" + currentUser.getRole() + "]</center></html>",
            SwingConstants.CENTER
        );
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(UIStyle.BUTTON_FONT);
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        lblWelcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblWelcome);

        // CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIStyle.BG_COLOR);

        // Add Screens
        contentPanel.add(new UsersPanel(data), "MANAGE_USERS");
        contentPanel.add(new DeptPanel(data), "MANAGE_DEPARTMENTS");
        contentPanel.add(new AppointmentPanel(data, currentUser), "MANAGE_APPOINTMENTS");
        contentPanel.add(new MedicalPanel(data, currentUser), "VIEW_MEDICAL_RECORDS");
        contentPanel.add(new ReportsPanel(data), "VIEW_REPORTS");
        contentPanel.add(createProfilePanel(), "PROFILE");
        

        // Check Permissions to Show Buttons on Sidebar 
        String[] perms = currentUser.getPermissions();
        
        if (Arrays.asList(perms).contains("MANAGE_USERS")) {
            cardLayout.show(contentPanel, "MANAGE_USERS");
        } else if (Arrays.asList(perms).contains("MANAGE_APPOINTMENTS") || Arrays.asList(perms).contains("VIEW_APPOINTMENTS")) {
            cardLayout.show(contentPanel, "MANAGE_APPOINTMENTS");
        } else {
            cardLayout.show(contentPanel, "PROFILE");
        }
        if (Arrays.asList(perms).contains("MANAGE_USERS")) {
            addNavButton(sidebar, "Users Management", "MANAGE_USERS");
        }
        if (Arrays.asList(perms).contains("MANAGE_DEPARTMENTS")) {
            addNavButton(sidebar, "Departments", "MANAGE_DEPARTMENTS");
        }
        if (Arrays.asList(perms).contains("MANAGE_APPOINTMENTS")) {
            addNavButton(sidebar, "Appointments", "MANAGE_APPOINTMENTS");
        }
        if (Arrays.asList(perms).contains("VIEW_MEDICAL_RECORDS")) {
            addNavButton(sidebar, "Medical Records", "VIEW_MEDICAL_RECORDS");
        }
        if (Arrays.asList(perms).contains("VIEW_REPORTS")) {
            addNavButton(sidebar, "Reports", "VIEW_REPORTS");
        }
        if (Arrays.asList(perms).contains("PROFILE")) {
            addNavButton(sidebar, "My Profile", "PROFILE");
        }

        // Logout Button
        sidebar.add(Box.createVerticalGlue());
        JButton btnLogout = UIStyle.createDangerButton("Logout");
        btnLogout.setMaximumSize(new Dimension(230, 45));
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.addActionListener(e -> {
            new LoginFrame(data).setVisible(true);
            this.dispose();
        });
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void addNavButton(JPanel sidebar, String title, String cardName) {
        JButton btn = UIStyle.createSidebarButton(title);
        btn.setMaximumSize(new Dimension(230, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(e -> cardLayout.show(contentPanel, cardName));
        sidebar.add(btn);
    }

    // Update Profile Page
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 15));
        panel.setBackground(UIStyle.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 100, 150, 100));

        JTextField txtId = new JTextField(currentUser.getId());
        txtId.setEditable(false);

        JTextField txtName = new JTextField(currentUser.getName());
        JTextField txtPhone = new JTextField(currentUser.getPhone());
        JTextField txtEmail = new JTextField(currentUser.getEmail());
        JTextField txtPass = new JTextField(currentUser.getPassword());

        panel.add(new JLabel("User ID (Read-Only):")); panel.add(txtId);
        panel.add(new JLabel("Full Name:")); panel.add(txtName);
        panel.add(new JLabel("Phone:")); panel.add(txtPhone);
        panel.add(new JLabel("Email:")); panel.add(txtEmail);
        panel.add(new JLabel("Password:")); panel.add(txtPass);

        JButton btnSave = UIStyle.createPrimaryButton("Update Profile");
        btnSave.addActionListener(e -> {
            currentUser.setName(txtName.getText().trim());
            currentUser.setPhone(txtPhone.getText().trim());
            currentUser.setEmail(txtEmail.getText().trim());
            currentUser.setPassword(txtPass.getText().trim());
            FileManager.saveData(data);
            JOptionPane.showMessageDialog(this, "Profile Updated Successfully!");
        });
        panel.add(new JLabel("")); panel.add(btnSave);
        return panel;
    }
}