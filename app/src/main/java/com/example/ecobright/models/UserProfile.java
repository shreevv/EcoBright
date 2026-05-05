package com.example.ecobright.models;

/*
 * This model stores basic user information.
 *
 * Firebase path:
 *
 * users
 *   userId
 *     profile
 *
 * It is created when the user registers.
 */
public class UserProfile {

    private String userId;
    private String name;
    private String email;

    private long createdAt;

    /*
     * Empty constructor required by Firebase.
     */
    public UserProfile() {
    }

    /*
     * Full constructor used during registration.
     */
    public UserProfile(String userId,
                       String name,
                       String email,
                       long createdAt) {

        this.userId = userId;
        this.name = name;
        this.email = email;
        this.createdAt = createdAt;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}