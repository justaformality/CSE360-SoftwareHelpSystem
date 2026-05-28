package com.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

import com.example.StudentHomepageController.UserDetails;

public class StudentHomepageUI extends Application {
    private final StudentHomepageController controller;
    private final List<String> searchHistory = new ArrayList<>();
    private String selectedGroup = "All";
    private String selectedLevel = "All";
	private String loggedInUsername;
    
    public StudentHomepageUI() {
        this.controller = new StudentHomepageController();
    }
    
    public StudentHomepageUI(String username) {
        this.loggedInUsername = username; // Assign the passed username to the class field
		this.controller = new StudentHomepageController();
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Student Help System");

        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(10));

     // Header
        Label header = new Label("Welcome, " + loggedInUsername + "!");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
     // User Information Section
        VBox userInfoSection = new VBox(5);
        Label userInfoHeader = new Label("User Details:");
        userInfoHeader.setStyle("-fx-font-weight: bold;");
        ListView<String> userInfoList = new ListView<>();
        
        userInfoList.setPrefHeight(100);

        // Fetch and display user details
        List<UserDetails> userDetails = controller.fetchUserDetails(loggedInUsername);
        for (UserDetails detail : userDetails) {
            userInfoList.getItems().add(detail.toString());
        }

        userInfoSection.getChildren().addAll(userInfoHeader, userInfoList);

        // Search Section
        TextField searchField = new TextField();
        searchField.setPromptText("Enter search term...");
        Button searchButton = new Button("Search");

        ComboBox<String> levelComboBox = new ComboBox<>();
        levelComboBox.getItems().addAll("All", "Beginner", "Intermediate", "Advanced", "Expert");
        levelComboBox.setValue("All");

        ComboBox<String> groupComboBox = new ComboBox<>();
        groupComboBox.getItems().addAll("All");
        groupComboBox.getItems().addAll(controller.getActiveGroups());
        groupComboBox.setValue("All");

        // Search Results
        ListView<String> searchResultsList = new ListView<>();
        
        Button requestArticleButton = new Button("Request Article by Sequence Number");
        requestArticleButton.setVisible(false);  // Initially hide the button
        Button newSearchButton = new Button("Start a New Search");

        // Message Buttons
        Button sendGenericMessageButton = new Button("Send Generic Message");
        Button sendSpecificMessageButton = new Button("Send Specific Message");

        // Quit Button
        Button quitButton = new Button("Quit");

        // Add components to layout
        HBox searchControls = new HBox(10, searchField, searchButton, levelComboBox, groupComboBox);
        searchControls.setPadding(new Insets(10, 0, 10, 0));

        mainLayout.getChildren().addAll(header, userInfoSection, searchControls, searchResultsList, requestArticleButton, newSearchButton, sendGenericMessageButton, sendSpecificMessageButton, quitButton);

        // Event Handlers
        searchButton.setOnAction(e -> {
            String searchTerm = searchField.getText();
            selectedLevel = levelComboBox.getValue();
            selectedGroup = groupComboBox.getValue();

            List<HelpArticle> articles = controller.searchArticles(searchTerm, selectedLevel, selectedGroup);
            searchResultsList.getItems().clear();
            searchHistory.add(searchTerm);

            for (int i = 0; i < articles.size(); i++) {
                HelpArticle article = articles.get(i);
                searchResultsList.getItems().add((i + 1) + ". " + article.getTitle() + " - " + article.getShortDescription() + " | " + article.getGroupIdentifiers());
            }

            searchResultsList.getItems().add(0, "Group: " + selectedGroup + ", Level: " + selectedLevel + ", Matches: " + articles.size());
            
         // Show the 'Request Article' button only when search results are displayed
            requestArticleButton.setVisible(!articles.isEmpty());
        });

        searchResultsList.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                String selectedItem = searchResultsList.getSelectionModel().getSelectedItem();
                if (selectedItem != null && !selectedItem.startsWith("Group")) {
                    int index = searchResultsList.getSelectionModel().getSelectedIndex() - 1; // Adjust for header
                    HelpArticle selectedArticle = controller.searchArticles("", selectedLevel, selectedGroup).get(index);
                    showArticleDetails(selectedArticle);
                }
            }
        });
        
        requestArticleButton.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Request Article by Sequence Number");
            dialog.setHeaderText("Enter the sequence number of the article you wish to view:");
            dialog.showAndWait().ifPresent(input -> {
                try {
                    int sequenceNumber = Integer.parseInt(input);
                    // Search articles based on the current search criteria
                    List<HelpArticle> articles = controller.searchArticles("", selectedLevel, selectedGroup);
                    
                    // Ensure the sequence number is within bounds of the list
                    if (sequenceNumber > 0 && sequenceNumber <= articles.size()) {
                        HelpArticle article = articles.get(sequenceNumber - 1); // Adjust to zero-based index
                        showArticleDetails(article);
                    } else {
                        showAlert("Article not found.");
                    }
                } catch (NumberFormatException ex) {
                    showAlert("Invalid sequence number.");
                }
            });
        });


        newSearchButton.setOnAction(e -> {
            searchField.clear();
            searchResultsList.getItems().clear();
        });


        sendGenericMessageButton.setOnAction(e -> {
            controller.sendGenericMessage("Student is confused about using the system.");
            showAlert("Generic message sent successfully!");
        });

        sendSpecificMessageButton.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Send Specific Message");
            dialog.setHeaderText("What information are you unable to find?");
            dialog.setContentText("Message:");

            dialog.showAndWait().ifPresent(message -> {
                controller.sendSpecificMessage(message, searchHistory);
                showAlert("Specific message sent successfully!");
            });
        });

        quitButton.setOnAction(e -> primaryStage.close());

        // Display Scene
        Scene scene = new Scene(mainLayout, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showArticleDetails(HelpArticle article) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Article Details");
        alert.setHeaderText(article.getTitle() + " - " + article.getLevel());
        alert.setContentText(article.getBody());
        alert.showAndWait();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notification");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}