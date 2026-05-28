package com.example;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;

public class HelpArticleController {
	
	private static HelpArticleController instance;

    // Step 2: Private constructor to prevent external instantiation
    HelpArticleController() {
        // Initialize any necessary fields here
    }

    // Step 3: Provide a public static method to get the instance of the controller
    public static HelpArticleController getInstance() {
        if (instance == null) {
            instance = new HelpArticleController();
        }
        return instance;
    }

	

	    // Backup the articles
	    @FXML
	    public void backupArticles() {
	        FileChooser fileChooser = new FileChooser();
	        fileChooser.getExtensionFilters().add(new ExtensionFilter("Text Files", "*.txt"));
	        File file = fileChooser.showSaveDialog(new Stage());

	        if (file != null) {
	            HelpArticleController articleController = new HelpArticleController();
	            boolean success = articleController.backupArticlesToFile(file.getAbsolutePath(), false, "");
	            showAlert(success ? "Articles Backed Up Successfully" : "Failed to Backup Articles");
	        }
	    }

	    // Restore the articles
	    @FXML
	    public void restoreArticles() {
	        FileChooser fileChooser = new FileChooser();
	        fileChooser.getExtensionFilters().add(new ExtensionFilter("Text Files", "*.txt"));
	        File file = fileChooser.showOpenDialog(new Stage());

	        if (file != null) {
	            HelpArticleController articleController = new HelpArticleController();
	            boolean overwrite = showConfirmation("Overwrite current articles?");
	            boolean success = articleController.restoreArticlesFromFile(file.getAbsolutePath(), overwrite);
	            showAlert(success ? "Articles Restored Successfully" : "Failed to Restore Articles");
	        }
	    }
	   

    // Method to add a new help article
	    public boolean createHelpArticle(long articleId, String title, String shortDescription, String level, String groupIdentifiers, List<String> keywords, String body, String references) {
	    	try (Connection conn = DatabaseConnection.connect()) {
	            String sql = "INSERT INTO help_articles (articleId, title, shortDescription, level, groupIdentifiers, keywords, body, references) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
	            PreparedStatement pstmt = conn.prepareStatement(sql);
	
	            // Setting parameters for the prepared statement
	            pstmt.setLong(1, articleId);
	            pstmt.setString(2, title);
	            pstmt.setString(3, shortDescription);
	            pstmt.setString(4, level);
	            pstmt.setString(5, groupIdentifiers);
	
	            // Join keywords into a single string, separated by commas
	            String keywordsString = String.join(",", keywords);
	            pstmt.setString(6, keywordsString);
	
	            pstmt.setString(7, body);
	            pstmt.setString(8, references);
	
	            // Execute the insertion
	            pstmt.executeUpdate();
	            return true;
	        } catch (SQLException e) {
	            e.printStackTrace();
	            return false;
	        }
	    }

    // Method to update an existing help article
	    public boolean updateHelpArticle(long articleId, HelpArticle updatedArticle) {
	        try (Connection conn = DatabaseConnection.connect()) {
	            String sql = "UPDATE help_articles SET title = ?, shortDescription = ?, level = ?, groupIdentifiers = ?, keywords = ?, body = ?, references = ? WHERE articleId = ?";
	            PreparedStatement pstmt = conn.prepareStatement(sql);
	
	            pstmt.setString(1, updatedArticle.getTitle());
	            pstmt.setString(2, updatedArticle.getShortDescription());
	            pstmt.setString(3, updatedArticle.getLevel());
	            pstmt.setString(4, updatedArticle.getGroupIdentifiers());
	
	            String keywordsString = String.join(",", updatedArticle.getKeywords());
	            pstmt.setString(5, keywordsString);
	
	            pstmt.setString(6, updatedArticle.getBody());
	            pstmt.setString(7, updatedArticle.getReferences());
	            pstmt.setLong(8, articleId);
	
	            pstmt.executeUpdate();
	            return true;
	        } catch (SQLException e) {
	            e.printStackTrace();
	            return false;
	        }
	    }

    // Method to delete an article by ID
	    public boolean deleteHelpArticle(long articleId) {
	        try (Connection conn = DatabaseConnection.connect()) {
	            String sql = "DELETE FROM help_articles WHERE articleId = ?";
	            PreparedStatement pstmt = conn.prepareStatement(sql);
	            pstmt.setLong(1, articleId);
	            pstmt.executeUpdate();
	            return true;
	        } catch (SQLException e) {
	            e.printStackTrace();
	            return false;
	        }
	    }

    // Retrieve an article by its ID
	    public HelpArticle getHelpArticleById(long articleId) {
	        try (Connection conn = DatabaseConnection.connect()) {
	            String sql = "SELECT * FROM help_articles WHERE articleId = ?";
	            PreparedStatement pstmt = conn.prepareStatement(sql);
	            pstmt.setLong(1, articleId);
	            ResultSet rs = pstmt.executeQuery();
	
	            if (rs.next()) {
	                return mapResultSetToHelpArticle(rs);
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	        return null;
	    }

    // Method to list all articles, optionally filtered by group
	    public List<HelpArticle> listArticlesByGroup(String groupIdentifiers) {
	        List<HelpArticle> articles = new ArrayList<>();
	        try (Connection conn = DatabaseConnection.connect()) {
	            String sql = "SELECT * FROM help_articles WHERE groupIdentifiers LIKE ?";
	            PreparedStatement pstmt = conn.prepareStatement(sql);
	            pstmt.setString(1, "%" + groupIdentifiers + "%");
	            ResultSet rs = pstmt.executeQuery();
	
	            while (rs.next()) {
	                articles.add(mapResultSetToHelpArticle(rs));
	            }
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	        return articles;
	    }

    // Method to back up articles to a file, optionally by group
    public boolean backupArticlesToFile(String filePath, boolean grouped, String groupIdentifiers) {
        List<HelpArticle> articlesToBackup = grouped ? listArticlesByGroup(groupIdentifiers) : listAllArticles();
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (HelpArticle article : articlesToBackup) {
                writer.write(article.toString()); // Assuming HelpArticle has a custom toString for serialization
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Method to restore articles from a backup file, with option to overwrite or merge
    public boolean restoreArticlesFromFile(String filePath, boolean overwrite) {
        if (overwrite) {
            clearAllArticles();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                HelpArticle article = HelpArticle.fromString(line); // Assuming HelpArticle has a fromString method for deserialization
                if (!articleExists(article.getArticleId())) {
                    createHelpArticle(article.getArticleId(), article.getTitle(), article.getShortDescription(),
                                      article.getLevel(), article.getGroupIdentifiers(), article.getKeywords(),
                                      article.getBody(), article.getReferences());
                }
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Method to clear all articles (used when overwriting during restore)
    private boolean clearAllArticles() {
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "DELETE FROM help_articles";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check if an article already exists by ID
    private boolean articleExists(long articleId) {
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "SELECT COUNT(*) FROM help_articles WHERE articleId = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, articleId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Retrieve all articles
    public List<HelpArticle> listAllArticles() {
        List<HelpArticle> articles = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "SELECT * FROM help_articles";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                articles.add(mapResultSetToHelpArticle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return articles;
    }

    private HelpArticle mapResultSetToHelpArticle(ResultSet rs) throws SQLException {
        long articleId = rs.getLong("articleId");
        String title = rs.getString("title");
        String shortDescription = rs.getString("shortDescription");
        String level = rs.getString("level");
        String groupIdentifiers = rs.getString("groupIdentifiers");
        String keywords = rs.getString("keywords");
        String body = rs.getString("body");
        String references = rs.getString("references");

        return new HelpArticle(articleId, title, shortDescription, level, groupIdentifiers, keywords, body, references);
    }

    // Method to validate a HelpArticle object
 /*   private boolean validateHelpArticle(HelpArticle article) {
        return article != null && article.getTitle() != null && !article.getTitle().isEmpty() &&
               article.getShortDescription() != null && !article.getShortDescription().isEmpty();
    } */
    
    private void showAlert(String message) {
        Alert alert = new Alert(AlertType.INFORMATION, message, ButtonType.OK);
        alert.showAndWait();
    }
    
    private boolean showConfirmation(String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }
}