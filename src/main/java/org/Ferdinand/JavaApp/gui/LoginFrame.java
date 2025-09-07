package org.Ferdinand.JavaApp.gui;

import org.Ferdinand.JavaApp.model.User;
import org.Ferdinand.JavaApp.service.CampusService;
import org.Ferdinand.JavaApp.utils.PasswordUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton exitButton;
    private CampusService campusService;
    
    public LoginFrame() {
        campusService = CampusService.getInstance();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setFrameProperties();
    }
    
    private void initializeComponents() {
        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Login");
        registerButton = new JButton("Daftar");
        exitButton = new JButton("Exit");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setPreferredSize(new Dimension(0, 80));
        JLabel titleLabel = new JLabel("UPARTNERAPP - PARTNER PROJECT KAMPUS", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Login Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Login"));
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(10, 10, 10, 10);
        
        // Email
        formGbc.gridx = 0; formGbc.gridy = 0; formGbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Email:"), formGbc);
        formGbc.gridx = 1; formGbc.anchor = GridBagConstraints.WEST;
        formPanel.add(emailField, formGbc);
        
        // Password
        formGbc.gridx = 0; formGbc.gridy = 1; formGbc.anchor = GridBagConstraints.EAST;
        formPanel.add(new JLabel("Password:"), formGbc);
        formGbc.gridx = 1; formGbc.anchor = GridBagConstraints.WEST;
        formPanel.add(passwordField, formGbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(exitButton);
        formGbc.gridx = 0; formGbc.gridy = 2; formGbc.gridwidth = 2;
        formGbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(buttonPanel, formGbc);
        
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(formPanel, gbc);
    
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
        
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openRegisterFrame();
            }
        });
        
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        // Enter key untuk login
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
    }
    
    private void performLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email dan password harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        User user = campusService.login(email, password);
        
        if (user != null) {
            this.dispose();
            
            if (user.getUserType() == User.UserType.DOSEN) {
                new DosenDashboard().setVisible(true);
            } else if (user.getUserType() == User.UserType.MAHASISWA) {
                new MahasiswaDashboard().setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Email atau password salah!", "Error", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }
    
    private void openRegisterFrame() {
        this.dispose();
        new RegisterFrame().setVisible(true);
    }
    
    private void setFrameProperties() {
        setTitle("Login - UpartnerApp");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Start the application with default look and feel
                new LoginFrame().setVisible(true);
            }
        });
    }
}
