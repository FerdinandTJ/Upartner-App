package org.Ferdinand.JavaApp.service;

import java.util.ArrayList;
import java.util.List;

import org.Ferdinand.JavaApp.model.Application;
import org.Ferdinand.JavaApp.model.ChatRoom;
import org.Ferdinand.JavaApp.model.Dosen;
import org.Ferdinand.JavaApp.model.Mahasiswa;
import org.Ferdinand.JavaApp.model.Project;
import org.Ferdinand.JavaApp.model.User;
import org.Ferdinand.JavaApp.utils.PasswordUtils;

public class CampusService {
    private static CampusService instance;
    private final DatabaseService databaseService;
    private User currentUser;
    
    private CampusService() {
        this.databaseService = DatabaseService.getInstance();
    }
    
    public static CampusService getInstance() {
        if (instance == null) {
            instance = new CampusService();
        }
        return instance;
    }
    
    // Authentication
    public User login(String email, String password) {
        User user = databaseService.getUserByEmail(email);
        if (user != null && PasswordUtils.verifyPassword(password, user.getPassword(), user.getSalt())) {
            currentUser = user;
            return user;
        }
        return null;
    }
    
    public void logout() {
        currentUser = null;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
    
    // Project Management
    public void addProject(Project project) {
        databaseService.insertProject(project);
    }
    
    public List<Project> getAllProjects() {
        return databaseService.getAllProjects();
    }
    
    public List<Project> getProjectsByDosen(Dosen dosen) {
        return databaseService.getProjectsByDosen(dosen.getId());
    }
    
    public List<Project> getAvailableProjects() {
        List<Project> allProjects = databaseService.getAllProjects();
        List<Project> availableProjects = new ArrayList<>();
        
        for (Project project : allProjects) {
            if (project.getStatus() == Project.ProjectStatus.OPEN &&
                databaseService.getAcceptedApplicationsCount(project.getId()) < project.getMaxParticipants()) {
                availableProjects.add(project);
            }
        }
        return availableProjects;
    }
    
    // Application Management
    public void addApplication(Application application) {
        databaseService.insertApplication(application);
        // Note: We don't need to update the project object here as it's in database
    }
    
    public List<Application> getApplicationsByProject(Project project) {
        return databaseService.getApplicationsByProject(project.getId());
    }
    
    public List<Application> getApplicationsByMahasiswa(Mahasiswa mahasiswa) {
        return databaseService.getApplicationsByMahasiswa(mahasiswa.getId());
    }
    
    public boolean hasAppliedToProject(Mahasiswa mahasiswa, Project project) {
        return databaseService.hasAppliedToProject(mahasiswa.getId(), project.getId());
    }
    
    public void updateApplicationStatus(Application application, Application.ApplicationStatus status, String notes) {
        // Update in database
        databaseService.updateApplicationStatus(application.getId(), status, notes);
        
        // Update the object
        application.setStatus(status);
        application.setNotes(notes);
        
        // If student is accepted, add to project chat room
        if (status == Application.ApplicationStatus.ACCEPTED) {
            ChatService chatService = ChatService.getInstance();
            
            // Get or create project chat room
            ChatRoom projectChatRoom = chatService.getProjectChatRoom(application.getProject().getId());
            if (projectChatRoom == null) {
                // Create chat room if it doesn't exist (should be created when project is created)
                Project project = application.getProject();
                if (project != null) {
                    projectChatRoom = chatService.createProjectChatRoom(project.getId(), project.getDosen().getId());
                }
            }
            
            // Add student to chat room
            if (projectChatRoom != null) {
                chatService.addStudentToProjectChat(application.getProject().getId(), application.getMahasiswa().getId());
            }
        }
    }
    
    // Generate IDs
    public String generateProjectId() {
        return databaseService.generateProjectId();
    }
    
    public String generateApplicationId() {
        return databaseService.generateApplicationId();
    }
    
    public String generateUserId(String userType) {
        return databaseService.generateUserId(userType);
    }
    
    // User Registration
    public boolean registerUser(User user) {
        // Check if email already exists
        if (databaseService.isEmailExists(user.getEmail())) {
            return false; // Email already exists
        }
        
        // Check specific ID constraints
        if (user instanceof Dosen) {
            Dosen dosen = (Dosen) user;
            if (databaseService.isNipExists(dosen.getNip())) {
                return false; // NIP already exists
            }
        } else if (user instanceof Mahasiswa) {
            Mahasiswa mahasiswa = (Mahasiswa) user;
            if (databaseService.isNimExists(mahasiswa.getNim())) {
                return false; // NIM already exists
            }
        }
        
        return databaseService.insertUser(user);
    }
    
    public boolean isEmailAvailable(String email) {
        return !databaseService.isEmailExists(email);
    }
    
    public boolean isNipAvailable(String nip) {
        return !databaseService.isNipExists(nip);
    }
    
    public boolean isNimAvailable(String nim) {
        return !databaseService.isNimExists(nim);
    }
    
    public int getAcceptedApplicationsCount(Project project) {
        return databaseService.getAcceptedApplicationsCount(project.getId());
    }
    
    // Check if mahasiswa can apply to new project (no active project)
    public boolean canApplyToProject(Mahasiswa mahasiswa) {
        return !databaseService.hasActiveProject(mahasiswa.getId());
    }
    
    // Get active project for mahasiswa
    public Project getActiveProject(Mahasiswa mahasiswa) {
        return databaseService.getActiveProject(mahasiswa.getId());
    }
    
    // Check if mahasiswa has active project
    public boolean hasActiveProject(Mahasiswa mahasiswa) {
        return databaseService.hasActiveProject(mahasiswa.getId());
    }
    
    // Update project in database
    public boolean updateProject(Project project) {
        return databaseService.updateProject(project);
    }
    
    // Update only project status
    public boolean updateProjectStatus(Project project, Project.ProjectStatus status) {
        boolean success = databaseService.updateProjectStatus(project.getId(), status);
        if (success) {
            project.setStatus(status);
        }
        return success;
    }
    
    // Update user profile
    public boolean updateUserProfile(User user) {
        return databaseService.updateUser(user);
    }
}
