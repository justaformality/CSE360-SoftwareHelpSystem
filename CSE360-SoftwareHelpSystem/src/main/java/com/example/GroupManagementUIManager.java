package com.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

public class GroupManagementUIManager {
    private GroupManagementController controller;
    private HelpArticleController helpArticleController;

    public GroupManagementUIManager(GroupManagementController controller, HelpArticleController helpArticleController) {
        this.controller = controller;
        this.helpArticleController = helpArticleController;
    }
    
    public GroupManagementUIManager(GroupManagementController controller) {
    	this.controller = controller;
    }

    public void openGroupManagement() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));

        Label headerLabel = new Label("Group Management");
        Button createButton = new Button("Create Group");
        Button viewButton = new Button("View Groups");

        // Container to hold dynamic forms or content
        VBox dynamicContent = new VBox(20);

        createButton.setOnAction(e -> openCreateGroupForm(dynamicContent, headerLabel));
        viewButton.setOnAction(e -> openViewGroups(dynamicContent, headerLabel));

        layout.getChildren().addAll(headerLabel, createButton, viewButton, dynamicContent);

        Stage stage = new Stage();
        stage.setTitle("Group Management");
        stage.setScene(new Scene(layout, 800, 600));
        stage.show();
    }

    private void openCreateGroupForm(VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("Create a New Group");

        // Form elements
        TextField groupNameField = new TextField();
        groupNameField.setPromptText("Group Name");
        TextField groupDescriptionField = new TextField();
        groupDescriptionField.setPromptText("Group Description");

        Button saveButton = new Button("Save Group");
        Button cancelButton = new Button("Cancel");

        saveButton.setOnAction(e -> {
            if (groupNameField.getText().isEmpty() || groupDescriptionField.getText().isEmpty()) {
                showAlert("Group name cannot be empty.");
                return;
            }

            boolean success = controller.createGroup(groupNameField.getText(), groupDescriptionField.getText());
            if (success) {
                showAlert("Group Created Successfully");
                dynamicContent.getChildren().clear(); // Clear the form after saving
                headerLabel.setText("Group Management");
            } else {
                showAlert("Failed to Create Group");
            }
        });

        cancelButton.setOnAction(e -> {
            dynamicContent.getChildren().clear(); // Return to main menu
            headerLabel.setText("Group Management");
        });

        dynamicContent.getChildren().addAll(
                new Label("Enter the details for the new group:"),
                groupNameField,
                groupDescriptionField,
                new HBox(10, saveButton, cancelButton)
        );
    }

    private void openViewGroups(VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("View Groups");

        List<Group> groups = controller.listAllGroups();
        if (groups.isEmpty()) {
            dynamicContent.getChildren().add(new Label("No groups available."));
            return;
        }

        ScrollPane scrollPane = new ScrollPane();
        VBox groupContainer = new VBox(10);
        groupContainer.setPadding(new Insets(10));

        for (Group group : groups) {
            HBox groupRow = new HBox(10);
            groupRow.setAlignment(Pos.CENTER_LEFT);

            Label groupLabel = new Label(group.getName());
            System.out.println("GroupId =" + group.getId());
            groupLabel.setWrapText(true);
            groupLabel.setMaxWidth(400);

            Label groupDescriptionLabel = new Label("Description: " + group.getDescription());
            groupDescriptionLabel.setWrapText(true);
            groupDescriptionLabel.setMaxWidth(400);

            Button updateButton = new Button("Update");
            Button deleteButton = new Button("Delete");
            Button manageUsersButton = new Button ("Manage Users");
            Button viewArticlesButton = new Button("View Articles");
            Button assignArticlesButton = new Button("Assign Articles");

            updateButton.setOnAction(e -> openUpdateGroupForm(group, dynamicContent, headerLabel));
            deleteButton.setOnAction(e -> {
                boolean success = controller.deleteGroup(group.getName());
                showAlert(success ? "Group Deleted Successfully" : "Failed to Delete Group");
                if (success) {
                    openViewGroups(dynamicContent, headerLabel); // Refresh the group list
                }
            });
            
            manageUsersButton.setOnAction(e -> openManageUsersForGroup(group, dynamicContent, headerLabel));

            // View Articles for the Group
            viewArticlesButton.setOnAction(e -> openViewArticlesForGroup(group, dynamicContent, headerLabel));

            // Assign Articles to the Group
            assignArticlesButton.setOnAction(e -> openAssignArticlesToGroupForm(group, dynamicContent, headerLabel));

            groupRow.getChildren().addAll(groupLabel, groupDescriptionLabel, updateButton, deleteButton,manageUsersButton,
                                          viewArticlesButton, assignArticlesButton);
            groupContainer.getChildren().add(groupRow);
        }

        scrollPane.setContent(groupContainer);
        dynamicContent.getChildren().add(scrollPane);
    }

    private void openViewArticlesForGroup(Group group, VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("Articles in " + group.getName());
        
        System.out.println("group Id = " + group.getId());

        List<HelpArticle> articles = controller.getArticlesForGroup(group.getId());
        if (articles.isEmpty()) {
            dynamicContent.getChildren().add(new Label("No articles assigned to this group."));
            return;
        }

        VBox articlesContainer = new VBox(10);
        articlesContainer.setPadding(new Insets(10));

        for (HelpArticle article : articles) {
            Label articleLabel = new Label(article.getTitle() + " - " + article.getShortDescription());
            articlesContainer.getChildren().add(articleLabel);
        }

        dynamicContent.getChildren().add(articlesContainer);
    }

    private void openAssignArticlesToGroupForm(Group group, VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("Assign Articles to " + group.getName());

        List<HelpArticle> availableArticles = helpArticleController.listAllArticles();
        if (availableArticles.isEmpty()) {
            dynamicContent.getChildren().add(new Label("No articles available to assign."));
            return;
        }

        VBox articlesContainer = new VBox(10);
        articlesContainer.setPadding(new Insets(10));

        for (HelpArticle article : availableArticles) {
            CheckBox articleCheckBox = new CheckBox(article.getTitle());
            articleCheckBox.setUserData(article);
            articlesContainer.getChildren().add(articleCheckBox);
        }

        Button assignButton = new Button("Assign Selected Articles");
        Button cancelButton = new Button("Cancel");

        assignButton.setOnAction(e -> {
            for (javafx.scene.Node node : articlesContainer.getChildren()) {
                if (node instanceof CheckBox) {
                    CheckBox checkBox = (CheckBox) node;
                    if (checkBox.isSelected()) {
                        HelpArticle selectedArticle = (HelpArticle) checkBox.getUserData();
                        long articleId = selectedArticle.getArticleId();
                        int groupId = group.getId();
                        controller.assignArticleToGroup(articleId, groupId);
                    }
                }
            }
            showAlert("Selected articles assigned to the group.");
            openViewGroups(dynamicContent, headerLabel); // Refresh the group list
        });

        cancelButton.setOnAction(e -> openViewGroups(dynamicContent, headerLabel)); // Return to group list

        dynamicContent.getChildren().addAll(articlesContainer, new HBox(10, assignButton, cancelButton));
    }

    private void openUpdateGroupForm(Group group, VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("Update Group");

        TextField groupNameField = new TextField(group.getName());
        groupNameField.setPromptText("Group Name");

        Button saveButton = new Button("Save Changes");
        Button cancelButton = new Button("Cancel");

        saveButton.setOnAction(e -> {
            String newGroupName = groupNameField.getText();
            if (newGroupName.isEmpty()) {
                showAlert("Group name cannot be empty.");
                return;
            }

            boolean success = controller.updateGroup(group.getName(), newGroupName);
            if (success) {
                showAlert("Group Updated Successfully");
                dynamicContent.getChildren().clear(); // Clear the form after saving
                headerLabel.setText("Group Management");
            } else {
                showAlert("Failed to Update Group");
            }
        });

        cancelButton.setOnAction(e -> {
            dynamicContent.getChildren().clear(); // Return to main menu
            headerLabel.setText("Group Management");
        });

        dynamicContent.getChildren().addAll(
                new Label("Update the group details:"),
                groupNameField,
                new HBox(10, saveButton, cancelButton)
        );
    }
    
    private void openManageUsersForGroup(Group group, VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("Manage Users for " + group.getName());

        // Get the list of users in the group (list of UserGroupAccess objects)
        List<UserGroupAccess> userAccessList = controller.getUsersInGroup(group.getId());
        VBox usersContainer = new VBox(10);

        boolean firstInstructorAdded = false;  // Flag to check if the first instructor is added

        for (UserGroupAccess access : userAccessList) {
            HBox userRow = new HBox(10);
            userRow.setAlignment(Pos.CENTER_LEFT);

            // Display user information
            Label userLabel = new Label(access.getUsername() + " (" + access.getFirstName() + " " + access.getLastName() + ")");

            // Set up ComboBox for access level
            ComboBox<String> accessLevelComboBox = new ComboBox<>();
            accessLevelComboBox.getItems().addAll("READ", "WRITE", "ADMIN");

            // Default the combo box based on user permissions (is_admin and has_body_access)
            if (access.isAdmin()) {
                accessLevelComboBox.setValue("ADMIN");
            } else if (access.hasBodyAccess()) {
                accessLevelComboBox.setValue("WRITE");
            } else {
                accessLevelComboBox.setValue("READ");
            }

            // Directly check if the user is an instructor from the database
            String role = controller.getUserRole(access.getUserId());  // Query user role from the database
            if (!firstInstructorAdded && "Instructor".equalsIgnoreCase(role)) {
                firstInstructorAdded = true; // Mark the first instructor
                // Grant admin and body access to the first instructor
                accessLevelComboBox.setValue("ADMIN");
            }

            Button updateAccessButton = new Button("Update Access");
            Button removeUserButton = new Button("Remove");

            updateAccessButton.setOnAction(e -> {
                // Get the new access level from the combo box
                String newAccessLevel = accessLevelComboBox.getValue();
                boolean isAdmin = "ADMIN".equals(newAccessLevel);
                boolean hasBodyAccess = "WRITE".equals(newAccessLevel) || "ADMIN".equals(newAccessLevel);

                // Update user access in the group
                boolean success = controller.updateUserAccess(access.getUserId(), group.getId(), isAdmin, hasBodyAccess);
                showAlert(success ? "Access Level Updated" : "Failed to Update Access Level");
            });

            removeUserButton.setOnAction(e -> {
                // Remove user from the group
                boolean success = controller.removeUserFromGroup(access.getUserId(), group.getId());
                showAlert(success ? "User Removed" : "Failed to Remove User");
                if (success) {
                    openManageUsersForGroup(group, dynamicContent, headerLabel); // Refresh user list
                }
            });

            userRow.getChildren().addAll(userLabel, accessLevelComboBox, updateAccessButton, removeUserButton);
            usersContainer.getChildren().add(userRow);
        }

        // Button to add a new user
        Button addUserButton = new Button("Add User");
        addUserButton.setOnAction(e -> openAddUserToGroupForm(group, dynamicContent, headerLabel));

        dynamicContent.getChildren().addAll(usersContainer, addUserButton);
    }

    
    
    private void openAddUserToGroupForm(Group group, VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("Add User to " + group.getName());

        // Fetch all users from the database
        List<User> users = controller.getAllUsers();

        // Create a ComboBox to select users
        ComboBox<User> userComboBox = new ComboBox<>();
        userComboBox.getItems().addAll(users);
        userComboBox.setCellFactory(param -> new ListCell<User>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                } else {
                    setText(item.getUsername() + " (" + item.getFirstName() + " " + item.getLastName() + ")");
                }
            }
        });

        // Create a ComboBox to select access level
        ComboBox<String> accessLevelComboBox = new ComboBox<>();
        accessLevelComboBox.getItems().addAll("READ", "WRITE", "ADMIN");
        accessLevelComboBox.setValue("READ"); // Default to "READ"

        Button addButton = new Button("Add User");
        addButton.setOnAction(e -> {
            User selectedUser = userComboBox.getValue();
            String accessLevel = accessLevelComboBox.getValue();

            if (selectedUser != null) {
                // Determine admin and body access based on access level selection
                boolean isAdmin = "ADMIN".equals(accessLevel);
                boolean hasBodyAccess = "WRITE".equals(accessLevel) || "ADMIN".equals(accessLevel);
                
                System.out.println("isadmin value=" + isAdmin);
                System.out.println("hasBodyAccess value=" + hasBodyAccess);

                // Automatically grant admin rights and body access if this is the first instructor
                if (accessLevelComboBox.getValue().equals("WRITE") && !controller.isFirstInstructorAdded(group.getId())) {
                    isAdmin = true;
                    hasBodyAccess = true;
                    accessLevelComboBox.setValue("ADMIN");
                }

                // Add user to the group
                boolean success = controller.assignUserToGroup(selectedUser.getId(), group.getId(), isAdmin, hasBodyAccess);
                showAlert(success ? "User Added Successfully" : "Failed to Add User");
                if (success) {
                    openManageUsersForGroup(group, dynamicContent, headerLabel); // Refresh user list
                }
            } else {
                showAlert("Please select a user.");
            }
        });

        Button cancelButton = new Button("Cancel");
        cancelButton.setOnAction(e -> openManageUsersForGroup(group, dynamicContent, headerLabel));

        // Add components to the dynamic content container
        dynamicContent.getChildren().addAll(
                new Label("Select User and Access Level:"),
                userComboBox,
                accessLevelComboBox,
                new HBox(10, addButton, cancelButton)
        );
    }


    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }
}