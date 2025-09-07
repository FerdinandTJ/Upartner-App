package org.Ferdinand.JavaApp.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import org.Ferdinand.JavaApp.model.Application;
import org.Ferdinand.JavaApp.model.ChatMessage;
import org.Ferdinand.JavaApp.model.ChatRoom;
import org.Ferdinand.JavaApp.model.Mahasiswa;
import org.Ferdinand.JavaApp.model.Project;
import org.Ferdinand.JavaApp.service.CampusService;
import org.Ferdinand.JavaApp.service.ChatService;

public class MahasiswaDashboard extends JFrame {
    private final CampusService campusService;
    private final Mahasiswa currentMahasiswa;
    private JTable availableProjectTable;
    private JTable myApplicationTable;
    private DefaultTableModel availableProjectTableModel;
    private DefaultTableModel myApplicationTableModel;
    private JLabel welcomeLabel;
    
    public MahasiswaDashboard() {
        campusService = CampusService.getInstance();
        currentMahasiswa = (Mahasiswa) campusService.getCurrentUser();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setFrameProperties();
        refreshData();
    }
    
    private void initializeComponents() {
        // Initialize table models
        String[] availableProjectColumns = {"ID", "Judul", "Dosen", "Deadline", "Slot Tersisa", "Status"};
        availableProjectTableModel = new DefaultTableModel(availableProjectColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        availableProjectTable = new JTable(availableProjectTableModel);
        
        String[] myApplicationColumns = {"ID", "Project", "Dosen", "Status", "Tanggal Apply", "Catatan"};
        myApplicationTableModel = new DefaultTableModel(myApplicationColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        myApplicationTable = new JTable(myApplicationTableModel);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 58, 64));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        welcomeLabel = new JLabel("Selamat datang, " + currentMahasiswa.getName() + " (" + currentMahasiswa.getNim() + ")");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        
        // Create status panel for active project
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.add(welcomeLabel, BorderLayout.NORTH);
        
        // Add active project status
        updateActiveProjectStatus(leftPanel);
        
        headerPanel.add(leftPanel, BorderLayout.WEST);
        
        // Header buttons panel
        JPanel headerButtonsPanel = new JPanel(new FlowLayout());
        headerButtonsPanel.setOpaque(false);
        
        JButton profileButton = new JButton("Profile");
        JButton logoutButton = new JButton("Logout");
        
        profileButton.addActionListener(e -> showProfileDialog());
        logoutButton.addActionListener(e -> logout());
        
        headerButtonsPanel.add(profileButton);
        headerButtonsPanel.add(logoutButton);
        
        headerPanel.add(headerButtonsPanel, BorderLayout.EAST);
        
        // Main Panel with Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Available Projects Tab
        JPanel availableProjectsPanel = createAvailableProjectsPanel();
        tabbedPane.addTab("Project Tersedia", availableProjectsPanel);
        
        // My Applications Tab
        JPanel myApplicationsPanel = createMyApplicationsPanel();
        tabbedPane.addTab("Aplikasi Saya", myApplicationsPanel);
        
        // Project Chat Tab
        JPanel chatPanel = createChatPanel();
        tabbedPane.addTab("Chat Project", chatPanel);
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createAvailableProjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton applyButton = new JButton("Apply Project");
        JButton refreshButton = new JButton("Refresh");
        JButton detailButton = new JButton("Detail Project");
        
        applyButton.addActionListener(e -> applyToProject());
        refreshButton.addActionListener(e -> refreshAvailableProjectTable());
        detailButton.addActionListener(e -> viewProjectDetails());
        
        buttonPanel.add(applyButton);
        buttonPanel.add(detailButton);
        buttonPanel.add(refreshButton);
        
        // Table
        JScrollPane scrollPane = new JScrollPane(availableProjectTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createMyApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshMyApplicationTable());
        buttonPanel.add(refreshButton);
        
        // Table
        JScrollPane scrollPane = new JScrollPane(myApplicationTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createChatPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header
        JLabel headerLabel = new JLabel("Chat Project - Komunikasi dengan Dosen");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(headerLabel, BorderLayout.NORTH);
        
        // Projects table for chat access (only projects where student is accepted)
        String[] chatColumnNames = {"ID Project", "Nama Project", "Dosen", "Status Chat"};
        DefaultTableModel chatTableModel = new DefaultTableModel(chatColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable chatProjectTable = new JTable(chatTableModel);
        JScrollPane chatScrollPane = new JScrollPane(chatProjectTable);
        chatScrollPane.setPreferredSize(new Dimension(800, 300));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton openChatButton = new JButton("Buka Chat");
        JButton refreshChatButton = new JButton("Refresh");
        buttonPanel.add(openChatButton);
        buttonPanel.add(refreshChatButton);
        
        // Refresh chat projects for student
        refreshStudentChatProjects(chatTableModel);
        
        // Event handlers
        openChatButton.addActionListener(e -> {
            int selectedRow = chatProjectTable.getSelectedRow();
            if (selectedRow != -1) {
                String projectId = (String) chatTableModel.getValueAt(selectedRow, 0);
                Project project = getProjectById(projectId);
                if (project != null) {
                    openStudentProjectChat(project);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Pilih project untuk chat!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        refreshChatButton.addActionListener(e -> refreshStudentChatProjects(chatTableModel));
        
        // Layout
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(chatScrollPane, BorderLayout.CENTER);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void setupEventHandlers() {
        // Event handlers are set in the respective panel creation methods
    }
    
    private void applyToProject() {
        int selectedRow = availableProjectTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih project yang akan diapply!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String projectId = (String) availableProjectTableModel.getValueAt(selectedRow, 0);
        Project project = getProjectById(projectId);
        
        if (project != null) {
            // Check if mahasiswa has active project
            if (campusService.hasActiveProject(currentMahasiswa)) {
                Project activeProject = campusService.getActiveProject(currentMahasiswa);
                String message = "Anda sudah bergabung dalam project aktif: \"" + activeProject.getTitle() + "\".\n" +
                               "Selesaikan project tersebut (status COMPLETED) sebelum apply project baru.";
                JOptionPane.showMessageDialog(this, message, "Tidak Dapat Apply", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Check if already applied
            if (campusService.hasAppliedToProject(currentMahasiswa, project)) {
                JOptionPane.showMessageDialog(this, "Anda sudah apply ke project ini!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Check if project still has available slots
            if (campusService.getAcceptedApplicationsCount(project) >= project.getMaxParticipants()) {
                JOptionPane.showMessageDialog(this, "Project sudah mencapai maksimum peserta!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Show apply dialog
            ApplyProjectDialog dialog = new ApplyProjectDialog(this, project);
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                String motivation = dialog.getMotivation();
                String applicationId = campusService.generateApplicationId();
                Application application = new Application(applicationId, project, currentMahasiswa, motivation);
                campusService.addApplication(application);
                
                JOptionPane.showMessageDialog(this, "Aplikasi berhasil dikirim!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            }
        }
    }
    
    private void viewProjectDetails() {
        int selectedRow = availableProjectTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih project yang akan dilihat!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String projectId = (String) availableProjectTableModel.getValueAt(selectedRow, 0);
        Project project = getProjectById(projectId);
        
        if (project != null) {
            ProjectDetailDialog dialog = new ProjectDetailDialog(this, project);
            dialog.setVisible(true);
        }
    }
    
    private Application findApplicationById(String id) {
        List<Application> applications = campusService.getApplicationsByMahasiswa(currentMahasiswa);
        for (Application app : applications) {
            if (app.getId().equals(id)) {
                return app;
            }
        }
        return null;
    }
    
    private void refreshData() {
        refreshAvailableProjectTable();
        refreshMyApplicationTable();
        // Update active project status in header when data refreshes
        updateActiveProjectStatusInHeader();
    }
    
    private void updateActiveProjectStatus(JPanel leftPanel) {
        if (campusService.hasActiveProject(currentMahasiswa)) {
            Project activeProject = campusService.getActiveProject(currentMahasiswa);
            JLabel statusLabel = new JLabel("🔴 Project Aktif: " + activeProject.getTitle());
            statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            statusLabel.setForeground(new Color(255, 193, 7)); // Warning yellow
            leftPanel.add(statusLabel, BorderLayout.CENTER);
        } else {
            JLabel statusLabel = new JLabel("✅ Tidak ada project aktif - Dapat apply project baru");
            statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            statusLabel.setForeground(new Color(40, 167, 69)); // Success green
            leftPanel.add(statusLabel, BorderLayout.CENTER);
        }
    }
    
    private void updateActiveProjectStatusInHeader() {
        // This method will be called to refresh status when needed
        // For now, we'll handle it in data refresh
    }
    
    private void refreshAvailableProjectTable() {
        availableProjectTableModel.setRowCount(0);
        List<Project> projects = campusService.getAvailableProjects();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        boolean hasActiveProject = campusService.hasActiveProject(currentMahasiswa);
        
        for (Project project : projects) {
            int availableSlots = project.getMaxParticipants() - campusService.getAcceptedApplicationsCount(project);
            
            // Determine project status for this student
            String projectStatus = project.getStatus().toString();
            if (hasActiveProject) {
                projectStatus += " (Tidak dapat apply - sudah ada project aktif)";
            } else if (campusService.hasAppliedToProject(currentMahasiswa, project)) {
                projectStatus += " (Sudah apply)";
            } else if (availableSlots <= 0) {
                projectStatus += " (Penuh)";
            } else {
                projectStatus += " (Dapat apply)";
            }
            
            Object[] row = {
                project.getId(),
                project.getTitle(),
                project.getDosen().getName(),
                dateFormat.format(project.getDeadline()),
                availableSlots,
                projectStatus
            };
            availableProjectTableModel.addRow(row);
        }
    }
    
    private void refreshMyApplicationTable() {
        myApplicationTableModel.setRowCount(0);
        List<Application> applications = campusService.getApplicationsByMahasiswa(currentMahasiswa);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        
        for (Application app : applications) {
            Object[] row = {
                app.getId(),
                app.getProject().getTitle(),
                app.getProject().getDosen().getName(),
                app.getStatus(),
                dateFormat.format(app.getApplicationDate()),
                app.getNotes().isEmpty() ? "-" : app.getNotes()
            };
            myApplicationTableModel.addRow(row);
        }
    }
    
    private void refreshStudentChatProjects(DefaultTableModel model) {
        model.setRowCount(0);
        
        // Get applications where student is accepted
        List<Application> acceptedApplications = campusService.getApplicationsByMahasiswa(currentMahasiswa);
        
        for (Application app : acceptedApplications) {
            if (app.getStatus() == Application.ApplicationStatus.ACCEPTED) {
                Project project = app.getProject();
                
                // Check if chat room exists for this project
                ChatService chatService = ChatService.getInstance();
                ChatRoom chatRoom = chatService.getProjectChatRoom(project.getId());
                String chatStatus = chatRoom != null ? "Tersedia" : "Tidak Tersedia";
                
                model.addRow(new Object[]{
                    project.getId(),
                    project.getTitle(),
                    project.getDosen().getName(),
                    chatStatus
                });
            }
        }
    }
    
    private void openStudentProjectChat(Project project) {
        try {
            ChatService chatService = ChatService.getInstance();
            ChatRoom chatRoom = chatService.getProjectChatRoom(project.getId());
            
            if (chatRoom == null) {
                JOptionPane.showMessageDialog(this, 
                    "Chat room belum tersedia untuk project ini.\nHubungi dosen untuk mengaktifkan chat.", 
                    "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Check if student is member of chat room
            if (!chatRoom.getMemberIds().contains(currentMahasiswa.getId())) {
                JOptionPane.showMessageDialog(this, 
                    "Anda belum ditambahkan ke chat room ini.\nHubungi dosen untuk bergabung.", 
                    "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Create and show chat dialog for student
            showStudentChatDialog(chatRoom, project);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showStudentChatDialog(ChatRoom chatRoom, Project project) {
        JDialog chatDialog = new JDialog(this, "Chat Project: " + project.getTitle(), true);
        chatDialog.setSize(600, 500);
        chatDialog.setLocationRelativeTo(this);
        
        // Chat area
        JTextArea chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 12));
        chatArea.setBackground(new Color(248, 249, 250));
        chatArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        
        // Message input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField messageField = new JTextField();
        messageField.setFont(new Font("Arial", Font.PLAIN, 14));
        messageField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        
        JButton sendButton = new JButton("Kirim");
        sendButton.setBackground(new Color(0, 123, 255));
        sendButton.setForeground(Color.WHITE);
        sendButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        sendButton.setFocusPainted(false);
        
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        
        // Layout
        chatDialog.setLayout(new BorderLayout());
        chatDialog.add(chatScrollPane, BorderLayout.CENTER);
        chatDialog.add(inputPanel, BorderLayout.SOUTH);
        
        // Load existing messages
        refreshStudentChatMessages(chatRoom, chatArea);
        
        // Send message action
        Runnable sendMessage = () -> {
            String message = messageField.getText().trim();
            if (!message.isEmpty()) {
                ChatService chatService = ChatService.getInstance();
                chatService.sendMessage(chatRoom.getId(), currentMahasiswa.getId(), currentMahasiswa.getName(), message);
                messageField.setText("");
                refreshStudentChatMessages(chatRoom, chatArea);
            }
        };
        
        sendButton.addActionListener(e -> sendMessage.run());
        messageField.addActionListener(e -> sendMessage.run());
        
        // Auto refresh timer
        Timer refreshTimer = new Timer(3000, e -> refreshStudentChatMessages(chatRoom, chatArea));
        refreshTimer.start();
        
        chatDialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                refreshTimer.stop();
            }
        });
        
        chatDialog.setVisible(true);
    }
    
    private void refreshStudentChatMessages(ChatRoom chatRoom, JTextArea chatArea) {
        ChatService chatService = ChatService.getInstance();
        List<ChatMessage> messages = chatService.getRoomMessages(chatRoom.getId(), 50);
        
        StringBuilder chatText = new StringBuilder();
        for (ChatMessage message : messages) {
            String time = message.getSentAt() != null ? 
                message.getSentAt().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")) : "";
            
            // Add styling based on sender
            String senderLabel = message.getSenderName();
            if (message.getSenderId().equals(currentMahasiswa.getId())) {
                senderLabel = "Saya";
            }
            
            chatText.append(String.format("[%s] %s: %s\n", time, senderLabel, message.getMessage()));
        }
        
        chatArea.setText(chatText.toString());
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
    
    private Project getProjectById(String id) {
        List<Project> allProjects = campusService.getAllProjects();
        for (Project project : allProjects) {
            if (project.getId().equals(id)) {
                return project;
            }
        }
        return null;
    }
    
    private void setFrameProperties() {
        setTitle("Dashboard Mahasiswa - " + currentMahasiswa.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }

    private void showProfileDialog() {
        ProfileDialog profileDialog = new ProfileDialog(this);
        profileDialog.setVisible(true);
    }

    private void logout() {
        int result = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin logout?", 
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
            
        if (result == JOptionPane.YES_OPTION) {
            campusService.logout();
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
