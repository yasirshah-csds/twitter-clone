package model;

import java.sql.Timestamp;

public class Tweets {

    private int       tweetId;
    private int       userId;
    private String    content;
    private String    imagePath;
    private int       likeCount;
    private Timestamp createdAt;

    // Joined from the users table — populated by DAO queries
    private String username;
    private String displayName;

    public Tweets() {}

    /** Returns the first letter of displayName for avatar placeholders. */
    public String getInitial() {
        if (displayName != null && !displayName.isEmpty())
            return String.valueOf(displayName.charAt(0)).toUpperCase();
        if (username != null && !username.isEmpty())
            return String.valueOf(username.charAt(0)).toUpperCase();
        return "?";
    }

    // ── Getters & Setters ──────────────────────────────────────────────────

    public int getTweetId()                   { return tweetId; }
    public void setTweetId(int tweetId)       { this.tweetId = tweetId; }

    public int getUserId()                    { return userId; }
    public void setUserId(int userId)         { this.userId = userId; }

    public String getContent()                { return content; }
    public void setContent(String content)    { this.content = content; }

    public String getImagePath()                        { return imagePath; }
    public void setImagePath(String imagePath)          { this.imagePath = imagePath; }

    public int getLikeCount()                 { return likeCount; }
    public void setLikeCount(int likeCount)   { this.likeCount = likeCount; }

    public Timestamp getCreatedAt()                     { return createdAt; }
    public void setCreatedAt(Timestamp createdAt)       { this.createdAt = createdAt; }

    public String getUsername()               { return username; }
    public void setUsername(String username)  { this.username = username; }

    public String getDisplayName()                        { return displayName; }
    public void setDisplayName(String displayName)        { this.displayName = displayName; }
}
