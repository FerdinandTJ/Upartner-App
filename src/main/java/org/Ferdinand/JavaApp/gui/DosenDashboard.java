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
import org.Ferdinand.JavaApp.model.Dosen;
import org.Ferdinand.JavaApp.model.Project;
import org.Ferdinand.JavaApp.service.CampusService;

public class DosenDashboard extends JFrame {
    private final CampusService campusService;
    private final Dosen currentDosen;
    private JTable projectTable;
    private JTable applicationTable;
    private DefaultTableModel projectTableModel;
    private DefaultTableModel applicationTableModel;
    private JLabel welcomeLabel;
    
    public DosenDashboard() {
        campusService = CampusService.getInstance();
        currentDosen = (Dosen) campusService.getCurrentUser();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setFrameProperties();
        refreshData();
    }
    
    private void initializeComponents() {
        welcomeLabel = new JLabel("Selamat datang, " + currentDosen.getName() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        // Project Table
        String[] projectColumns = {"ID", "Judul Project", "Deadline", "Max Peserta", "Peserta Diterima", "Status"};
        projectTableModel = new DefaultTableModel(projectColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        projectTable = new JTable(projectTableModel);
        
        // Application Table
        String[] applicationColumns = {"ID", "Project", "Nama Mahasiswa", "NIM", "Status", "Tanggal Apply"};
        applicationTableModel = new DefaultTableModel(applicationColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applicationTable = new JTable(applicationTableModel);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        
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
        
        // Project Management Tab
        JPanel projectPanel = createProjectPanel();
        tabbedPane.addTab("Kelola Project", projectPanel);
        
        // Application Management Tab
        JPanel applicationPanel = createApplicationPanel();
        tabbedPane.addTab("Kelola Aplikasi", applicationPanel);
        
        // Project Chat Tab
        JPanel chatPanel = createChatPanel();
        tabbedPane.addTab("Chat Project", chatPanel);
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private JPanel createProjectPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addProjectButton = new JButton("Tambah Project");
        JButton editProjectButton = new JButton("Edit Project");
        JButton deleteProjectButton = new JButton("Hapus Project");
        
        addProjectButton.addActionListener(e -> showAddProjectDialog());
        editProjectButton.addActionListener(e -> editSelectedProject());
        deleteProjectButton.addActionListener(e -> deleteSelectedProject());
        
        buttonPanel.add(addProjectButton);
        buttonPanel.add(editProjectButton);
        buttonPanel.add(deleteProjectButton);
        
        // Table Panel
        JScrollPane scrollPane = new JScrollPane(projectTable);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createApplicationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton approveButton = new JButton("Terima");
        JButton rejectButton = new JButton("Tolak");
        JButton viewDetailsButton = new JButton("Lihat Detail");
        
        approveButton.addActionListener(e -> approveApplication());
        rejectButton.addActionListener(e -> rejectApplication());
        viewDetailsButton.addActionListener(e -> viewApplicationDetails());
        
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(viewDetailsButton);
        
        // Table Panel
        JScrollPane scrollPane = new JScrollPane(applicationTable);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createChatPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header
        JLabel headerLabel = new JLabel("Chat Project - Komunikasi dengan Mahasiswa");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Projects table for chat access
        String[] chatColumnNames = {"ID Project", "Nama Project", "Jumlah Mahasiswa", "Status"};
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
        JPanel buttonPanel2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton openChatButton = new JButton("Buka Chat");
        JButton refreshButton = new JButton("Refresh");
        buttonPanel2.add(openChatButton);
        buttonPanel2.add(refreshButton);
        
        // Refresh projects for chat
        refreshChatProjects(chatTableModel);
        
        // Event handlers
        openChatButton.addActionListener(e -> {
            int selectedRow = chatProjectTable.getSelectedRow();
            if (selectedRow >= 0) {
                String projectId = (String) chatTableModel.getValueAt(selectedRow, 0);
                Project project = getProjectById(projectId);
                if (project != null) {
                    openProjectChat(project);
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Pilih project terlebih dahulu!", 
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        refreshButton.addActionListener(e -> refreshChatProjects(chatTableModel));
        
        panel.add(headerLabel, BorderLayout.NORTH);
        panel.add(chatScrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel2, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void refreshChatProjects(DefaultTableModel model) {
        model.setRowCount(0);
        List<Project> dosenProjects = campusService.getProjectsByDosen(currentDosen);
        
        for (Project project : dosenProjects) {
            int acceptedStudents = campusService.getAcceptedApplicationsCount(project);
            String status = project.getStatus().toString();
            
            model.addRow(new Object[]{
                project.getId(),
                project.getTitle(),
                acceptedStudents,
                status
            });
        }
    }
    
    private void openProjectChat(Project project) {
        try {
            // Debug: Print project info
            System.out.println("DEBUG: Opening chat for project: " + project.getId() + " - " + project.getTitle());
            
            // Check if project has accepted students
            int acceptedCount = campusService.getAcceptedApplicationsCount(project);
            System.out.println("DEBUG: Accepted students count: " + acceptedCount);
            
            if (acceptedCount == 0) {
                JOptionPane.showMessageDialog(this, 
                    "Project ini belum memiliki mahasiswa yang diterima.\nTidak ada yang bisa diajak chat.", 
                    "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Get or create project chat room
            org.Ferdinand.JavaApp.service.ChatService chatService = 
                org.Ferdinand.JavaApp.service.ChatService.getInstance();
            
            org.Ferdinand.JavaApp.model.ChatRoom chatRoom = chatService.getProjectChatRoom(project.getId());
            System.out.println("DEBUG: Existing chat room: " + (chatRoom != null ? chatRoom.getId() : "null"));
            
            if (chatRoom == null) {
                System.out.println("DEBUG: Creating new chat room for project: " + project.getId());
                chatRoom = chatService.createProjectChatRoom(project.getId(), currentDosen.getId());
                System.out.println("DEBUG: Created chat room: " + (chatRoom != null ? chatRoom.getId() : "failed"));
            }
            
            if (chatRoom != null) {
                // Create and show simple chat dialog for professor
                showProjectChatDialog(chatRoom, project);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Gagal membuka chat room untuk project ini.\nPesan debug: Lihat console untuk detail.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Terjadi kesalahan: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showProjectChatDialog(org.Ferdinand.JavaApp.model.ChatRoom chatRoom, Project project) {
        JDialog chatDialog = new JDialog(this, "Chat Project: " + project.getTitle(), true);
        chatDialog.setSize(600, 500);
        chatDialog.setLocationRelativeTo(this);
        
        // Chat area
        JTextArea chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        
        // Message input
        JPanel inputPanel = new JPanel(new BorderLayout());
        JTextField messageField = new JTextField();
        JButton sendButton = new JButton("Kirim");
        
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        
        // Layout
        chatDialog.setLayout(new BorderLayout());
        chatDialog.add(chatScrollPane, BorderLayout.CENTER);
        chatDialog.add(inputPanel, BorderLayout.SOUTH);
        
        // Load existing messages
        refreshChatMessages(chatRoom, chatArea);
        
        // Send message action
        Runnable sendMessage = () -> {
            String message = messageField.getText().trim();
            if (!message.isEmpty()) {
                org.Ferdinand.JavaApp.service.ChatService chatService = 
                    org.Ferdinand.JavaApp.service.ChatService.getInstance();
                chatService.sendMessage(chatRoom.getId(), currentDosen.getId(), currentDosen.getName(), message);
                messageField.setText("");
                refreshChatMessages(chatRoom, chatArea);
            }
        };
        
        sendButton.addActionListener(e -> sendMessage.run());
        messageField.addActionListener(e -> sendMessage.run());
        
        // Auto refresh timer
        Timer refreshTimer = new Timer(3000, e -> refreshChatMessages(chatRoom, chatArea));
        refreshTimer.start();
        
        chatDialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                refreshTimer.stop();
            }
        });
        
        chatDialog.setVisible(true);
    }
    
    private void refreshChatMessages(org.Ferdinand.JavaApp.model.ChatRoom chatRoom, JTextArea chatArea) {
        org.Ferdinand.JavaApp.service.ChatService chatService = 
            org.Ferdinand.JavaApp.service.ChatService.getInstance();
        
        List<org.Ferdinand.JavaApp.model.ChatMessage> messages = 
            chatService.getRoomMessages(chatRoom.getId(), 50);
        
        StringBuilder chatText = new StringBuilder();
        for (org.Ferdinand.JavaApp.model.ChatMessage message : messages) {
            String time = message.getSentAt() != null ? 
                message.getSentAt().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")) : "";
            chatText.append(String.format("[%s] %s: %s\n", time, message.getSenderName(), message.getMessage()));
        }
        
        chatArea.setText(chatText.toString());
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
    
    private Project getProjectById(String id) {
        for (Project project : campusService.getAllProjects()) {
            if (project.getId().equals(id)) {
                return project;
            }
        }
        return null;
    }
    
    private void setupEventHandlers() {
        // Double click to edit project
        projectTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    editSelectedProject();
                }
            }
        });
        
        // Double click to view application details
        applicationTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    viewApplicationDetails();
                }
            }
        });
    }
    
    private void showAddProjectDialog() {
        ProjectDialog dialog = new ProjectDialog(this, "Tambah Project Baru", null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            Project newProject = dialog.getProject();
            newProject.setDosen(currentDosen);
            campusService.addProject(newProject);
            refreshProjectTable();
        }
    }
    
    private void editSelectedProject() {
        int selectedRow = projectTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih project yang akan diedit!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String projectId = (String) projectTableModel.getValueAt(selectedRow, 0);
        Project project = findProjectById(projectId);
        
        if (project != null) {
            ProjectDialog dialog = new ProjectDialog(this, "Edit Project", project);
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                refreshProjectTable();
            }
        }
    }
    
    private void deleteSelectedProject() {
        int selectedRow = projectTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih project yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin menghapus project ini?", 
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
            
        if (result == JOptionPane.YES_OPTION) {
            String projectId = (String) projectTableModel.getValueAt(selectedRow, 0);
            Project project = findProjectById(projectId);
            if (project != null) {
                campusService.getAllProjects().remove(project);
                refreshProjectTable();
            }
        }
    }
    
    private void approveApplication() {
        int selectedRow = applicationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih aplikasi yang akan disetujui!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String applicationId = (String) applicationTableModel.getValueAt(selectedRow, 0);
        Application application = findApplicationById(applicationId);
        
        if (application != null && application.getStatus() == Application.ApplicationStatus.PENDING) {
            // Check if project still has available slots
            Project project = application.getProject();
            if (campusService.getAcceptedApplicationsCount(project) >= project.getMaxParticipants()) {
                JOptionPane.showMessageDialog(this, "Project sudah mencapai maksimum peserta!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String notes = JOptionPane.showInputDialog(this, "Catatan untuk mahasiswa (opsional):");
            campusService.updateApplicationStatus(application, Application.ApplicationStatus.ACCEPTED, notes != null ? notes : "");
            refreshApplicationTable();
            JOptionPane.showMessageDialog(this, "Aplikasi berhasil disetujui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void rejectApplication() {
        int selectedRow = applicationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih aplikasi yang akan ditolak!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String applicationId = (String) applicationTableModel.getValueAt(selectedRow, 0);
        Application application = findApplicationById(applicationId);
        
        if (application != null && application.getStatus() == Application.ApplicationStatus.PENDING) {
            String notes = JOptionPane.showInputDialog(this, "Alasan penolakan:");
            if (notes != null && !notes.trim().isEmpty()) {
                campusService.updateApplicationStatus(application, Application.ApplicationStatus.REJECTED, notes);
                refreshApplicationTable();
                JOptionPane.showMessageDialog(this, "Aplikasi berhasil ditolak!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void viewApplicationDetails() {
        int selectedRow = applicationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih aplikasi yang akan dilihat!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String applicationId = (String) applicationTableModel.getValueAt(selectedRow, 0);
        Application application = findApplicationById(applicationId);
        
        if (application != null) {
            ApplicationDetailDialog dialog = new ApplicationDetailDialog(this, application);
            dialog.setVisible(true);
        }
    }
    
    private void refreshData() {
        refreshProjectTable();
        refreshApplicationTable();
    }
    
    private void refreshProjectTable() {
        projectTableModel.setRowCount(0);
        List<Project> projects = campusService.getProjectsByDosen(currentDosen);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        
        for (Project project : projects) {
            Object[] row = {
                project.getId(),
                project.getTitle(),
                dateFormat.format(project.getDeadline()),
                project.getMaxParticipants(),
                campusService.getAcceptedApplicationsCount(project),
                project.getStatus()
            };
            projectTableModel.addRow(row);
        }
    }
    
    private void refreshApplicationTable() {
        applicationTableModel.setRowCount(0);
        List<Project> projects = campusService.getProjectsByDosen(currentDosen);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        
        for (Project project : projects) {
            List<Application> applications = campusService.getApplicationsByProject(project);
            for (Application app : applications) {
                Object[] row = {
                    app.getId(),
                    project.getTitle(),
                    app.getMahasiswa().getName(),
                    app.getMahasiswa().getNim(),
                    app.getStatus(),
                    dateFormat.format(app.getApplicationDate())
                };
                applicationTableModel.addRow(row);
            }
        }
    }
    
    private Project findProjectById(String id) {
        for (Project project : campusService.getAllProjects()) {
            if (project.getId().equals(id)) {
                return project;
            }
        }
        return null;
    }
    
    private Application findApplicationById(String id) {
        // Search through all projects owned by current dosen
        List<Project> dosenProjects = campusService.getProjectsByDosen(currentDosen);
        for (Project project : dosenProjects) {
            List<Application> applications = campusService.getApplicationsByProject(project);
            for (Application app : applications) {
                if (app.getId().equals(id)) {
                    return app;
                }
            }
        }
        return null;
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
    
    private void setFrameProperties() {
        setTitle("Dashboard Dosen - " + currentDosen.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
    }
}
