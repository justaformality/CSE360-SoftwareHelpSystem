package com.example;


import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {
    private Stage primaryStage; // Hold the reference to the primary stage for redirection
    private AdminHomepageUI adminHomepageUI;
    private LoginController loginController;
    private InstructorHomepageUI instructorHomepageUI;
    private StudentHomepageController studentHomepageController;
    private InstructorHomepageController instructorHomepageController;
    private AdminHomepageController adminHomepageController; // Add AdminHomepageController here
    private HelpArticleController helpArticleController;
    private HelpArticleUIManager uiManager; // Add HelpArticleUIManager here
    private GroupManagementController groupManagementController;
    private GroupManagementUIManager groupUIManager; // Add GroupManagementUIManager here
    StudentHomepageUI studentHomepageUI = new StudentHomepageUI();
    
    @Override
    public void start(Stage primaryStage) {
    	this.primaryStage = primaryStage; // Assign the stage reference
    	
        loginController = new LoginController(this);
        //studentHomepageController = new StudentHomepageController(this);
        //instructorHomepageController = new InstructorHomepageController(this);
        DatabaseInitializer.initDatabase(); // Initialize database
        
        adminHomepageUI = new AdminHomepageUI(this);
        instructorHomepageUI = new InstructorHomepageUI(this);
        helpArticleController = HelpArticleController.getInstance();
        uiManager = new HelpArticleUIManager(helpArticleController); // Initialize HelpArticleUIManager
        
        groupManagementController = new GroupManagementController(); // Initialize GroupManagementController
        groupUIManager = new GroupManagementUIManager(groupManagementController, helpArticleController); // Pass both controllers if needed
        

        adminHomepageController = new AdminHomepageController(this); // Initialize AdminHomepageControl
        
        adminHomepageUI = new AdminHomepageUI(adminHomepageController, uiManager, groupUIManager);
        
        // Initialize the Instructor Homepage UI and controller
        instructorHomepageController = new InstructorHomepageController(this);
        instructorHomepageUI = new InstructorHomepageUI(instructorHomepageController,uiManager, groupUIManager);
                
        showLoginScene(); // Show login scene initially
    }

    public static void main(String[] args) {
        launch(args);
    }

    public void showLoginScene() {
        primaryStage.setScene(loginController.createLoginScene(primaryStage));
        primaryStage.setTitle("Login System");
        primaryStage.show();
    }
   
    
    public void showHomepage(String role, String username) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        switch (role.toLowerCase()) {
            case "admin":
                // Show Admin Homepage
                primaryStage.setScene(adminHomepageUI.createHomepageScene());
                break;
            case "student":
                // Show Student Homepage
            	StudentHomepageUI studentHomepageUI = new StudentHomepageUI(username);
                studentHomepageUI.start(primaryStage);
                break;
            case "instructor":
                // Show Instructor Homepage
            	//InstructorHomepageUI instructorHomepageUI = new InstructorHomepageUI();
                primaryStage.setScene(instructorHomepageUI.createHomepageScene());            
               // primaryStage.setScene(instructorHomepageController.createHomepageScene());
                break;
            default:
                // Handle unknown roles
                showAlert("Error", "Unknown role: " + role);
                break;
        }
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