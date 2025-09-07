package org.Ferdinand.JavaApp.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import org.Ferdinand.JavaApp.model.Dosen;
import org.Ferdinand.JavaApp.model.Mahasiswa;
import org.Ferdinand.JavaApp.model.User;
import org.Ferdinand.JavaApp.service.CampusService;
import org.Ferdinand.JavaApp.utils.PasswordUtils;

public class ProfileDialog extends JDialog {
    private final CampusService campusService;
    private final User currentUser;
    
    // Common fields
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    
    // Dosen specific fields
    private JTextField nipField;
    private JTextField fakultasField;
    private JTextField jurusanField;
    
    // Mahasiswa specific fields
    private JTextField nimField;
    private JTextField mahasiswaFakultasField;
    private JTextField mahasiswaJurusanField;
    private JSpinner semesterSpinner;
    
    public ProfileDialog(JFrame parent) {
        super(parent, "Profile Saya", true);
        this.campusService = CampusService.getInstance();
        this.currentUser = campusService.getCurrentUser();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadUserData();
        setDialogProperties();
    }
    
    private void initializeComponents() {
        // Common fields
        nameField = new JTextField(20);
        emailField = new JTextField(20);
        emailField.setEditable(false); // Email cannot be edited
        emailField.setBackground(new Color(240, 240, 240));
        
        currentPasswordField = new JPasswordField(20);
        newPasswordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        
        // Always initialize all fields - we'll decide which ones to show in layout
        // Dosen specific fields
        nipField = new JTextField(20);
        nipField.setEditable(false); // NIP cannot be edited
        nipField.setBackground(new Color(240, 240, 240));
        fakultasField = new JTextField(20);
        jurusanField = new JTextField(20);
        
        // Mahasiswa specific fields
        nimField = new JTextField(20);
        nimField.setEditable(false); // NIM cannot be edited
        nimField.setBackground(new Color(240, 240, 240));
        mahasiswaFakultasField = new JTextField(20);
        mahasiswaJurusanField = new JTextField(20);
        semesterSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 14, 1));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Title Panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(52, 58, 64));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Profile Saya");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        add(titlePanel, BorderLayout.NORTH);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Basic Information Section
        gbc.gridx = 0; gbc.gridy = row++;
        gbc.gridwidth = 2;
        JLabel basicInfoLabel = new JLabel("Informasi Dasar");
        basicInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(basicInfoLabel, gbc);
        
        gbc.gridwidth = 1;
        
        // Name
        gbc.gridx = 0; gbc.gridy = row;
        mainPanel.add(new JLabel("Nama:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(nameField, gbc);
        row++;
        
        // Email (read-only)
        gbc.gridx = 0; gbc.gridy = row;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(emailField, gbc);
        row++;
        
        // User Type Specific Fields
        if (currentUser instanceof Dosen) {
            row = addDosenFields(mainPanel, gbc, row);
        } else if (currentUser instanceof Mahasiswa) {
            row = addMahasiswaFields(mainPanel, gbc, row);
        }
        
        // Password Change Section
        row++; // Add some space
        gbc.gridx = 0; gbc.gridy = row++;
        gbc.gridwidth = 2;
        JLabel passwordLabel = new JLabel("Ubah Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(passwordLabel, gbc);
        
        gbc.gridwidth = 1;
        
        // Current Password
        gbc.gridx = 0; gbc.gridy = row;
        mainPanel.add(new JLabel("Password Saat Ini:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(currentPasswordField, gbc);
        row++;
        
        // New Password
        gbc.gridx = 0; gbc.gridy = row;
        mainPanel.add(new JLabel("Password Baru:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(newPasswordField, gbc);
        row++;
        
        // Confirm Password
        gbc.gridx = 0; gbc.gridy = row;
        mainPanel.add(new JLabel("Konfirmasi Password:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(confirmPasswordField, gbc);
        
        // Add ScrollPane to handle larger content
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        JButton saveButton = new JButton("Simpan");
        JButton cancelButton = new JButton("Batal");
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Event handlers for buttons
        saveButton.addActionListener(e -> saveProfile());
        cancelButton.addActionListener(e -> dispose());
    }
    
    private int addDosenFields(JPanel panel, GridBagConstraints gbc, int row) {
        row++; // Add some space
        gbc.gridx = 0; gbc.gridy = row++;
        gbc.gridwidth = 2;
        JLabel dosenInfoLabel = new JLabel("Informasi Dosen");
        dosenInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(dosenInfoLabel, gbc);
        
        gbc.gridwidth = 1;
        
        // NIP (read-only)
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("NIP:"), gbc);
        gbc.gridx = 1;
        panel.add(nipField, gbc);
        row++;
        
        // Fakultas
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Fakultas:"), gbc);
        gbc.gridx = 1;
        panel.add(fakultasField, gbc);
        row++;
        
        // Jurusan
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Jurusan:"), gbc);
        gbc.gridx = 1;
        panel.add(jurusanField, gbc);
        row++;
        
        return row;
    }
    
    private int addMahasiswaFields(JPanel panel, GridBagConstraints gbc, int row) {
        row++; // Add some space
        gbc.gridx = 0; gbc.gridy = row++;
        gbc.gridwidth = 2;
        JLabel mahasiswaInfoLabel = new JLabel("Informasi Mahasiswa");
        mahasiswaInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(mahasiswaInfoLabel, gbc);
        
        gbc.gridwidth = 1;
        
        // NIM (read-only)
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("NIM:"), gbc);
        gbc.gridx = 1;
        panel.add(nimField, gbc);
        row++;
        
        // Fakultas
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Fakultas:"), gbc);
        gbc.gridx = 1;
        panel.add(mahasiswaFakultasField, gbc);
        row++;
        
        // Jurusan
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Jurusan:"), gbc);
        gbc.gridx = 1;
        panel.add(mahasiswaJurusanField, gbc);
        row++;
        
        // Semester
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        panel.add(semesterSpinner, gbc);
        row++;
        
        return row;
    }
    
    private void setupEventHandlers() {
        // Add any additional event handlers if needed
    }
    
    private void loadUserData() {
        // Load basic user data
        nameField.setText(currentUser.getName() != null ? currentUser.getName() : "");
        emailField.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        
        if (currentUser instanceof Dosen) {
            Dosen dosen = (Dosen) currentUser;
            nipField.setText(dosen.getNip() != null ? dosen.getNip() : "");
            fakultasField.setText(dosen.getFakultas() != null ? dosen.getFakultas() : "");
            jurusanField.setText(dosen.getJurusan() != null ? dosen.getJurusan() : "");
        } else if (currentUser instanceof Mahasiswa) {
            Mahasiswa mahasiswa = (Mahasiswa) currentUser;
            nimField.setText(mahasiswa.getNim() != null ? mahasiswa.getNim() : "");
            mahasiswaFakultasField.setText(mahasiswa.getFakultas() != null ? mahasiswa.getFakultas() : "");
            mahasiswaJurusanField.setText(mahasiswa.getJurusan() != null ? mahasiswa.getJurusan() : "");
            semesterSpinner.setValue(mahasiswa.getSemester() > 0 ? mahasiswa.getSemester() : 1);
        }
    }
    
    private void saveProfile() {
        try {
            // Validate input
            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check if password change is requested
            boolean changePassword = !String.valueOf(currentPasswordField.getPassword()).isEmpty() ||
                                   !String.valueOf(newPasswordField.getPassword()).isEmpty() ||
                                   !String.valueOf(confirmPasswordField.getPassword()).isEmpty();
            
            if (changePassword) {
                if (!validatePasswordChange()) {
                    return;
                }
            }
            
            // Update user data
            currentUser.setName(nameField.getText().trim());
            
            if (currentUser instanceof Dosen) {
                Dosen dosen = (Dosen) currentUser;
                dosen.setFakultas(fakultasField.getText().trim());
                dosen.setJurusan(jurusanField.getText().trim());
            } else if (currentUser instanceof Mahasiswa) {
                Mahasiswa mahasiswa = (Mahasiswa) currentUser;
                mahasiswa.setFakultas(mahasiswaFakultasField.getText().trim());
                mahasiswa.setJurusan(mahasiswaJurusanField.getText().trim());
                mahasiswa.setSemester((Integer) semesterSpinner.getValue());
            }
            
            // Handle password change if requested
            if (changePassword) {
                String newPassword = String.valueOf(newPasswordField.getPassword());
                String salt = PasswordUtils.generateSalt();
                String hashedPassword = PasswordUtils.hashPassword(newPassword, salt);
                currentUser.setPassword(hashedPassword);
                currentUser.setSalt(salt);
            }
            
            // Save to database
            boolean success = campusService.updateUserProfile(currentUser);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Profile berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui profile!", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validatePasswordChange() {
        String currentPassword = String.valueOf(currentPasswordField.getPassword());
        String newPassword = String.valueOf(newPasswordField.getPassword());
        String confirmPassword = String.valueOf(confirmPasswordField.getPassword());
        
        // Validate current password
        if (currentPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password saat ini harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        String hashedCurrentPassword = PasswordUtils.hashPassword(currentPassword, currentUser.getSalt());
        if (!hashedCurrentPassword.equals(currentUser.getPassword())) {
            JOptionPane.showMessageDialog(this, "Password saat ini salah!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validate new password
        if (newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password baru harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (newPassword.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password baru minimal 6 karakter!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validate password confirmation
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password tidak cocok!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private void setDialogProperties() {
        setSize(500, 700);
        setLocationRelativeTo(getParent());
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
}
