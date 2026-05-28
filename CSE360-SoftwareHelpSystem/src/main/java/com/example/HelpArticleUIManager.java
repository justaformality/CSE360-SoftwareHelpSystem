package com.example;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class HelpArticleUIManager {
    private HelpArticleController controller;

    public HelpArticleUIManager(HelpArticleController controller) {
        this.controller = controller;
    }
    
    public HelpArticleController getHelpArticleController() {
        return controller;
    }

    public void openArticleManagement() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(15));

        Label headerLabel = new Label("Article Management");
        Button createButton = new Button("Create Article");
        Button viewButton = new Button("View Articles");
        Button organizeButton = new Button("Organize Articles");

        // Container to hold dynamic forms or content
        VBox dynamicContent = new VBox(15);

        createButton.setOnAction(e -> openCreateArticleForm(dynamicContent, headerLabel));
        viewButton.setOnAction(e -> openViewArticles(dynamicContent, headerLabel));
        organizeButton.setOnAction(e -> showAlert("Organize articles feature not yet implemented."));

        layout.getChildren().addAll(headerLabel, createButton, viewButton, organizeButton, dynamicContent);

        Stage stage = new Stage();
        stage.setTitle("Article Management");
        stage.setScene(new Scene(layout, 800, 600));
        stage.show();
    }

    private void openCreateArticleForm(VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("Create a New Article");

        // Form elements
        TextField titleField = new TextField();
        titleField.setPromptText("Title");

        TextField descriptionField = new TextField();
        descriptionField.setPromptText("Short Description");

        ComboBox<String> levelField = new ComboBox<>();
        levelField.getItems().addAll("Beginner", "Intermediate", "Advanced", "Expert");
        levelField.setPromptText("Select Level");

        TextField groupField = new TextField();
        groupField.setPromptText("Group");

        TextField keywordsField = new TextField();
        keywordsField.setPromptText("Keywords (comma-separated)");

        TextArea bodyArea = new TextArea();
        bodyArea.setPromptText("Body");

        TextField referencesField = new TextField();
        referencesField.setPromptText("References");

        Button saveButton = new Button("Save Article");
        Button cancelButton = new Button("Cancel");

        saveButton.setOnAction(e -> {
            if (titleField.getText().isEmpty() || levelField.getValue() == null || groupField.getText().isEmpty()) {
                showAlert("Title, Level, and Group are required fields!");
                return;
            }

            boolean success = controller.createHelpArticle(
                System.currentTimeMillis(),
                titleField.getText(),
                descriptionField.getText(),
                levelField.getValue(),
                groupField.getText(),
                List.of(keywordsField.getText().split(",")),
                bodyArea.getText(),
                referencesField.getText()
            );

            if (success) {
                showAlert("Article Created Successfully");
                dynamicContent.getChildren().clear(); // Clear the form after saving
                headerLabel.setText("Article Management");
            } else {
                showAlert("Failed to Create Article");
            }
        });

        cancelButton.setOnAction(e -> {
            dynamicContent.getChildren().clear(); // Return to main menu
            headerLabel.setText("Article Management");
        });

        // Add all form elements to the dynamic content container
        dynamicContent.getChildren().addAll(
            new Label("Fill in the details for the new article:"),
            titleField, descriptionField, levelField, groupField,
            keywordsField, bodyArea, referencesField,
            new HBox(10, saveButton, cancelButton)
        );
    }

    private void openViewArticles(VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("View Articles");

        List<HelpArticle> articles = controller.listAllArticles();
        if (articles.isEmpty()) {
            dynamicContent.getChildren().add(new Label("No articles available."));
            return;
        }

        ScrollPane scrollPane = new ScrollPane();
        VBox articleContainer = new VBox(10);
        articleContainer.setPadding(new Insets(10));

        for (HelpArticle article : articles) {
            HBox articleRow = new HBox(10);
            articleRow.setAlignment(Pos.CENTER_LEFT);

            Label articleLabel = new Label(article.toString());
            articleLabel.setWrapText(true);
            articleLabel.setMaxWidth(400);

            Button updateButton = new Button("Update");
            Button deleteButton = new Button("Delete");

            updateButton.setOnAction(e -> openUpdateArticleForm(article, articleContainer, articleLabel));
            deleteButton.setOnAction(e -> {
                boolean success = controller.deleteHelpArticle(article.getArticleId());
                showAlert(success ? "Article Deleted Successfully" : "Failed to Delete Article");
                if (success) {
                    openViewArticles(dynamicContent, headerLabel); // Refresh the article list
                }
            });

            articleRow.getChildren().addAll(articleLabel, updateButton, deleteButton);
            articleContainer.getChildren().add(articleRow);
        }

        scrollPane.setContent(articleContainer);
        dynamicContent.getChildren().add(scrollPane);
    }
    
    private void openUpdateArticleForm(HelpArticle article, VBox dynamicContent, Label headerLabel) {
        // Clear existing content
        dynamicContent.getChildren().clear();
        headerLabel.setText("Update Article");

        // Prefill the form with article details
        TextField titleField = new TextField(article.getTitle());
        titleField.setPromptText("Title");

        TextField descriptionField = new TextField(article.getShortDescription());
        descriptionField.setPromptText("Short Description");

        ComboBox<String> levelField = new ComboBox<>();
        levelField.getItems().addAll("Beginner", "Intermediate", "Advanced", "Expert");
        levelField.setValue(article.getLevel());  // Prefill with article's level
        levelField.setPromptText("Select Level");

        TextField groupField = new TextField(article.getGroupIdentifiers());
        groupField.setPromptText("Group");

        TextField keywordsField = new TextField(String.join(",", article.getKeywords()));
        keywordsField.setPromptText("Keywords (comma-separated)");

        TextArea bodyArea = new TextArea(article.getBody());
        bodyArea.setPromptText("Body");

        TextField referencesField = new TextField(article.getReferences());
        referencesField.setPromptText("References");

        Button saveButton = new Button("Save Changes");
        Button cancelButton = new Button("Cancel");

        saveButton.setOnAction(e -> {
            if (titleField.getText().isEmpty() || levelField.getValue() == null || groupField.getText().isEmpty()) {
                showAlert("Title, Level, and Group are required fields!");
                return;
            }

            HelpArticle updatedArticle = new HelpArticle(
                    article.getArticleId(),  // Use the existing article ID for the update
                    titleField.getText(),
                    descriptionField.getText(),
                    levelField.getValue(),
                    groupField.getText(),
                    keywordsField.getText(),
                    bodyArea.getText(),
                    referencesField.getText()
                );
			boolean success = controller.updateHelpArticle(
                article.getArticleId(), updatedArticle);

            if (success) {
                showAlert("Article Updated Successfully");
                dynamicContent.getChildren().clear(); // Clear the form after saving
                headerLabel.setText("Article Management");
            } else {
                showAlert("Failed to Update Article");
            }
        });

        cancelButton.setOnAction(e -> {
            dynamicContent.getChildren().clear(); // Return to main menu
            headerLabel.setText("Article Management");
        });

        // Add all form elements to the dynamic content container
        dynamicContent.getChildren().addAll(
            new Label("Update the article details:"),
            titleField, descriptionField, levelField, groupField,
            keywordsField, bodyArea, referencesField,
            new HBox(10, saveButton, cancelButton)
        );
    }


    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
