package com.example;

public class UserGroupAccess {
    private int userId;
    private boolean isAdmin;
    private boolean hasBodyAccess;
    private String username;
    private String firstName;
    private String lastName;

    // Constructor
    public UserGroupAccess(int userId, boolean isAdmin, boolean hasBodyAccess, String username, String firstName, String lastName) {
        this.userId = userId;
        this.isAdmin = isAdmin;
        this.hasBodyAccess = hasBodyAccess;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    public boolean hasBodyAccess() {
        return hasBodyAccess;
    }

    public void setBodyAccess(boolean hasBodyAccess) {
        this.hasBodyAccess = hasBodyAccess;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    @Override
    public String toString() {
        return "UserGroupAccess{" +
                "userId=" + userId +
                ", isAdmin=" + isAdmin +
                ", hasBodyAccess=" + hasBodyAccess +
                ", username='" + username + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }
}
