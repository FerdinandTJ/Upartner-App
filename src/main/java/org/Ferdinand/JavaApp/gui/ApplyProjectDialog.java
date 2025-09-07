package org.Ferdinand.JavaApp.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import org.Ferdinand.JavaApp.model.Project;

public class ApplyProjectDialog extends JDialog {
    private JTextArea motivationArea;
    private JButton applyButton;
    private JButton cancelButton;
    
    private final Project project;
    private boolean confirmed = false;
    private String motivation = "";
    
    public ApplyProjectDialog(Frame parent, Project project) {
        super(parent, "Apply Project", true);
        this.project = project;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setDialogProperties();
    }
    
    private void initializeComponents() {
        motivationArea = new JTextArea(8, 40);
        motivationArea.setLineWrap(true);
        motivationArea.setWrapStyleWord(true);
        motivationArea.setToolTipText("Jelaskan motivasi dan alasan Anda mengapa ingin bergabung dalam project ini");
        
        applyButton = new JButton("Apply");
        cancelButton = new JButton("Batal");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header Panel with Project Info
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        headerPanel.setBackground(new Color(52, 152, 219));
        
        JLabel titleLabel = new JLabel("Apply ke Project: " + project.getTitle());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Project Info Panel
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("Informasi Project"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        infoPanel.add(new JLabel("Dosen:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(project.getDosen().getName()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        infoPanel.add(new JLabel("Max Peserta:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel(String.valueOf(project.getMaxParticipants())), gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        infoPanel.add(new JLabel("Slot Tersisa:"), gbc);
        gbc.gridx = 1;
        int availableSlots = project.getMaxParticipants() - project.getAcceptedApplicationsCount();
        infoPanel.add(new JLabel(String.valueOf(availableSlots)), gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.NORTHWEST;
        infoPanel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        JTextArea descArea = new JTextArea(project.getDescription());
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBackground(getBackground());
        JScrollPane descScrollPane = new JScrollPane(descArea);
        descScrollPane.setPreferredSize(new Dimension(300, 80));
        infoPanel.add(descScrollPane, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0; gbc.weighty = 0;
        infoPanel.add(new JLabel("Requirements:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        JTextArea reqArea = new JTextArea(project.getRequirements());
        reqArea.setEditable(false);
        reqArea.setLineWrap(true);
        reqArea.setWrapStyleWord(true);
        reqArea.setBackground(getBackground());
        JScrollPane reqScrollPane = new JScrollPane(reqArea);
        reqScrollPane.setPreferredSize(new Dimension(300, 60));
        infoPanel.add(reqScrollPane, gbc);
        
        // Motivation Panel
        JPanel motivationPanel = new JPanel(new BorderLayout());
        motivationPanel.setBorder(BorderFactory.createTitledBorder("Motivasi dan Alasan Anda"));
        
        JLabel instructionLabel = new JLabel("Jelaskan mengapa Anda tertarik dan cocok untuk project ini:");
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        
        JScrollPane motivationScrollPane = new JScrollPane(motivationArea);
        motivationScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        motivationPanel.add(instructionLabel, BorderLayout.NORTH);
        motivationPanel.add(motivationScrollPane, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(applyButton);
        buttonPanel.add(cancelButton);
        
        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(motivationPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        applyButton.addActionListener(e -> submitApplication());
        cancelButton.addActionListener(e -> dispose());
        
        // Auto-resize dialog when text is typed
        motivationArea.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                pack();
            }
        });
    }
    
    private void submitApplication() {
        motivation = motivationArea.getText().trim();
        
        if (motivation.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Motivasi harus diisi!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (motivation.length() < 50) {
            JOptionPane.showMessageDialog(this, 
                "Motivasi minimal 50 karakter!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        confirmed = true;
        dispose();
    }
    
    private void setDialogProperties() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(getParent());
        setResizable(true);
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public String getMotivation() {
        return motivation;
    }
}
