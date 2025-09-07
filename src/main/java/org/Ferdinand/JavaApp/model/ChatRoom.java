package org.Ferdinand.JavaApp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ChatRoom {
    private String id;
    private String name;
    private String description;
    private RoomType roomType;
    private String projectId; // null for public rooms
    private String createdBy;
    private LocalDateTime createdAt;
    private List<ChatMessage> messages;
    private List<String> memberIds;
    
    public enum RoomType {
        PUBLIC, PROJECT, PRIVATE
    }
    
    public ChatRoom(String id, String name, String description, RoomType roomType, String createdBy) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.roomType = roomType;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.messages = new ArrayList<>();
        this.memberIds = new ArrayList<>();
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public RoomType getRoomType() { return roomType; }
    public void setRoomType(RoomType roomType) { this.roomType = roomType; }
    
    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public List<ChatMessage> getMessages() { return messages; }
    public void setMessages(List<ChatMessage> messages) { this.messages = messages; }
    
    public List<String> getMemberIds() { return memberIds; }
    public void setMemberIds(List<String> memberIds) { this.memberIds = memberIds; }
    
    public void addMessage(ChatMessage message) {
        this.messages.add(message);
    }
    
    public void addMember(String userId) {
        if (!memberIds.contains(userId)) {
            memberIds.add(userId);
        }
    }
    
    public void removeMember(String userId) {
        memberIds.remove(userId);
    }
    
    public boolean isMember(String userId) {
        return memberIds.contains(userId);
    }
    
    @Override
    public String toString() {
        return name + " (" + memberIds.size() + " members)";
    }
}
