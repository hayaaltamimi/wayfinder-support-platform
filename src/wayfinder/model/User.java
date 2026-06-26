package wayfinder.model;

import java.util.Date;

public class User {
    private String userId;
    private String username;
    private String email;
    private String passwordHash;
    private String name;
    private String location;
    private Date createdAt;
    private boolean isAdmin;
    private boolean isActive;

    public User(String userId, String username, String email, String passwordHash,
                String name, String location, boolean isAdmin) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
        this.location = location;
        this.isAdmin = isAdmin;
        this.createdAt = new Date();
        this.isActive = true;
    }

    // Getters and setters
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public Date getCreatedAt() { return createdAt; }
    public boolean isAdmin() { return isAdmin; }
    public boolean isActive() { return isActive; }

    public void setName(String name) { this.name = name; }
    public void setLocation(String location) { this.location = location; }
    public void setEmail(String email) { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setActive(boolean active) { isActive = active; }

    @Override
    public String toString() { return name + " (" + username + ")"; }
}
