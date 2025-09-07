-- ============================================
-- Campus Project Management Database Schema
-- ============================================

-- Create database
CREATE DATABASE IF NOT EXISTS campus_project_db;
USE campus_project_db;

-- ============================================
-- 1. USERS TABLE (Base table for all users)
-- ============================================
CREATE TABLE users (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    salt VARCHAR(255) NOT NULL,
    user_type ENUM('DOSEN', 'MAHASISWA') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ============================================
-- 2. DOSEN TABLE (Professor/Faculty details)
-- ============================================
CREATE TABLE dosen (
    user_id VARCHAR(50) PRIMARY KEY,
    nip VARCHAR(20) UNIQUE NOT NULL,
    fakultas VARCHAR(100) NOT NULL,
    jurusan VARCHAR(100) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================
-- 3. MAHASISWA TABLE (Student details)
-- ============================================
CREATE TABLE mahasiswa (
    user_id VARCHAR(50) PRIMARY KEY,
    nim VARCHAR(20) UNIQUE NOT NULL,
    fakultas VARCHAR(100) NOT NULL,
    jurusan VARCHAR(100) NOT NULL,
    semester INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================
-- 4. PROJECTS TABLE (Project listings)
-- ============================================
CREATE TABLE projects (
    id VARCHAR(50) PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    requirements TEXT,
    deadline DATE NOT NULL,
    max_participants INT NOT NULL DEFAULT 5,
    dosen_id VARCHAR(50) NOT NULL,
    status ENUM('OPEN', 'CLOSED', 'COMPLETED') DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (dosen_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_dosen_id (dosen_id),
    INDEX idx_status (status),
    INDEX idx_deadline (deadline)
);

-- ============================================
-- 5. APPLICATIONS TABLE (Student applications)
-- ============================================
CREATE TABLE applications (
    id VARCHAR(50) PRIMARY KEY,
    project_id VARCHAR(50) NOT NULL,
    mahasiswa_id VARCHAR(50) NOT NULL,
    motivation TEXT NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED') DEFAULT 'PENDING',
    notes TEXT,
    application_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (mahasiswa_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_application (project_id, mahasiswa_id),
    INDEX idx_project_id (project_id),
    INDEX idx_mahasiswa_id (mahasiswa_id),
    INDEX idx_status (status)
);

-- ============================================
-- 6. CHAT_ROOMS TABLE (Project chat rooms)
-- ============================================
CREATE TABLE chat_rooms (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    room_type ENUM('PROJECT', 'PUBLIC') NOT NULL DEFAULT 'PROJECT',
    project_id VARCHAR(50) NULL,
    created_by VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_project_id (project_id),
    INDEX idx_room_type (room_type),
    INDEX idx_created_by (created_by)
);

-- ============================================
-- 7. CHAT_ROOM_MEMBERS TABLE (Room membership)
-- ============================================
CREATE TABLE chat_room_members (
    room_id VARCHAR(50) NOT NULL,
    user_id VARCHAR(50) NOT NULL,
    role ENUM('ADMIN', 'MEMBER') DEFAULT 'MEMBER',
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (room_id, user_id),
    FOREIGN KEY (room_id) REFERENCES chat_rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_role (role)
);

-- ============================================
-- 8. CHAT_MESSAGES TABLE (Chat messages)
-- ============================================
CREATE TABLE chat_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id VARCHAR(50) NOT NULL,
    sender_id VARCHAR(50) NOT NULL,
    message TEXT NOT NULL,
    message_type ENUM('TEXT', 'FILE', 'IMAGE') DEFAULT 'TEXT',
    file_path VARCHAR(500) NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    edited_at TIMESTAMP NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (room_id) REFERENCES chat_rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_room_id (room_id),
    INDEX idx_sender_id (sender_id),
    INDEX idx_sent_at (sent_at),
    INDEX idx_message_type (message_type)
);

-- ============================================
-- INDEXES FOR PERFORMANCE
-- ============================================

-- Additional indexes for better query performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_type ON users(user_type);
CREATE INDEX idx_dosen_nip ON dosen(nip);
CREATE INDEX idx_mahasiswa_nim ON mahasiswa(nim);
CREATE INDEX idx_projects_created_at ON projects(created_at);
CREATE INDEX idx_applications_date ON applications(application_date);
CREATE INDEX idx_chat_messages_sent_at ON chat_messages(sent_at);

-- ============================================
-- VIEWS FOR EASIER QUERIES
-- ============================================

-- View for complete user information
CREATE VIEW view_users_complete AS
SELECT 
    u.id,
    u.name,
    u.email,
    u.user_type,
    u.created_at,
    CASE 
        WHEN u.user_type = 'DOSEN' THEN d.nip
        WHEN u.user_type = 'MAHASISWA' THEN m.nim
    END as identifier,
    CASE 
        WHEN u.user_type = 'DOSEN' THEN d.fakultas
        WHEN u.user_type = 'MAHASISWA' THEN m.fakultas
    END as fakultas,
    CASE 
        WHEN u.user_type = 'DOSEN' THEN d.jurusan
        WHEN u.user_type = 'MAHASISWA' THEN m.jurusan
    END as jurusan,
    m.semester
FROM users u
LEFT JOIN dosen d ON u.id = d.user_id AND u.user_type = 'DOSEN'
LEFT JOIN mahasiswa m ON u.id = m.user_id AND u.user_type = 'MAHASISWA';

-- View for projects with dosen information
CREATE VIEW view_projects_with_dosen AS
SELECT 
    p.*,
    u.name as dosen_name,
    u.email as dosen_email,
    d.nip as dosen_nip,
    d.fakultas as dosen_fakultas,
    d.jurusan as dosen_jurusan
FROM projects p
JOIN users u ON p.dosen_id = u.id
JOIN dosen d ON u.id = d.user_id;

-- View for applications with complete information
CREATE VIEW view_applications_complete AS
SELECT 
    a.*,
    p.title as project_title,
    p.description as project_description,
    p.deadline as project_deadline,
    p.max_participants as project_max_participants,
    ud.name as dosen_name,
    ud.email as dosen_email,
    d.nip as dosen_nip,
    d.fakultas as dosen_fakultas,
    d.jurusan as dosen_jurusan,
    um.name as mahasiswa_name,
    um.email as mahasiswa_email,
    m.nim as mahasiswa_nim,
    m.fakultas as mahasiswa_fakultas,
    m.jurusan as mahasiswa_jurusan,
    m.semester as mahasiswa_semester
FROM applications a
JOIN projects p ON a.project_id = p.id
JOIN users ud ON p.dosen_id = ud.id
JOIN dosen d ON ud.id = d.user_id
JOIN users um ON a.mahasiswa_id = um.id
JOIN mahasiswa m ON um.id = m.user_id;

-- ============================================
-- TRIGGERS FOR DATA CONSISTENCY
-- ============================================

-- Trigger to prevent multiple active project applications per student
DELIMITER $$
CREATE TRIGGER before_application_insert 
BEFORE INSERT ON applications
FOR EACH ROW
BEGIN
    DECLARE active_applications INT DEFAULT 0;
    
    -- Check if student already has an accepted application in an active project
    SELECT COUNT(*) INTO active_applications
    FROM applications a
    JOIN projects p ON a.project_id = p.id
    WHERE a.mahasiswa_id = NEW.mahasiswa_id 
    AND a.status = 'ACCEPTED' 
    AND p.status IN ('OPEN', 'CLOSED'); -- Only COMPLETED projects allow new applications
    
    -- If student already has active project, prevent new application
    IF active_applications > 0 THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'Mahasiswa sudah bergabung dalam project aktif. Selesaikan project sebelumnya untuk apply project baru.';
    END IF;
END$$
DELIMITER ;

-- Trigger to ensure only project members can join project chat rooms
DELIMITER $$
CREATE TRIGGER before_chat_room_member_insert 
BEFORE INSERT ON chat_room_members
FOR EACH ROW
BEGIN
    DECLARE room_project_id VARCHAR(50);
    DECLARE user_has_access BOOLEAN DEFAULT FALSE;
    
    -- Get the project_id for this chat room
    SELECT project_id INTO room_project_id 
    FROM chat_rooms 
    WHERE id = NEW.room_id AND room_type = 'PROJECT';
    
    -- If it's a project room, check if user has access
    IF room_project_id IS NOT NULL THEN
        -- Check if user is the project creator (dosen)
        SELECT COUNT(*) > 0 INTO user_has_access
        FROM projects 
        WHERE id = room_project_id AND dosen_id = NEW.user_id;
        
        -- If not dosen, check if user has accepted application
        IF NOT user_has_access THEN
            SELECT COUNT(*) > 0 INTO user_has_access
            FROM applications 
            WHERE project_id = room_project_id 
            AND mahasiswa_id = NEW.user_id 
            AND status = 'ACCEPTED';
        END IF;
        
        -- If user doesn't have access, prevent insert
        IF NOT user_has_access THEN
            SIGNAL SQLSTATE '45000' 
            SET MESSAGE_TEXT = 'User does not have access to this project chat room';
        END IF;
    END IF;
END$$
DELIMITER ;

-- ============================================
-- SAMPLE CONSTRAINTS AND VALIDATION
-- ============================================

-- Ensure max_participants is positive
ALTER TABLE projects ADD CONSTRAINT chk_max_participants CHECK (max_participants > 0);

-- Ensure semester is valid (1-14 for typical Indonesian university system)
ALTER TABLE mahasiswa ADD CONSTRAINT chk_semester CHECK (semester >= 1 AND semester <= 14);

-- Ensure deadline is in the future for new projects
-- Note: This is just an example, might need adjustment based on business rules

-- ============================================
-- END OF SCHEMA
-- ============================================

-- Display table creation summary
SELECT 'Database schema created successfully!' as status;
