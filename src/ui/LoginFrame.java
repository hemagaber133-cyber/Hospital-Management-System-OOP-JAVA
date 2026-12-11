// Alaa Osama & Abdelrahim Gaber
package ui;

import java.awt.*;
import javax.swing.*;
import models.Person;
import storage.HospitalData;

public class LoginFrame extends JFrame {
    private HospitalData data;
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginFrame(HospitalData data) {
        this.data = data;

        setTitle("Hospital Management System - Login");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(UIStyle.BG_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        // العنوان العلوي
        JLabel lblTitle = new JLabel("Hospital System Login", SwingConstants.CENTER);
        lblTitle.setFont(UIStyle.HEADER_FONT);
        lblTitle.setForeground(UIStyle.SIDEBAR_COLOR);
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        // حقول الإدخال
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        formPanel.setBackground(UIStyle.BG_COLOR);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(UIStyle.REGULAR_FONT);
        txtUsername = new JTextField();
        txtUsername.setFont(UIStyle.REGULAR_FONT);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(UIStyle.REGULAR_FONT);
        txtPassword = new JPasswordField();
        txtPassword.setFont(UIStyle.REGULAR_FONT);

        formPanel.add(lblUser);
        formPanel.add(txtUsername);
        formPanel.add(lblPass);
        formPanel.add(txtPassword);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // زرار الدخول
        JButton btnLogin = UIStyle.createPrimaryButton("Login");
        btnLogin.setPreferredSize(new Dimension(120, 40));
        btnLogin.addActionListener(e -> handleLogin());

        // السماح بالضغط على Enter لتسجيل الدخول
        getRootPane().setDefaultButton(btnLogin);

        mainPanel.add(btnLogin, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // البحث عن المستخدم في قائمة users
        for (Person user : data.users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                new MainDashboard(data, user).setVisible(true);
                this.dispose();
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
    }
}