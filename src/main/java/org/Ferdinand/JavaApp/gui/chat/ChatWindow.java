package org.Ferdinand.JavaApp.gui.chat;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import org.Ferdinand.JavaApp.model.ChatMessage;
import org.Ferdinand.JavaApp.model.ChatRoom;
import org.Ferdinand.JavaApp.model.Mahasiswa;
import org.Ferdinand.JavaApp.service.CampusService;
import org.Ferdinand.JavaApp.service.ChatService;
import org.Ferdinand.JavaApp.ui.components.ModernButton;
import org.Ferdinand.JavaApp.ui.theme.ThemeManager;

public class ChatWindow extends JFrame {
    private final CampusService campusService;
    private final ChatService chatService;
    private final Mahasiswa currentUser;
    
    private JList<ChatRoom> roomList;
    private DefaultListModel<ChatRoom> roomListModel;
    private JPanel messagePanel;
    private JScrollPane messageScrollPane;
    private JTextField messageField;
    private ModernButton sendButton;
    private ChatRoom currentRoom;
    private Timer refreshTimer;
    
    public ChatWindow() {
        this.campusService = CampusService.getInstance();
        this.chatService = ChatService.getInstance();
        this.currentUser = (Mahasiswa) campusService.getCurrentUser();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setFrameProperties();
        loadChatRooms();
        startAutoRefresh();
    }
    
    private void initializeComponents() {
        // Room list
        roomListModel = new DefaultListModel<>();
        roomList = new JList<>(roomListModel);
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomList.setCellRenderer(new ChatRoomRenderer());
        
        // Message panel
        messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBackground(Color.WHITE);
        
        messageScrollPane = new JScrollPane(messagePanel);
        messageScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        messageScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        messageScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        // Message input
        messageField = new JTextField();
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sendButton = new ModernButton("Kirim");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Left panel - Chat rooms
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(300, 0));
        leftPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.GRAY));
        
        // Header for rooms
        JPanel roomHeaderPanel = new JPanel(new BorderLayout());
        roomHeaderPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        roomHeaderPanel.setBackground(ThemeManager.getInstance().getCurrentTheme().getPrimaryColor());
        
        JLabel roomHeaderLabel = new JLabel("Chat Rooms");
        roomHeaderLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        roomHeaderLabel.setForeground(Color.WHITE);
        roomHeaderPanel.add(roomHeaderLabel, BorderLayout.WEST);
        
        ModernButton joinRoomButton = new ModernButton("+");
        joinRoomButton.setPreferredSize(new Dimension(40, 30));
        joinRoomButton.addActionListener(e -> showJoinRoomDialog());
        roomHeaderPanel.add(joinRoomButton, BorderLayout.EAST);
        
        JScrollPane roomScrollPane = new JScrollPane(roomList);
        roomScrollPane.setBorder(null);
        
        leftPanel.add(roomHeaderPanel, BorderLayout.NORTH);
        leftPanel.add(roomScrollPane, BorderLayout.CENTER);
        
        // Right panel - Chat messages
        JPanel rightPanel = new JPanel(new BorderLayout());
        
        // Chat header
        JPanel chatHeaderPanel = new JPanel(new BorderLayout());
        chatHeaderPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        chatHeaderPanel.setBackground(ThemeManager.getInstance().getCurrentTheme().getSurfaceColor());
        chatHeaderPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        
        JLabel chatTitleLabel = new JLabel("Pilih room untuk mulai chat");
        chatTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        chatHeaderPanel.add(chatTitleLabel, BorderLayout.WEST);
        
        // Message input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        inputPanel.setBackground(Color.WHITE);
        
        messageField.setPreferredSize(new Dimension(0, 35));
        sendButton.setPreferredSize(new Dimension(80, 35));
        
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(Box.createHorizontalStrut(10), BorderLayout.AFTER_LINE_ENDS);
        inputPanel.add(sendButton, BorderLayout.EAST);
        
        rightPanel.add(chatHeaderPanel, BorderLayout.NORTH);
        rightPanel.add(messageScrollPane, BorderLayout.CENTER);
        rightPanel.add(inputPanel, BorderLayout.SOUTH);
        
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        // Room selection
        roomList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                ChatRoom selected = roomList.getSelectedValue();
                if (selected != null) {
                    selectRoom(selected);
                }
            }
        });
        
        // Send message
        sendButton.addActionListener(e -> sendMessage());
        
        messageField.addActionListener(e -> sendMessage());
        
        // Window closing
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                stopAutoRefresh();
                dispose();
            }
        });
    }
    
    private void loadChatRooms() {
        SwingUtilities.invokeLater(() -> {
            roomListModel.clear();
            List<ChatRoom> rooms = chatService.getUserProjectChatRooms(currentUser.getId());
            for (ChatRoom room : rooms) {
                roomListModel.addElement(room);
            }
        });
    }
    
    private void selectRoom(ChatRoom room) {
        this.currentRoom = room;
        
        // Update chat header
        Component[] components = ((JPanel) ((BorderLayout) getContentPane().getLayout()).getLayoutComponent(BorderLayout.CENTER))
                .getComponent(0).getParent().getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                for (Component subComp : panel.getComponents()) {
                    if (subComp instanceof JLabel) {
                        ((JLabel) subComp).setText(room.getName() + " (" + room.getMemberIds().size() + " members)");
                        break;
                    }
                }
                break;
            }
        }
        
        loadMessages();
    }
    
    private void loadMessages() {
        if (currentRoom == null) return;
        
        SwingUtilities.invokeLater(() -> {
            messagePanel.removeAll();
            
            List<ChatMessage> messages = chatService.getRoomMessages(currentRoom.getId(), 50);
            
            for (ChatMessage message : messages) {
                messagePanel.add(createMessageComponent(message));
                messagePanel.add(Box.createVerticalStrut(5));
            }
            
            messagePanel.revalidate();
            messagePanel.repaint();
            
            // Scroll to bottom
            SwingUtilities.invokeLater(() -> {
                JScrollBar vertical = messageScrollPane.getVerticalScrollBar();
                vertical.setValue(vertical.getMaximum());
            });
        });
    }
    
    private JPanel createMessageComponent(ChatMessage message) {
        JPanel messageComp = new JPanel(new BorderLayout());
        messageComp.setBorder(new EmptyBorder(8, 12, 8, 12));
        
        boolean isOwnMessage = message.getSenderId().equals(currentUser.getId());
        
        // Message bubble
        JPanel bubble = new JPanel(new BorderLayout());
        bubble.setBorder(new EmptyBorder(8, 12, 8, 12));
        bubble.setOpaque(true);
        
        if (isOwnMessage) {
            bubble.setBackground(ThemeManager.getInstance().getCurrentTheme().getPrimaryColor());
            messageComp.add(bubble, BorderLayout.EAST);
        } else {
            bubble.setBackground(ThemeManager.getInstance().getCurrentTheme().getSurfaceColor());
            messageComp.add(bubble, BorderLayout.WEST);
        }
        
        // Message content
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        
        // Sender name (only for others' messages)
        if (!isOwnMessage) {
            JLabel senderLabel = new JLabel(message.getSenderName());
            senderLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            senderLabel.setForeground(ThemeManager.getInstance().getCurrentTheme().getTextSecondaryColor());
            contentPanel.add(senderLabel, BorderLayout.NORTH);
        }
        
        // Message text
        JTextArea messageText = new JTextArea(message.getMessage());
        messageText.setWrapStyleWord(true);
        messageText.setLineWrap(true);
        messageText.setOpaque(false);
        messageText.setEditable(false);
        messageText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageText.setForeground(isOwnMessage ? Color.WHITE : ThemeManager.getInstance().getCurrentTheme().getTextPrimaryColor());
        contentPanel.add(messageText, BorderLayout.CENTER);
        
        // Time stamp
        JLabel timeLabel = new JLabel(message.getSentAt().format(DateTimeFormatter.ofPattern("HH:mm")));
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeLabel.setForeground(isOwnMessage ? new Color(255, 255, 255, 180) : ThemeManager.getInstance().getCurrentTheme().getTextSecondaryColor());
        contentPanel.add(timeLabel, BorderLayout.SOUTH);
        
        bubble.add(contentPanel, BorderLayout.CENTER);
        
        return messageComp;
    }
    
    private void sendMessage() {
        if (currentRoom == null) {
            JOptionPane.showMessageDialog(this, "Pilih room terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String messageText = messageField.getText().trim();
        if (messageText.isEmpty()) {
            return;
        }
        
        ChatMessage sentMessage = chatService.sendMessage(
            currentRoom.getId(),
            currentUser.getId(),
            currentUser.getName(),
            messageText
        );
        
        if (sentMessage != null) {
            messageField.setText("");
            loadMessages(); // Refresh messages
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengirim pesan!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showJoinRoomDialog() {
        List<ChatRoom> projectRooms = chatService.getProjectChatRooms();
        List<ChatRoom> availableRooms = new ArrayList<>();
        
        // Filter rooms that user hasn't joined
        for (ChatRoom room : projectRooms) {
            if (!room.isMember(currentUser.getId())) {
                availableRooms.add(room);
            }
        }
        
        if (availableRooms.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada room yang bisa diikuti!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        ChatRoom selectedRoom = (ChatRoom) JOptionPane.showInputDialog(
            this,
            "Pilih room yang ingin diikuti:",
            "Join Room",
            JOptionPane.QUESTION_MESSAGE,
            null,
            availableRooms.toArray(),
            availableRooms.get(0)
        );
        
        if (selectedRoom != null) {
            boolean success = chatService.addRoomMember(selectedRoom.getId(), currentUser.getId(), "MEMBER");
            if (success) {
                loadChatRooms();
                JOptionPane.showMessageDialog(this, "Berhasil bergabung ke room!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Gagal bergabung ke room!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void startAutoRefresh() {
        refreshTimer = new Timer(5000, e -> {
            if (currentRoom != null) {
                loadMessages();
            }
        });
        refreshTimer.start();
    }
    
    private void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }
    
    private void setFrameProperties() {
        setTitle("Chat - " + currentUser.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
    }
    
    // Custom renderer for chat room list
    private static class ChatRoomRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof ChatRoom) {
                ChatRoom room = (ChatRoom) value;
                setText(room.getName());
                
                // Add room type indicator
                String typeText = "";
                switch (room.getRoomType()) {
                    case PUBLIC:
                        typeText = "🌐 ";
                        break;
                    case PROJECT:
                        typeText = "📁 ";
                        break;
                    case PRIVATE:
                        typeText = "🔒 ";
                        break;
                }
                setText(typeText + room.getName());
                
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                setBorder(new EmptyBorder(8, 12, 8, 12));
            }
            
            return this;
        }
    }
}
