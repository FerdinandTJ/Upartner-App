package org.Ferdinand.JavaApp.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Project {
    private String id;
    private String title;
    private String description;
    private String requirements;
    private Date deadline;
    private int maxParticipants;
    private Dosen dosen;
    private List<Application> applications;
    private ProjectStatus status;
    
    public enum ProjectStatus {
        OPEN, CLOSED, COMPLETED
    }
    
    public Project(String id, String title, String description, String requirements, 
                  Date deadline, int maxParticipants, Dosen dosen) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.requirements = requirements;
        this.deadline = deadline;
        this.maxParticipants = maxParticipants;
        this.dosen = dosen;
        this.applications = new ArrayList<>();
        this.status = ProjectStatus.OPEN;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
    
    public Date getDeadline() { return deadline; }
    public void setDeadline(Date deadline) { this.deadline = deadline; }
    
    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }
    
    public Dosen getDosen() { return dosen; }
    public void setDosen(Dosen dosen) { this.dosen = dosen; }
    
    public List<Application> getApplications() { return applications; }
    public void setApplications(List<Application> applications) { this.applications = applications; }
    
    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
    
    public void addApplication(Application application) {
        this.applications.add(application);
    }
    
    public int getAcceptedApplicationsCount() {
        return (int) applications.stream()
                .filter(app -> app.getStatus() == Application.ApplicationStatus.ACCEPTED)
                .count();
    }
    
    @Override
    public String toString() {
        return title + " - " + dosen.getName();
    }
}
