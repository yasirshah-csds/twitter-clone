package model;

import java.sql.Timestamp;

public class User {

    private int       userId;
    private String    username;
    private String    email;
    private String    password;
    private String    displayName;
    private String    bio;
    private Timestamp createdAt;

    public User() {}

    public User(int userId, String username, String email, String password,
                String displayName, String bio, Timestamp createdAt) {
        this.userId      = userId;
        this.username    = username;
        this.email       = email;
        this.password    = password;
        this.displayName = displayName;
        this.bio         = bio;
        this.createdAt   = createdAt;
    }

    /** Returns the first letter of displayName (or username) for avatar placeholders. */
    public String getInitial() {
        if (displayName != null && !displayName.isEmpty())
            return String.valueOf(displayName.charAt(0)).toUpperCase();
        if (username != null && !username.isEmpty())
            return String.valueOf(username.charAt(0)).toUpperCase();
        return "?";
    }

    // ── Getters & Setters ──────────────────────────────────────────────────

    public int getUserId()                    { return userId; }
    public void setUserId(int userId)         { this.userId = userId; }

    public String getUsername()               { return username; }
    public void setUsername(String username)  { this.username = username; }

    public String getEmail()                  { return email; }
    public void setEmail(String email)        { this.email = email; }

    public String getPassword()               { return password; }
    public void setPassword(String password)  { this.password = password; }

    public String getDisplayName()                        { return displayName; }
    public void setDisplayName(String displayName)        { this.displayName = displayName; }

    public String getBio()                    { return bio; }
    public void setBio(String bio)            { this.bio = bio; }

    public Timestamp getCreatedAt()                       { return createdAt; }
    public void setCreatedAt(Timestamp createdAt)         { this.createdAt = createdAt; }
}
