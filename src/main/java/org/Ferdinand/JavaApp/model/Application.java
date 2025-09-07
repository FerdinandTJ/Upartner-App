package org.Ferdinand.JavaApp.model;

import java.util.Date;

public class Application {
    private String id;
    private Project project;
    private Mahasiswa mahasiswa;
    private String motivation;
    private Date applicationDate;
    private ApplicationStatus status;
    private String notes; // Notes from dosen
    
    public enum ApplicationStatus {
        PENDING, ACCEPTED, REJECTED
    }
    
    public Application(String id, Project project, Mahasiswa mahasiswa, String motivation) {
        this.id = id;
        this.project = project;
        this.mahasiswa = mahasiswa;
        this.motivation = motivation;
        this.applicationDate = new Date();
        this.status = ApplicationStatus.PENDING;
        this.notes = "";
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    
    public Mahasiswa getMahasiswa() { return mahasiswa; }
    public void setMahasiswa(Mahasiswa mahasiswa) { this.mahasiswa = mahasiswa; }
    
    public String getMotivation() { return motivation; }
    public void setMotivation(String motivation) { this.motivation = motivation; }
    
    public Date getApplicationDate() { return applicationDate; }
    public void setApplicationDate(Date applicationDate) { this.applicationDate = applicationDate; }
    
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    @Override
    public String toString() {
        return mahasiswa.getName() + " - " + project.getTitle() + " (" + status + ")";
    }
}
