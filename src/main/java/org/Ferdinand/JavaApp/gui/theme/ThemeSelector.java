package org.Ferdinand.JavaApp.gui.theme;

import org.Ferdinand.JavaApp.ui.theme.ThemeManager;
import org.Ferdinand.JavaApp.ui.components.ModernButton;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ThemeSelector extends JDialog {
    private final ThemeManager themeManager;
    private JComboBox<String> themeComboBox;
    private JPanel previewPanel;
    private ModernButton applyButton;
    private ModernButton cancelButton;
    
    public ThemeSelector(Frame parent) {
        super(parent, "Theme Settings", true);
        this.themeManager = ThemeManager.getInstance();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setDialogProperties();
        updatePreview();
    }
    
    private void initializeComponents() {
        // Theme selection
        themeComboBox = new JComboBox<>(themeManager.getAvailableThemes().toArray(new String[0]));
        themeComboBox.setSelectedItem(themeManager.getCurrentTheme().getName());
        
        // Preview panel
        previewPanel = new JPanel(new BorderLayout());
        previewPanel.setPreferredSize(new Dimension(400, 200));
        previewPanel.setBorder(BorderFactory.createTitledBorder("Preview"));
        
        // Buttons
        applyButton = new ModernButton("Apply");
        cancelButton = new ModernButton("Cancel", ModernButton.ButtonStyle.OUTLINE);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Theme selection
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        mainPanel.add(new JLabel("Select Theme:"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainPanel.add(themeComboBox, gbc);
        
        // Preview
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        mainPanel.add(previewPanel, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(applyButton);
        buttonPanel.add(cancelButton);
        
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        themeComboBox.addActionListener(e -> updatePreview());
        
        applyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyTheme();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    
    private void updatePreview() {
        String selectedTheme = (String) themeComboBox.getSelectedItem();
        if (selectedTheme == null) return;
        
        var theme = themeManager.getTheme(selectedTheme);
        
        previewPanel.removeAll();
        previewPanel.setBackground(theme.getBackgroundColor());
        
        // Create preview components
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(theme.getSurfaceColor());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Header
        JLabel headerLabel = new JLabel("Sample Header");
        headerLabel.setFont(theme.getHeaderFont());
        headerLabel.setForeground(theme.getTextPrimaryColor());
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        contentPanel.add(headerLabel, gbc);
        
        // Text
        JLabel textLabel = new JLabel("Sample body text");
        textLabel.setFont(theme.getBodyFont());
        textLabel.setForeground(theme.getTextSecondaryColor());
        gbc.gridy = 1;
        contentPanel.add(textLabel, gbc);
        
        // Buttons
        JPanel buttonPreviewPanel = new JPanel(new FlowLayout());
        buttonPreviewPanel.setOpaque(false);
        
        JButton primaryBtn = new JButton("Primary");
        primaryBtn.setBackground(theme.getPrimaryColor());
        primaryBtn.setForeground(Color.WHITE);
        primaryBtn.setFont(theme.getButtonFont());
        primaryBtn.setBorderPainted(false);
        
        JButton secondaryBtn = new JButton("Secondary");
        secondaryBtn.setBackground(theme.getSecondaryColor());
        secondaryBtn.setForeground(Color.WHITE);
        secondaryBtn.setFont(theme.getButtonFont());
        secondaryBtn.setBorderPainted(false);
        
        buttonPreviewPanel.add(primaryBtn);
        buttonPreviewPanel.add(secondaryBtn);
        
        gbc.gridy = 2;
        contentPanel.add(buttonPreviewPanel, gbc);
        
        previewPanel.add(contentPanel, BorderLayout.CENTER);
        previewPanel.revalidate();
        previewPanel.repaint();
    }
    
    private void applyTheme() {
        String selectedTheme = (String) themeComboBox.getSelectedItem();
        if (selectedTheme != null) {
            themeManager.setTheme(selectedTheme);
            
            // Update current components
            applyButton.updateTheme();
            cancelButton.updateTheme();
            
            JOptionPane.showMessageDialog(this, 
                "Theme applied! Restart application to see full changes.", 
                "Theme Applied", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void setDialogProperties() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
    }
}
