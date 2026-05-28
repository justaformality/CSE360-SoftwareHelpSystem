package com.example;

import javafx.scene.control.Alert;

public class InstructorHomepageController {

    private Main mainApp;

    public InstructorHomepageController(Main mainApp) {
        this.mainApp = mainApp;
    }

    // Handle article search
    public void handleSearchArticles() {
        // Implement search logic (e.g., search by group, content level, etc.)
        showAlert("Search", "Search functionality for Help Articles.");
    }

    // Handle view article
    public void handleViewArticle() {
        // Implement view article logic
        showAlert("View Article", "View details of a Help Article.");
    }

    // Handle create article
    public void handleCreateArticle() {
        // Implement create article logic
        showAlert("Create Article", "Create a new Help Article.");
    }

    // Handle edit article
    public void handleEditArticle() {
        // Implement edit article logic
        showAlert("Edit Article", "Edit an existing Help Article.");
    }

    // Handle delete article
    public void handleDeleteArticle() {
        // Implement delete article logic
        showAlert("Delete Article", "Delete an existing Help Article.");
    }

    // Handle manage groups (general and special access groups)
    public void handleManageGroups() {
        // Implement group management logic
        showAlert("Manage Groups", "Manage general and special access article groups.");
    }

    // Handle manage students (adding/removing students)
    public void handleManageStudents() {
        // Implement student management logic
        showAlert("Manage Students", "Add or remove students from groups.");
    }

    // Handle backup and restore
    public void handleBackupRestore() {
        // Implement backup and restore logic
        showAlert("Backup/Restore", "Backup and restore articles and groups.");
    }

    // Log out
    public void handleLogout() {
        // Handle logout logic
        showAlert("Logout", "Logging out...");
        mainApp.showLoginScene(); // Redirect to login screen
    }

    // Helper method to display alerts
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
