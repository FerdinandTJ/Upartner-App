package org.Ferdinand.JavaApp.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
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

import org.Ferdinand.JavaApp.model.Application;

public class ApplicationDetailDialog extends JDialog {
    private final Application application;
    
    public ApplicationDetailDialog(Frame parent, Application application) {
        super(parent, "Detail Aplikasi", true);
        this.application = application;
        
        initializeComponents();
        setDialogProperties();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Application ID
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("ID Aplikasi:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(application.getId()), gbc);
        
        // Project Title
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Project:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(application.getProject().getTitle()), gbc);
        
        // Student Name
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Nama Mahasiswa:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(application.getMahasiswa().getName()), gbc);
        
        // Student NIM
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("NIM:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(application.getMahasiswa().getNim()), gbc);
        
        // Student Faculty
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Fakultas:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(application.getMahasiswa().getFakultas()), gbc);
        
        // Student Department
        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Jurusan:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(application.getMahasiswa().getJurusan()), gbc);
        
        // Student Semester
        gbc.gridx = 0; gbc.gridy = 6;
        mainPanel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(String.valueOf(application.getMahasiswa().getSemester())), gbc);
        
        // Application Date
        gbc.gridx = 0; gbc.gridy = 7;
        mainPanel.add(new JLabel("Tanggal Apply:"), gbc);
        gbc.gridx = 1;
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        mainPanel.add(new JLabel(dateFormat.format(application.getApplicationDate())), gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 8;
        mainPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        JLabel statusLabel = new JLabel(application.getStatus().toString());
        if (application.getStatus() == Application.ApplicationStatus.ACCEPTED) {
            statusLabel.setForeground(Color.GREEN);
        } else if (application.getStatus() == Application.ApplicationStatus.REJECTED) {
            statusLabel.setForeground(Color.RED);
        } else {
            statusLabel.setForeground(Color.ORANGE);
        }
        mainPanel.add(statusLabel, gbc);
        
        // Motivation
        gbc.gridx = 0; gbc.gridy = 9; gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(new JLabel("Motivasi:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        JTextArea motivationArea = new JTextArea(application.getMotivation());
        motivationArea.setEditable(false);
        motivationArea.setLineWrap(true);
        motivationArea.setWrapStyleWord(true);
        motivationArea.setBackground(getBackground());
        JScrollPane motivationScrollPane = new JScrollPane(motivationArea);
        motivationScrollPane.setPreferredSize(new Dimension(300, 100));
        mainPanel.add(motivationScrollPane, gbc);
        
        // Notes (if any)
        if (application.getNotes() != null && !application.getNotes().trim().isEmpty()) {
            gbc.gridx = 0; gbc.gridy = 10; gbc.anchor = GridBagConstraints.NORTHWEST;
            gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0; gbc.weighty = 0;
            mainPanel.add(new JLabel("Catatan:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
            JTextArea notesArea = new JTextArea(application.getNotes());
            notesArea.setEditable(false);
            notesArea.setLineWrap(true);
            notesArea.setWrapStyleWord(true);
            notesArea.setBackground(getBackground());
            JScrollPane notesScrollPane = new JScrollPane(notesArea);
            notesScrollPane.setPreferredSize(new Dimension(300, 60));
            mainPanel.add(notesScrollPane, gbc);
        }
        
        // Close Button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Tutup");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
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
