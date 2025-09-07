package org.Ferdinand.JavaApp.model;

public abstract class User {
    protected String id;
    protected String name;
    protected String email;
    protected String password;
    protected String salt;
    protected UserType userType;
    
    public enum UserType {
        DOSEN, MAHASISWA
    }
    
    public User(String id, String name, String email, String password, UserType userType) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.salt = "";
        this.userType = userType;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }
    
    public UserType getUserType() { return userType; }
    public void setUserType(UserType userType) { this.userType = userType; }
    
    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
