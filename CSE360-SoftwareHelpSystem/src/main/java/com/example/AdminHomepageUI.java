package com.example;



import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class AdminHomepageUI {

    private AdminHomepageController controller;
    private HelpArticleUIManager uiManager;
    private GroupManagementUIManager groupUIManager;
    private Main mainApp;

    // Constructor with Main app (to handle main app actions, like controller setup)
    public AdminHomepageUI(Main mainApp) {
        this.mainApp = mainApp;
    }

    // Constructor to inject dependencies directly
    public AdminHomepageUI(AdminHomepageController controller, HelpArticleUIManager uiManager, GroupManagementUIManager groupUIManager) {
        this.controller = controller;
        this.uiManager = uiManager;
        this.groupUIManager = groupUIManager;
    }

    // Create the Homepage UI scene
    public Scene createHomepageScene() {
        // Ensure all dependencies are initialized
        if (controller == null || uiManager == null || groupUIManager == null) {
            throw new IllegalStateException("Dependencies not properly initialized.");
        }

        Label welcomeLabel = new Label("Welcome, Admin!");

        // Button to invite a user
        Button inviteUserButton = new Button("Invite User");
        inviteUserButton.setOnAction(e -> controller.handleInviteUser());

        // Button to list users
        Button listUsersButton = new Button("List Users");
        listUsersButton.setOnAction(e -> controller.handleListUsers());

        // Button to manage articles
        Button articleManagementButton = new Button("Article Management");
        articleManagementButton.setOnAction(e -> uiManager.openArticleManagement());

        // Button to backup articles
        Button backupArticleButton = new Button("Backup Articles");
        backupArticleButton.setOnAction(e -> uiManager.getHelpArticleController().backupArticles());

        // Button to restore articles
        Button restoreArticleButton = new Button("Restore Articles");
        restoreArticleButton.setOnAction(e -> uiManager.getHelpArticleController().restoreArticles());

        // Button to manage groups
        Button manageGroupsButton = new Button("Manage Groups");
        manageGroupsButton.setOnAction(e -> groupUIManager.openGroupManagement());

        // Button to log out
        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(e -> controller.handleLogout());

        // Layout for the homepage
        GridPane homepageLayout = new GridPane();
        homepageLayout.setPadding(new Insets(10));
        homepageLayout.setVgap(10);
        homepageLayout.setHgap(10);

        homepageLayout.add(welcomeLabel, 0, 0);
        homepageLayout.add(inviteUserButton, 0, 1);
        homepageLayout.add(listUsersButton, 0, 2);
        homepageLayout.add(articleManagementButton, 0, 3);
        homepageLayout.add(backupArticleButton, 0, 4);
        homepageLayout.add(restoreArticleButton, 0, 5);
        homepageLayout.add(manageGroupsButton, 0, 6);
        homepageLayout.add(logoutButton, 0, 7);

        // Return the scene for display
        return new Scene(homepageLayout, 400, 300);
    }
}