package org.Ferdinand.JavaApp.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.Ferdinand.JavaApp.config.DatabaseConfig;
import org.Ferdinand.JavaApp.model.Application;
import org.Ferdinand.JavaApp.model.Dosen;
import org.Ferdinand.JavaApp.model.Mahasiswa;
import org.Ferdinand.JavaApp.model.Project;
import org.Ferdinand.JavaApp.model.User;

public class DatabaseService {
    private static DatabaseService instance;
    
    private DatabaseService() {}
    
    public static DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }
    
    // User operations
    public boolean insertUser(User user) {
        String sql = "INSERT INTO users (id, name, email, password, salt, user_type) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getId());
            stmt.setString(2, user.getName());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPassword());
            stmt.setString(5, user.getSalt());
            stmt.setString(6, user.getUserType().name());
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                // Insert specific data based on user type
                if (user instanceof Dosen) {
                    return insertDosen((Dosen) user);
                } else if (user instanceof Mahasiswa) {
                    return insertMahasiswa((Mahasiswa) user);
                }
            }
            
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean insertDosen(Dosen dosen) {
        String sql = "INSERT INTO dosen (user_id, nip, fakultas, jurusan) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dosen.getId());
            stmt.setString(2, dosen.getNip());
            stmt.setString(3, dosen.getFakultas());
            stmt.setString(4, dosen.getJurusan());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean insertMahasiswa(Mahasiswa mahasiswa) {
        String sql = "INSERT INTO mahasiswa (user_id, nim, fakultas, jurusan, semester) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, mahasiswa.getId());
            stmt.setString(2, mahasiswa.getNim());
            stmt.setString(3, mahasiswa.getFakultas());
            stmt.setString(4, mahasiswa.getJurusan());
            stmt.setInt(5, mahasiswa.getSemester());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public User getUserByEmail(String email) {
        String sql = "SELECT u.id, u.name, u.email, u.password, u.salt, u.user_type, " +
                    "d.nip, d.fakultas as d_fakultas, d.jurusan as d_jurusan, " +
                    "m.nim, m.fakultas as m_fakultas, m.jurusan as m_jurusan, m.semester " +
                    "FROM users u " +
                    "LEFT JOIN dosen d ON u.id = d.user_id " +
                    "LEFT JOIN mahasiswa m ON u.id = m.user_id " +
                    "WHERE u.email = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String userType = rs.getString("user_type");
                User user = null;
                
                if ("DOSEN".equals(userType)) {
                    user = new Dosen(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("nip"),
                        rs.getString("d_fakultas"),
                        rs.getString("d_jurusan")
                    );
                } else if ("MAHASISWA".equals(userType)) {
                    user = new Mahasiswa(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("nim"),
                        rs.getString("m_fakultas"),
                        rs.getString("m_jurusan"),
                        rs.getInt("semester")
                    );
                }
                
                if (user != null) {
                    user.setSalt(rs.getString("salt"));
                }
                
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public boolean isEmailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    public boolean isNipExists(String nip) {
        String sql = "SELECT COUNT(*) FROM dosen WHERE nip = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nip);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    public boolean isNimExists(String nim) {
        String sql = "SELECT COUNT(*) FROM mahasiswa WHERE nim = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nim);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    public String generateUserId(String userType) {
        String prefix = userType.equals("DOSEN") ? "D" : "M";
        String sql = "SELECT COUNT(*) FROM users WHERE id LIKE ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, prefix + "%");
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt(1);
                return prefix + String.format("%03d", count + 1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return prefix + "001";
    }
    
    // Project operations
    public boolean insertProject(Project project) {
        String sql = "INSERT INTO projects (id, title, description, requirements, deadline, max_participants, dosen_id, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, project.getId());
            stmt.setString(2, project.getTitle());
            stmt.setString(3, project.getDescription());
            stmt.setString(4, project.getRequirements());
            stmt.setDate(5, new java.sql.Date(project.getDeadline().getTime()));
            stmt.setInt(6, project.getMaxParticipants());
            stmt.setString(7, project.getDosen().getId());
            stmt.setString(8, project.getStatus().name());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Update existing project
    public boolean updateProject(Project project) {
        String sql = "UPDATE projects SET title = ?, description = ?, requirements = ?, " +
                    "deadline = ?, max_participants = ?, status = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, project.getTitle());
            stmt.setString(2, project.getDescription());
            stmt.setString(3, project.getRequirements());
            stmt.setDate(4, new java.sql.Date(project.getDeadline().getTime()));
            stmt.setInt(5, project.getMaxParticipants());
            stmt.setString(6, project.getStatus().name());
            stmt.setString(7, project.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Update only project status (for quick status changes)
    public boolean updateProjectStatus(String projectId, Project.ProjectStatus status) {
        String sql = "UPDATE projects SET status = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            stmt.setString(2, projectId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Project> getAllProjects() {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT p.*, u.name as dosen_name, u.email as dosen_email, " +
                    "d.nip, d.fakultas, d.jurusan " +
                    "FROM projects p " +
                    "JOIN users u ON p.dosen_id = u.id " +
                    "JOIN dosen d ON u.id = d.user_id " +
                    "ORDER BY p.created_at DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                // Create Dosen object
                Dosen dosen = new Dosen(
                    rs.getString("dosen_id"),
                    rs.getString("dosen_name"),
                    rs.getString("dosen_email"),
                    "", // password not needed for display
                    rs.getString("nip"),
                    rs.getString("fakultas"),
                    rs.getString("jurusan")
                );
                
                // Create Project object
                Project project = new Project(
                    rs.getString("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("requirements"),
                    rs.getDate("deadline"),
                    rs.getInt("max_participants"),
                    dosen
                );
                
                project.setStatus(Project.ProjectStatus.valueOf(rs.getString("status")));
                projects.add(project);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return projects;
    }
    
    public List<Project> getProjectsByDosen(String dosenId) {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT p.*, u.name as dosen_name, u.email as dosen_email, " +
                    "d.nip, d.fakultas, d.jurusan " +
                    "FROM projects p " +
                    "JOIN users u ON p.dosen_id = u.id " +
                    "JOIN dosen d ON u.id = d.user_id " +
                    "WHERE p.dosen_id = ? " +
                    "ORDER BY p.created_at DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dosenId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                // Create Dosen object
                Dosen dosen = new Dosen(
                    rs.getString("dosen_id"),
                    rs.getString("dosen_name"),
                    rs.getString("dosen_email"),
                    "", // password not needed for display
                    rs.getString("nip"),
                    rs.getString("fakultas"),
                    rs.getString("jurusan")
                );
                
                // Create Project object
                Project project = new Project(
                    rs.getString("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("requirements"),
                    rs.getDate("deadline"),
                    rs.getInt("max_participants"),
                    dosen
                );
                
                project.setStatus(Project.ProjectStatus.valueOf(rs.getString("status")));
                projects.add(project);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return projects;
    }
    
    public String generateProjectId() {
        String sql = "SELECT COUNT(*) FROM projects";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int count = rs.getInt(1);
                return "P" + String.format("%03d", count + 1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return "P001";
    }
    
    // Application operations
    public boolean insertApplication(Application application) {
        String sql = "INSERT INTO applications (id, project_id, mahasiswa_id, motivation, status, notes) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, application.getId());
            stmt.setString(2, application.getProject().getId());
            stmt.setString(3, application.getMahasiswa().getId());
            stmt.setString(4, application.getMotivation());
            stmt.setString(5, application.getStatus().name());
            stmt.setString(6, application.getNotes());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public String generateApplicationId() {
        String sql = "SELECT COUNT(*) FROM applications";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int count = rs.getInt(1);
                return "A" + String.format("%03d", count + 1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return "A001";
    }
    
    // Application queries
    public List<Application> getApplicationsByProject(String projectId) {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT a.id, a.project_id, a.mahasiswa_id, a.motivation, a.status, a.notes, " +
                    "a.application_date, p.title as project_title, p.description as project_description, " +
                    "p.requirements, p.deadline, p.max_participants, p.status as project_status, " +
                    "u_dosen.id as dosen_id, u_dosen.name as dosen_name, u_dosen.email as dosen_email, " +
                    "d.nip, d.fakultas as dosen_fakultas, d.jurusan as dosen_jurusan, " +
                    "u_mhs.id as mhs_id, u_mhs.name as mhs_name, u_mhs.email as mhs_email, " +
                    "m.nim, m.fakultas as mhs_fakultas, m.jurusan as mhs_jurusan, m.semester " +
                    "FROM applications a " +
                    "JOIN projects p ON a.project_id = p.id " +
                    "JOIN users u_dosen ON p.dosen_id = u_dosen.id " +
                    "JOIN dosen d ON u_dosen.id = d.user_id " +
                    "JOIN users u_mhs ON a.mahasiswa_id = u_mhs.id " +
                    "JOIN mahasiswa m ON u_mhs.id = m.user_id " +
                    "WHERE a.project_id = ? " +
                    "ORDER BY a.application_date";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                // Create Dosen object
                Dosen dosen = new Dosen(
                    rs.getString("dosen_id"),
                    rs.getString("dosen_name"),
                    rs.getString("dosen_email"),
                    "", // password not needed for display
                    rs.getString("nip"),
                    rs.getString("dosen_fakultas"),
                    rs.getString("dosen_jurusan")
                );
                
                // Create Project object
                Project project = new Project(
                    rs.getString("project_id"),
                    rs.getString("project_title"),
                    rs.getString("project_description"),
                    rs.getString("requirements"),
                    rs.getDate("deadline"),
                    rs.getInt("max_participants"),
                    dosen
                );
                project.setStatus(Project.ProjectStatus.valueOf(rs.getString("project_status")));
                
                // Create Mahasiswa object
                Mahasiswa mahasiswa = new Mahasiswa(
                    rs.getString("mhs_id"),
                    rs.getString("mhs_name"),
                    rs.getString("mhs_email"),
                    "", // password not needed for display
                    rs.getString("nim"),
                    rs.getString("mhs_fakultas"),
                    rs.getString("mhs_jurusan"),
                    rs.getInt("semester")
                );
                
                // Create Application object
                Application application = new Application(
                    rs.getString("id"),
                    project,
                    mahasiswa,
                    rs.getString("motivation")
                );
                application.setStatus(Application.ApplicationStatus.valueOf(rs.getString("status")));
                application.setNotes(rs.getString("notes"));
                application.setApplicationDate(rs.getTimestamp("application_date"));
                
                applications.add(application);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return applications;
    }
    
    public List<Application> getApplicationsByMahasiswa(String mahasiswaId) {
        List<Application> applications = new ArrayList<>();
        String sql = "SELECT a.id, a.project_id, a.mahasiswa_id, a.motivation, a.status, a.notes, " +
                    "a.application_date, p.title as project_title, p.description as project_description, " +
                    "p.requirements, p.deadline, p.max_participants, p.status as project_status, " +
                    "u_dosen.id as dosen_id, u_dosen.name as dosen_name, u_dosen.email as dosen_email, " +
                    "d.nip, d.fakultas as dosen_fakultas, d.jurusan as dosen_jurusan, " +
                    "u_mhs.id as mhs_id, u_mhs.name as mhs_name, u_mhs.email as mhs_email, " +
                    "m.nim, m.fakultas as mhs_fakultas, m.jurusan as mhs_jurusan, m.semester " +
                    "FROM applications a " +
                    "JOIN projects p ON a.project_id = p.id " +
                    "JOIN users u_dosen ON p.dosen_id = u_dosen.id " +
                    "JOIN dosen d ON u_dosen.id = d.user_id " +
                    "JOIN users u_mhs ON a.mahasiswa_id = u_mhs.id " +
                    "JOIN mahasiswa m ON u_mhs.id = m.user_id " +
                    "WHERE a.mahasiswa_id = ? " +
                    "ORDER BY a.application_date DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, mahasiswaId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                // Create Dosen object
                Dosen dosen = new Dosen(
                    rs.getString("dosen_id"),
                    rs.getString("dosen_name"),
                    rs.getString("dosen_email"),
                    "", // password not needed for display
                    rs.getString("nip"),
                    rs.getString("dosen_fakultas"),
                    rs.getString("dosen_jurusan")
                );
                
                // Create Project object
                Project project = new Project(
                    rs.getString("project_id"),
                    rs.getString("project_title"),
                    rs.getString("project_description"),
                    rs.getString("requirements"),
                    rs.getDate("deadline"),
                    rs.getInt("max_participants"),
                    dosen
                );
                project.setStatus(Project.ProjectStatus.valueOf(rs.getString("project_status")));
                
                // Create Mahasiswa object
                Mahasiswa mahasiswa = new Mahasiswa(
                    rs.getString("mhs_id"),
                    rs.getString("mhs_name"),
                    rs.getString("mhs_email"),
                    "", // password not needed for display
                    rs.getString("nim"),
                    rs.getString("mhs_fakultas"),
                    rs.getString("mhs_jurusan"),
                    rs.getInt("semester")
                );
                
                // Create Application object
                Application application = new Application(
                    rs.getString("id"),
                    project,
                    mahasiswa,
                    rs.getString("motivation")
                );
                application.setStatus(Application.ApplicationStatus.valueOf(rs.getString("status")));
                application.setNotes(rs.getString("notes"));
                application.setApplicationDate(rs.getTimestamp("application_date"));
                
                applications.add(application);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return applications;
    }
    
    public boolean hasAppliedToProject(String mahasiswaId, String projectId) {
        String sql = "SELECT COUNT(*) FROM applications WHERE mahasiswa_id = ? AND project_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, mahasiswaId);
            stmt.setString(2, projectId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    public boolean updateApplicationStatus(String applicationId, Application.ApplicationStatus status, String notes) {
        String sql = "UPDATE applications SET status = ?, notes = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            stmt.setString(2, notes);
            stmt.setString(3, applicationId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public int getAcceptedApplicationsCount(String projectId) {
        String sql = "SELECT COUNT(*) FROM applications WHERE project_id = ? AND status = 'ACCEPTED'";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    // Check if mahasiswa has active project (accepted application in non-completed project)
    public boolean hasActiveProject(String mahasiswaId) {
        String sql = "SELECT COUNT(*) FROM applications a " +
                    "JOIN projects p ON a.project_id = p.id " +
                    "WHERE a.mahasiswa_id = ? AND a.status = 'ACCEPTED' " +
                    "AND p.status IN ('OPEN', 'CLOSED')";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, mahasiswaId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Get active project for mahasiswa
    public Project getActiveProject(String mahasiswaId) {
        String sql = "SELECT p.*, u.name as dosen_name, u.email as dosen_email, " +
                    "d.nip, d.fakultas, d.jurusan " +
                    "FROM applications a " +
                    "JOIN projects p ON a.project_id = p.id " +
                    "JOIN users u ON p.dosen_id = u.id " +
                    "JOIN dosen d ON u.id = d.user_id " +
                    "WHERE a.mahasiswa_id = ? AND a.status = 'ACCEPTED' " +
                    "AND p.status IN ('OPEN', 'CLOSED')";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, mahasiswaId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                // Create Dosen object
                Dosen dosen = new Dosen(
                    rs.getString("dosen_id"),
                    rs.getString("dosen_name"),
                    rs.getString("dosen_email"),
                    "", // password not needed for display
                    rs.getString("nip"),
                    rs.getString("fakultas"),
                    rs.getString("jurusan")
                );
                
                // Create Project object
                Project project = new Project(
                    rs.getString("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("requirements"),
                    rs.getDate("deadline"),
                    rs.getInt("max_participants"),
                    dosen
                );
                
                project.setStatus(Project.ProjectStatus.valueOf(rs.getString("status")));
                return project;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // Update user profile
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET name = ?, password = ?, salt = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getSalt());
            stmt.setString(4, user.getId());
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                // Update specific data based on user type
                if (user instanceof Dosen) {
                    return updateDosen((Dosen) user);
                } else if (user instanceof Mahasiswa) {
                    return updateMahasiswa((Mahasiswa) user);
                }
            }
            
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean updateDosen(Dosen dosen) {
        String sql = "UPDATE dosen SET fakultas = ?, jurusan = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dosen.getFakultas());
            stmt.setString(2, dosen.getJurusan());
            stmt.setString(3, dosen.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean updateMahasiswa(Mahasiswa mahasiswa) {
        String sql = "UPDATE mahasiswa SET fakultas = ?, jurusan = ?, semester = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, mahasiswa.getFakultas());
            stmt.setString(2, mahasiswa.getJurusan());
            stmt.setInt(3, mahasiswa.getSemester());
            stmt.setString(4, mahasiswa.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
