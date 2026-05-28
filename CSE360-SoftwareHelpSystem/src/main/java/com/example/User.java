package com.example;
public class User {
    private int id; // Add the id field
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String role;
    private boolean accountSetupComplete;

    // Constructor to include the id field
    public User(int id, String username, String firstName, String lastName) {
        this.id = id;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
    }
    
    public User(String username, String firstName, String lastName, String email, String role, boolean accountSetupComplete) {
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.accountSetupComplete = accountSetupComplete;
    }

    // Getters
    public int getId() { return id; } // Getter for id
    public String getUsername() { return username; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public boolean isAccountSetupComplete() { return accountSetupComplete; }

    // Setters if needed
    public void setRole(String role) { this.role = role; }

    // Admin role check
    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(role);
    }

    public boolean isInstructor() {
        return "Instructor".equalsIgnoreCase(role);
    }

    public boolean isStudent() {
        return "Student".equalsIgnoreCase(role);
    }
}