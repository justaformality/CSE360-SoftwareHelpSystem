package com.example;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class InstructorHomepageUI {

    private InstructorHomepageController controller;
    private HelpArticleUIManager uiManager;
    private GroupManagementUIManager groupUIManager;
    private Main mainApp;
    
    // Constructor with Main app (to handle main app actions, like controller setup)
    public InstructorHomepageUI(Main mainApp) {
        this.mainApp = mainApp;
    }

    // Constructor with dependencies
    public InstructorHomepageUI(InstructorHomepageController controller, HelpArticleUIManager uiManager, GroupManagementUIManager groupUIManager) {
        this.controller = controller;
        this.uiManager = uiManager;
        this.groupUIManager = groupUIManager;
    }

    public Scene createHomepageScene() {
        // Ensure all dependencies are initialized
        if (controller == null || uiManager == null || groupUIManager == null) {
            throw new IllegalStateException("Dependencies not properly initialized.");
        }

        // Create labels and buttons for the UI
        Label welcomeLabel = new Label("Welcome, Instructor!");
        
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

        // Buttons for different actions
        // Button searchButton = new Button("Search Help Articles");
        //Button viewButton = new Button("View Help Article");
        //Button createButton = new Button("Create Help Article");
        //Button editButton = new Button("Edit Help Article");
        //Button deleteButton = new Button("Delete Help Article");
        //Button groupButton = new Button("Manage Article Groups");
        Button studentButton = new Button("Manage Students");
        //Button backupButton = new Button("Backup and Restore");
        Button logoutButton = new Button("Logout");

        // Set button actions
        //searchButton.setOnAction(e -> controller.handleSearchArticles());
        //viewButton.setOnAction(e -> controller.handleViewArticle());
        //createButton.setOnAction(e -> uiManager.getHelpArticleController().createArticle());
        //editButton.setOnAction(e -> uiManager.getHelpArticleController().editArticle());
        //deleteButton.setOnAction(e -> uiManager.getHelpArticleController().deleteArticle());
        //groupButton.setOnAction(e -> groupUIManager.openGroupManagement());
        //studentButton.setOnAction(e -> groupUIManager.manageStudents());
        //backupButton.setOnAction(e -> {
          //  controller.handleBackupArticles();
          //  controller.handleRestoreArticles();
        //});
        logoutButton.setOnAction(e -> controller.handleLogout());

        // Layout for the homepage
        GridPane homepageLayout = new GridPane();
        homepageLayout.setPadding(new Insets(10));
        homepageLayout.setVgap(10); // Vertical spacing between rows
        homepageLayout.setHgap(10); // Horizontal spacing between columns

        // Add components to the layout
        homepageLayout.add(welcomeLabel, 0, 0);
        homepageLayout.add(articleManagementButton, 0,1);
        homepageLayout.add(backupArticleButton, 0, 2);
        homepageLayout.add(restoreArticleButton, 0, 3);
        homepageLayout.add(manageGroupsButton, 0, 4);
        homepageLayout.add(studentButton, 0, 5);
        //homepageLayout.add(articleManagementButton, 0, 1);
        //homepageLayout.add(searchButton, 0, 1);
        //homepageLayout.add(viewButton, 0, 2);
        //homepageLayout.add(createButton, 0, 3);
        //homepageLayout.add(editButton, 0, 4);
        //homepageLayout.add(deleteButton, 0, 5);
        //homepageLayout.add(groupButton, 0, 6);
        //homepageLayout.add(studentButton, 0, 7);
        //homepageLayout.add(backupButton, 0, 8);
        homepageLayout.add(logoutButton, 0, 9);

        // Return the scene
        return new Scene(homepageLayout, 400, 400);
    }
}