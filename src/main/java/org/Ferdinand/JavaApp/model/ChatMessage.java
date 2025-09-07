package org.Ferdinand.JavaApp.model;

import java.time.LocalDateTime;

public class ChatMessage {
    private Long id;
    private String roomId;
    private String senderId;
    private String senderName; // Cached for display
    private String message;
    private MessageType messageType;
    private String filePath; // For file/image messages
    private LocalDateTime sentAt;
    private LocalDateTime editedAt;
    private boolean isDeleted;
    
    public enum MessageType {
        TEXT, FILE, IMAGE
    }
    
    public ChatMessage(String roomId, String senderId, String senderName, String message) {
        this.roomId = roomId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.message = message;
        this.messageType = MessageType.TEXT;
        this.sentAt = LocalDateTime.now();
        this.isDeleted = false;
    }
    
    public ChatMessage(String roomId, String senderId, String senderName, String message, MessageType messageType, String filePath) {
        this.roomId = roomId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.message = message;
        this.messageType = messageType;
        this.filePath = filePath;
        this.sentAt = LocalDateTime.now();
        this.isDeleted = false;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public MessageType getMessageType() { return messageType; }
    public void setMessageType(MessageType messageType) { this.messageType = messageType; }
    
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    
    public LocalDateTime getEditedAt() { return editedAt; }
    public void setEditedAt(LocalDateTime editedAt) { this.editedAt = editedAt; }
    
    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
    
    public boolean isEdited() {
        return editedAt != null;
    }
    
    public void edit(String newMessage) {
        this.message = newMessage;
        this.editedAt = LocalDateTime.now();
    }
    
    public void delete() {
        this.isDeleted = true;
        this.message = "Pesan ini telah dihapus";
    }
    
    @Override
    public String toString() {
        if (isDeleted) {
            return "[Deleted Message]";
        }
        return senderName + ": " + message;
    }
}
