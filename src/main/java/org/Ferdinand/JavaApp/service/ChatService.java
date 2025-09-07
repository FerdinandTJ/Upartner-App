package org.Ferdinand.JavaApp.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.Ferdinand.JavaApp.config.DatabaseConfig;
import org.Ferdinand.JavaApp.model.ChatMessage;
import org.Ferdinand.JavaApp.model.ChatRoom;

public class ChatService {
    private static ChatService instance;
    
    private ChatService() {}
    
    public static ChatService getInstance() {
        if (instance == null) {
            instance = new ChatService();
        }
        return instance;
    }
    
    // Chat Room Methods - Project-based only
    public List<ChatRoom> getUserProjectChatRooms(String userId) {
        List<ChatRoom> rooms = new ArrayList<>();
        String sql = "SELECT cr.id, cr.name, cr.description, cr.room_type, cr.project_id, cr.created_by, cr.created_at " +
                    "FROM chat_rooms cr " +
                    "JOIN chat_room_members crm ON cr.id = crm.room_id " +
                    "WHERE crm.user_id = ? AND cr.room_type = 'PROJECT' " +
                    "ORDER BY cr.created_at DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ChatRoom room = new ChatRoom(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    ChatRoom.RoomType.valueOf(rs.getString("room_type")),
                    rs.getString("created_by")
                );
                room.setProjectId(rs.getString("project_id"));
                room.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                
                // Load members
                room.setMemberIds(getRoomMembers(room.getId()));
                
                rooms.add(room);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return rooms;
    }
    
    public List<String> getRoomMembers(String roomId) {
        List<String> memberIds = new ArrayList<>();
        String sql = "SELECT user_id FROM chat_room_members WHERE room_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, roomId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                memberIds.add(rs.getString("user_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return memberIds;
    }
    
    public ChatRoom createProjectChatRoom(String projectId, String createdBy) {
        String roomId = "ROOM" + System.currentTimeMillis();
        
        // Get project details
        String projectName = "";
        String getProjectSql = "SELECT title FROM projects WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(getProjectSql)) {
            
            stmt.setString(1, projectId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                projectName = rs.getString("title");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
        
        String sql = "INSERT INTO chat_rooms (id, name, description, room_type, project_id, created_by) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, roomId);
            stmt.setString(2, "Project: " + projectName);
            stmt.setString(3, "Chat room for project collaboration");
            stmt.setString(4, ChatRoom.RoomType.PROJECT.name());
            stmt.setString(5, projectId);
            stmt.setString(6, createdBy);
            
            stmt.executeUpdate();
            
            // Add creator as admin member
            addRoomMember(roomId, createdBy, "ADMIN");
            
            return new ChatRoom(roomId, "Project: " + projectName, "Chat room for project collaboration", ChatRoom.RoomType.PROJECT, createdBy);
            
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public boolean addRoomMember(String roomId, String userId, String role) {
        String sql = "INSERT INTO chat_room_members (room_id, user_id, role) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE role = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, roomId);
            stmt.setString(2, userId);
            stmt.setString(3, role);
            stmt.setString(4, role);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Chat Message Methods
    public List<ChatMessage> getRoomMessages(String roomId, int limit) {
        List<ChatMessage> messages = new ArrayList<>();
        String sql = "SELECT cm.id, cm.room_id, cm.sender_id, u.name as sender_name, " +
                    "cm.message, cm.message_type, cm.file_path, cm.sent_at, " +
                    "cm.edited_at, cm.is_deleted " +
                    "FROM chat_messages cm " +
                    "JOIN users u ON cm.sender_id = u.id " +
                    "WHERE cm.room_id = ? " +
                    "ORDER BY cm.sent_at DESC " +
                    "LIMIT ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, roomId);
            stmt.setInt(2, limit);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ChatMessage message = new ChatMessage(
                    rs.getString("room_id"),
                    rs.getString("sender_id"),
                    rs.getString("sender_name"),
                    rs.getString("message")
                );
                
                message.setId(rs.getLong("id"));
                message.setMessageType(ChatMessage.MessageType.valueOf(rs.getString("message_type")));
                message.setFilePath(rs.getString("file_path"));
                message.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
                
                Timestamp editedTimestamp = rs.getTimestamp("edited_at");
                if (editedTimestamp != null) {
                    message.setEditedAt(editedTimestamp.toLocalDateTime());
                }
                
                message.setDeleted(rs.getBoolean("is_deleted"));
                
                messages.add(0, message); // Insert at beginning to maintain chronological order
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return messages;
    }
    
    public ChatMessage sendMessage(String roomId, String senderId, String senderName, String messageText) {
        String sql = "INSERT INTO chat_messages (room_id, sender_id, message, message_type) " +
                    "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, roomId);
            stmt.setString(2, senderId);
            stmt.setString(3, messageText);
            stmt.setString(4, ChatMessage.MessageType.TEXT.name());
            
            stmt.executeUpdate();
            
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                ChatMessage message = new ChatMessage(roomId, senderId, senderName, messageText);
                message.setId(keys.getLong(1));
                return message;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public boolean editMessage(Long messageId, String newMessage) {
        String sql = "UPDATE chat_messages SET message = ?, edited_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newMessage);
            stmt.setLong(2, messageId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteMessage(Long messageId) {
        String sql = "UPDATE chat_messages SET is_deleted = true, message = 'Pesan ini telah dihapus' WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, messageId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<ChatRoom> getProjectChatRooms() {
        List<ChatRoom> rooms = new ArrayList<>();
        String sql = "SELECT id, name, description, room_type, project_id, created_by, created_at " +
                    "FROM chat_rooms " +
                    "WHERE room_type = 'PROJECT' " +
                    "ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ChatRoom room = new ChatRoom(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    ChatRoom.RoomType.valueOf(rs.getString("room_type")),
                    rs.getString("created_by")
                );
                room.setProjectId(rs.getString("project_id"));
                room.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                room.setMemberIds(getRoomMembers(room.getId()));
                
                rooms.add(room);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return rooms;
    }
    
    public ChatRoom getProjectChatRoom(String projectId) {
        String sql = "SELECT id, name, description, room_type, project_id, created_by, created_at " +
                    "FROM chat_rooms " +
                    "WHERE project_id = ? AND room_type = 'PROJECT'";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                ChatRoom room = new ChatRoom(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    ChatRoom.RoomType.valueOf(rs.getString("room_type")),
                    rs.getString("created_by")
                );
                room.setProjectId(rs.getString("project_id"));
                room.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                room.setMemberIds(getRoomMembers(room.getId()));
                
                return room;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public boolean addStudentToProjectChat(String projectId, String studentId) {
        ChatRoom chatRoom = getProjectChatRoom(projectId);
        if (chatRoom != null) {
            return addRoomMember(chatRoom.getId(), studentId, "MEMBER");
        }
        return false;
    }
}
