// Alaa Osama 
package ui;


import java.awt.*;
import javax.swing.*;
import models.Person;
import storage.HospitalData;

public class LoginFrame extends JFrame {

    
    private HospitalData data;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    
     public LoginFrame(HospitalData data) {

        this.data = data;

    setTitle("Hospital Management System - Login");
    setSize(450, 350);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setResizable(false);

        
     JPanel mainPanel = new JPanel();
     mainPanel.setLayout(new GridBagLayout());
     mainPanel.setBackground(UIStyle.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel lblTitle = new JLabel(
            "Hospital Management System",
            SwingConstants.CENTER
        );
        
        lblTitle.setFont(UIStyle.HEADER_FONT);
        lblTitle.setForeground(UIStyle.PRIMARY_COLOR);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(lblTitle, gbc);
        
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(UIStyle.REGULAR_FONT);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(lblUsername, gbc);
        
        txtUsername = new JTextField(18);

        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(txtUsername, gbc);
        
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(UIStyle.REGULAR_FONT);

        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(lblPassword, gbc);
        
        txtPassword = new JPasswordField(18);

        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(txtPassword, gbc);

        
        btnLogin = UIStyle.createPrimaryButton("Login");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;

        mainPanel.add(btnLogin, gbc);
        
        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);

        add(mainPanel);
           }
        private void login() {

        String username = txtUsername.getText().trim();

        String password = new String(
            txtPassword.getPassword()
        );

         if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter username and password!",
                "Login Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }
         for (Person user : data.users) {

            if (user.getUsername().equals(username)
                    && user.getPassword().equals(password)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Login Successful!"
                );
            new MainDashboard(data, user).setVisible(true);
            this.dispose();
            
              return;
            }
        }

        JOptionPane.showMessageDialog(
            this,
            "Invalid Username or Password!",
            "Login Failed",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

      