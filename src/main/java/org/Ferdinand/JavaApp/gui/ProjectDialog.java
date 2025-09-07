package org.Ferdinand.JavaApp.gui;

import org.Ferdinand.JavaApp.model.Project;
import org.Ferdinand.JavaApp.service.CampusService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ProjectDialog extends JDialog {
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextArea requirementsArea;
    private JTextField deadlineField;
    private JSpinner maxParticipantsSpinner;
    private JComboBox<Project.ProjectStatus> statusComboBox;
    private JButton saveButton;
    private JButton cancelButton;
    
    private Project project;
    private boolean confirmed = false;
    private final CampusService campusService;
    
    public ProjectDialog(Frame parent, String title, Project project) {
        super(parent, title, true);
        this.project = project;
        this.campusService = CampusService.getInstance();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setDialogProperties();
        
        if (project != null) {
            populateFields();
        }
    }
    
    private void initializeComponents() {
        titleField = new JTextField(30);
        descriptionArea = new JTextArea(5, 30);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        requirementsArea = new JTextArea(3, 30);
        requirementsArea.setLineWrap(true);
        requirementsArea.setWrapStyleWord(true);
        
        deadlineField = new JTextField(15);
        deadlineField.setToolTipText("Format: dd/MM/yyyy");
        
        maxParticipantsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        
        statusComboBox = new JComboBox<>(Project.ProjectStatus.values());
        
        saveButton = new JButton("Simpan");
        cancelButton = new JButton("Batal");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("Judul Project:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(titleField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST; gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // Requirements
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Requirements:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST; gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(new JScrollPane(requirementsArea), gbc);
        
        // Deadline
        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Deadline:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(deadlineField, gbc);
        
        // Max Participants
        gbc.gridx = 0; gbc.gridy = 4; gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Max Peserta:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(maxParticipantsSpinner, gbc);
        
        // Status (only for edit mode)
        if (project != null) {
            gbc.gridx = 0; gbc.gridy = 5; gbc.anchor = GridBagConstraints.EAST;
            gbc.fill = GridBagConstraints.NONE;
            mainPanel.add(new JLabel("Status:"), gbc);
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST; gbc.fill = GridBagConstraints.HORIZONTAL;
            mainPanel.add(statusComboBox, gbc);
        }
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveProject();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    
    private void populateFields() {
        titleField.setText(project.getTitle());
        descriptionArea.setText(project.getDescription());
        requirementsArea.setText(project.getRequirements());
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        deadlineField.setText(dateFormat.format(project.getDeadline()));
        
        maxParticipantsSpinner.setValue(project.getMaxParticipants());
        statusComboBox.setSelectedItem(project.getStatus());
    }
    
    private void saveProject() {
        try {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String requirements = requirementsArea.getText().trim();
            String deadlineText = deadlineField.getText().trim();
            
            if (title.isEmpty() || description.isEmpty() || requirements.isEmpty() || deadlineText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua field harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            Date deadline = dateFormat.parse(deadlineText);
            
            if (deadline.before(new Date())) {
                JOptionPane.showMessageDialog(this, "Deadline tidak boleh di masa lalu!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int maxParticipants = (Integer) maxParticipantsSpinner.getValue();
            
            if (project == null) {
                // Create new project
                String projectId = campusService.generateProjectId();
                project = new Project(projectId, title, description, requirements, 
                                    deadline, maxParticipants, null);
                // Save new project to database
                campusService.addProject(project);
            } else {
                // Update existing project
                project.setTitle(title);
                project.setDescription(description);
                project.setRequirements(requirements);
                project.setDeadline(deadline);
                project.setMaxParticipants(maxParticipants);
                project.setStatus((Project.ProjectStatus) statusComboBox.getSelectedItem());
                
                // Save changes to database
                try {
                    campusService.updateProject(project);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan perubahan: " + e.getMessage(), 
                                                "Error", JOptionPane.ERROR_MESSAGE);
                    return; // Don't close dialog if save failed
                }
            }
            
            confirmed = true;
            dispose();
            
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal salah! Gunakan format dd/MM/yyyy", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void setDialogProperties() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Project getProject() {
        return project;
    }
}
