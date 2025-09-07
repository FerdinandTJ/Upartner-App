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
import java.text.SimpleDateFormat;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import org.Ferdinand.JavaApp.model.Project;

public class ProjectDetailDialog extends JDialog {
    private final Project project;
    
    public ProjectDetailDialog(Frame parent, Project project) {
        super(parent, "Detail Project", true);
        this.project = project;
        
        initializeComponents();
        setDialogProperties();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel(project.getTitle());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Project ID
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("ID Project:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(project.getId()), gbc);
        
        // Dosen
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Dosen Pembimbing:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(project.getDosen().getName()), gbc);
        
        // Faculty and Department
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Fakultas:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(project.getDosen().getFakultas()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Jurusan:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(project.getDosen().getJurusan()), gbc);
        
        // Deadline
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Deadline:"), gbc);
        gbc.gridx = 1;
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        mainPanel.add(new JLabel(dateFormat.format(project.getDeadline())), gbc);
        
        // Max Participants
        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Maksimum Peserta:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(String.valueOf(project.getMaxParticipants())), gbc);
        
        // Available Slots
        gbc.gridx = 0; gbc.gridy = 6;
        mainPanel.add(new JLabel("Slot Tersisa:"), gbc);
        gbc.gridx = 1;
        int availableSlots = project.getMaxParticipants() - project.getAcceptedApplicationsCount();
        JLabel slotsLabel = new JLabel(String.valueOf(availableSlots));
        if (availableSlots > 0) {
            slotsLabel.setForeground(new Color(39, 174, 96));
        } else {
            slotsLabel.setForeground(Color.RED);
        }
        mainPanel.add(slotsLabel, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 7;
        mainPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        JLabel statusLabel = new JLabel(project.getStatus().toString());
        switch (project.getStatus()) {
            case OPEN:
                statusLabel.setForeground(new Color(39, 174, 96));
                break;
            case CLOSED:
                statusLabel.setForeground(Color.RED);
                break;
            case COMPLETED:
                statusLabel.setForeground(new Color(52, 73, 94));
                break;
        }
        mainPanel.add(statusLabel, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 8; gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        JTextArea descriptionArea = new JTextArea(project.getDescription());
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBackground(getBackground());
        descriptionArea.setBorder(BorderFactory.createEtchedBorder());
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setPreferredSize(new Dimension(400, 100));
        mainPanel.add(descScrollPane, gbc);
        
        // Requirements
        gbc.gridx = 0; gbc.gridy = 9; gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0; gbc.weighty = 0;
        mainPanel.add(new JLabel("Requirements:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        JTextArea requirementsArea = new JTextArea(project.getRequirements());
        requirementsArea.setEditable(false);
        requirementsArea.setLineWrap(true);
        requirementsArea.setWrapStyleWord(true);
        requirementsArea.setBackground(getBackground());
        requirementsArea.setBorder(BorderFactory.createEtchedBorder());
        JScrollPane reqScrollPane = new JScrollPane(requirementsArea);
        reqScrollPane.setPreferredSize(new Dimension(400, 80));
        mainPanel.add(reqScrollPane, gbc);
        
        // Applications info
        gbc.gridx = 0; gbc.gridy = 10; gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0; gbc.weighty = 0;
        mainPanel.add(new JLabel("Total Aplikasi:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(String.valueOf(project.getApplications().size())), gbc);
        
        gbc.gridx = 0; gbc.gridy = 11;
        mainPanel.add(new JLabel("Aplikasi Diterima:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(String.valueOf(project.getAcceptedApplicationsCount())), gbc);
        
        // Close Button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Tutup");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setDialogProperties() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
    }
}
