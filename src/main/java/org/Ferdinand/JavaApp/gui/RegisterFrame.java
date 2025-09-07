package org.Ferdinand.JavaApp.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import org.Ferdinand.JavaApp.model.Dosen;
import org.Ferdinand.JavaApp.model.Mahasiswa;
import org.Ferdinand.JavaApp.service.CampusService;
import org.Ferdinand.JavaApp.utils.PasswordUtils;

public class RegisterFrame extends JFrame {
    private final CampusService campusService;
    
    // Common fields
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JRadioButton dosenRadio;
    private JRadioButton mahasiswaRadio;
    
    // Dosen specific fields
    private JTextField nipField;
    private JComboBox<String> dosenFakultasCombo;
    private JComboBox<String> dosenJurusanCombo;
    
    // Mahasiswa specific fields
    private JTextField nimField;
    private JComboBox<String> mahasiswaFakultasCombo;
    private JComboBox<String> mahasiswaJurusanCombo;
    private JComboBox<Integer> semesterCombo;
    
    // Panels
    private JPanel userTypePanel;
    private JPanel dosenPanel;
    private JPanel mahasiswaPanel;
    private CardLayout cardLayout;
    private JPanel specificFieldsPanel;
    
    public RegisterFrame() {
        this.campusService = CampusService.getInstance();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setFrameProperties();
    }
    
    private void initializeComponents() {
        // Common fields
        nameField = new JTextField(20);
        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        
        // User type selection
        dosenRadio = new JRadioButton("Dosen", true);
        mahasiswaRadio = new JRadioButton("Mahasiswa");
        ButtonGroup userTypeGroup = new ButtonGroup();
        userTypeGroup.add(dosenRadio);
        userTypeGroup.add(mahasiswaRadio);
        
        // Dosen specific fields
        nipField = new JTextField(20);
        dosenFakultasCombo = new JComboBox<>(new String[]{
            "Teknik", "Ekonomi", "Hukum", "Kedokteran", "FISIP"
        });
        dosenJurusanCombo = new JComboBox<>(new String[]{
            "Informatika", "Elektro", "Sipil", "Mesin", "Industri"
        });
        
        // Mahasiswa specific fields
        nimField = new JTextField(20);
        mahasiswaFakultasCombo = new JComboBox<>(new String[]{
            "Teknik", "Ekonomi", "Hukum", "Kedokteran", "FISIP"
        });
        mahasiswaJurusanCombo = new JComboBox<>(new String[]{
            "Informatika", "Elektro", "Sipil", "Mesin", "Industri"
        });
        semesterCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header
        JLabel headerLabel = new JLabel("Registrasi UpartnerApp", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(headerLabel, BorderLayout.NORTH);
        
        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Common fields
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Nama Lengkap:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Konfirmasi Password:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(confirmPasswordField, gbc);
        
        // User type selection
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Jenis Pengguna:"), gbc);
        gbc.gridx = 1;
        userTypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        userTypePanel.add(dosenRadio);
        userTypePanel.add(mahasiswaRadio);
        mainPanel.add(userTypePanel, gbc);
        
        // Specific fields panel (CardLayout)
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        cardLayout = new CardLayout();
        specificFieldsPanel = new JPanel(cardLayout);
        
        // Dosen panel
        dosenPanel = createDosenPanel();
        specificFieldsPanel.add(dosenPanel, "DOSEN");
        
        // Mahasiswa panel
        mahasiswaPanel = createMahasiswaPanel();
        specificFieldsPanel.add(mahasiswaPanel, "MAHASISWA");
        
        mainPanel.add(specificFieldsPanel, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton registerButton = new JButton("Daftar");
        JButton cancelButton = new JButton("Batal");
        
        registerButton.addActionListener(e -> handleRegister());
        cancelButton.addActionListener(e -> handleCancel());
        
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createDosenPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Data Dosen"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("NIP:"), gbc);
        gbc.gridx = 1;
        panel.add(nipField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Fakultas:"), gbc);
        gbc.gridx = 1;
        panel.add(dosenFakultasCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Jurusan:"), gbc);
        gbc.gridx = 1;
        panel.add(dosenJurusanCombo, gbc);
        
        return panel;
    }
    
    private JPanel createMahasiswaPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Data Mahasiswa"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("NIM:"), gbc);
        gbc.gridx = 1;
        panel.add(nimField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Fakultas:"), gbc);
        gbc.gridx = 1;
        panel.add(mahasiswaFakultasCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Jurusan:"), gbc);
        gbc.gridx = 1;
        panel.add(mahasiswaJurusanCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        panel.add(semesterCombo, gbc);
        
        return panel;
    }
    
    private void setupEventHandlers() {
        // User type selection handler
        dosenRadio.addActionListener(e -> cardLayout.show(specificFieldsPanel, "DOSEN"));
        mahasiswaRadio.addActionListener(e -> cardLayout.show(specificFieldsPanel, "MAHASISWA"));
    }
    
    private void handleRegister() {
        try {
            // Validate common fields
            if (!validateCommonFields()) {
                return;
            }
            
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            
            // Generate salt and hash password
            String salt = PasswordUtils.generateSalt();
            String hashedPassword = PasswordUtils.hashPassword(password, salt);
            
            if (dosenRadio.isSelected()) {
                // Register as Dosen
                if (!validateDosenFields()) {
                    return;
                }
                
                String nip = nipField.getText().trim();
                String fakultas = (String) dosenFakultasCombo.getSelectedItem();
                String jurusan = (String) dosenJurusanCombo.getSelectedItem();
                
                String userId = campusService.generateUserId("DOSEN");
                Dosen dosen = new Dosen(userId, name, email, hashedPassword, nip, fakultas, jurusan);
                dosen.setSalt(salt);
                
                if (campusService.registerUser(dosen)) {
                    JOptionPane.showMessageDialog(this, 
                        "Registrasi berhasil! Silakan login dengan email dan password Anda.", 
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    handleCancel();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Registrasi gagal! Email atau NIP mungkin sudah terdaftar.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                // Register as Mahasiswa
                if (!validateMahasiswaFields()) {
                    return;
                }
                
                String nim = nimField.getText().trim();
                String fakultas = (String) mahasiswaFakultasCombo.getSelectedItem();
                String jurusan = (String) mahasiswaJurusanCombo.getSelectedItem();
                int semester = (Integer) semesterCombo.getSelectedItem();
                
                String userId = campusService.generateUserId("MAHASISWA");
                Mahasiswa mahasiswa = new Mahasiswa(userId, name, email, hashedPassword, nim, fakultas, jurusan, semester);
                mahasiswa.setSalt(salt);
                
                if (campusService.registerUser(mahasiswa)) {
                    JOptionPane.showMessageDialog(this, 
                        "Registrasi berhasil! Silakan login dengan email dan password Anda.", 
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    handleCancel();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Registrasi gagal! Email atau NIM mungkin sudah terdaftar.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateCommonFields() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return false;
        }
        
        if (emailField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return false;
        }
        
        if (!emailField.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "Format email tidak valid!", "Validasi", JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return false;
        }
        
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            passwordField.requestFocus();
            return false;
        }
        
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password minimal 6 karakter!", "Validasi", JOptionPane.WARNING_MESSAGE);
            passwordField.requestFocus();
            return false;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password tidak cocok!", "Validasi", JOptionPane.WARNING_MESSAGE);
            confirmPasswordField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private boolean validateDosenFields() {
        if (nipField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "NIP tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            nipField.requestFocus();
            return false;
        }
        
        if (nipField.getText().trim().length() < 10) {
            JOptionPane.showMessageDialog(this, "NIP minimal 10 karakter!", "Validasi", JOptionPane.WARNING_MESSAGE);
            nipField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private boolean validateMahasiswaFields() {
        if (nimField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "NIM tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            nimField.requestFocus();
            return false;
        }
        
        if (nimField.getText().trim().length() < 5) {
            JOptionPane.showMessageDialog(this, "NIM minimal 5 karakter!", "Validasi", JOptionPane.WARNING_MESSAGE);
            nimField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void handleCancel() {
        this.dispose();
        new LoginFrame().setVisible(true);
    }
    
    private void setFrameProperties() {
        setTitle("Registrasi - UpartnerApp");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setResizable(false);
    }
}
