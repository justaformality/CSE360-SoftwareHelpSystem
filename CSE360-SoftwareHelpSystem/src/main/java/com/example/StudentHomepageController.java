
package com.example;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StudentHomepageController {

    // Mock data storage for articles and messages
    private final List<HelpArticle> articles;
    //private final List<HelpMessage> messages;

    public StudentHomepageController() {
        this.articles = new ArrayList<>();
        fetchArticlesFromDatabase();
        //this.messages = new ArrayList<>();
        //initializeMockData(); // Optional: Populate with mock data
    }
    
    private void fetchArticlesFromDatabase() {
        //List<HelpArticle> articles = new ArrayList<>();
        String query = """
            SELECT
                articleId,
                title,
                shortDescription,
                level,
                groupIdentifiers,
                sensitiveTitle,
                keywords,
                body,
                references
            FROM
                help_articles;
        """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
            	String groupIdentifiers = rs.getString("groupIdentifiers");
                HelpArticle article = new HelpArticle(
                    rs.getLong("articleId"),
                    rs.getString("title"),
                    rs.getString("shortDescription"),
                    rs.getString("level"),
                    rs.getString("groupIdentifiers"),
                    rs.getString("keywords"),
                    rs.getString("body"),
                    rs.getString("references")
                );
                articles.add(article);
                System.out.println("Article query result: " + rs.getString("title"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    // Search for articles based on criteria
    public List<HelpArticle> searchArticles(String searchTerm, String level, String group) {
        List<HelpArticle> matchingArticles = new ArrayList<>();
        
        for (HelpArticle article : articles) {
            boolean matchesLevel = level.equals("All") || article.getLevel().equalsIgnoreCase(level);
            boolean matchesGroup = group.equals("All") || article.getGroupIdentifiers().equalsIgnoreCase(group);
            boolean matchesSearchTerm = article.getTitle().contains(searchTerm) 
                                        || article.getShortDescription().contains(searchTerm) 
                                        || article.getKeywords().contains(searchTerm);
            
            if (matchesLevel && matchesGroup && matchesSearchTerm) {
            	System.out.println("success"+matchesLevel + matchesGroup +matchesSearchTerm);
                matchingArticles.add(article);
            }
        }
        
        return matchingArticles;
    }

    // Send a generic help message
    public void sendGenericMessage(String message) {
        //messages.add(new HelpMessage(message));
    }

    // Send a specific help message
    public void sendSpecificMessage(String message, List<String> searchHistory) {
        //SpecificHelpMessage helpMessage = new SpecificHelpMessage(message, searchHistory);
        //messages.add(helpMessage);
    }

    // Get a list of active groups from the articles
    public List<String> getActiveGroups() {
        List<String> activeGroups = new ArrayList<>();
        for (HelpArticle article : articles) {
            String group = article.getGroupIdentifiers();
            System.out.println("Group Identifier for getActiveGroups:" + group);
            if (group != null && !group.isEmpty() && !activeGroups.contains(group)) {
                activeGroups.add(group);
                System.out.println("Group Identifier for getActiveGroups:" + group);
            }
        }
        return activeGroups;
    }

    // Retrieve all messages (for debugging or display)
    /*public List<HelpMessage> getAllMessages() {
        return new ArrayList<>(messages);
    }*/


    // Inner class to hold query results
    public static class UserDetails {
        private int userId;
        private String username;
        private String email;
        private String firstName;
        private String lastName;
        private String role;
        private boolean accountSetupComplete;
        private int groupId;
        private String groupName;
        private String groupDescription;
        private boolean isAdmin;
        private boolean hasBodyAccess;
        private int articleId;
        private String articleTitle;
        private String articleShortDescription;
        private String articleLevel;
        private String articleGroups;

        public UserDetails(int userId, String username, String email, String firstName, String lastName, String role,
                           boolean accountSetupComplete, int groupId, String groupName, String groupDescription,
                           boolean isAdmin, boolean hasBodyAccess, int articleId, String articleTitle,
                           String articleShortDescription, String articleLevel, String articleGroups) {
            this.userId = userId;
            this.username = username;
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.role = role;
            this.accountSetupComplete = accountSetupComplete;
            this.groupId = groupId;
            this.groupName = groupName;
            this.groupDescription = groupDescription;
            this.isAdmin = isAdmin;
            this.hasBodyAccess = hasBodyAccess;
            this.articleId = articleId;
            this.articleTitle = articleTitle;
            this.articleShortDescription = articleShortDescription;
            this.articleLevel = articleLevel;
            this.articleGroups = articleGroups;
        }

        // Getters
        public String getGroupName() { return groupName; }
        public String getArticleTitle() { return articleTitle; }
        public String getArticleShortDescription() { return articleShortDescription; }
        public String getArticleLevel() { return articleLevel; }
        @Override
        public String toString() {
            return userId + username + email + firstName + lastName + role + 
                   accountSetupComplete + groupId + groupName + groupDescription +
                 isAdmin + hasBodyAccess + articleId + articleTitle +
                    articleShortDescription + articleLevel + articleGroups;  // Customize based on available fields
        }
    }

    public List<UserDetails> fetchUserDetails(String username) {
        List<UserDetails> results = new ArrayList<>();
        String query = """
            SELECT DISTINCT
                u.id AS user_id,
                u.username,
                u.email,
                u.first_name,
                u.last_name,
                u.role,
                u.account_setup_complete,
                g.id AS group_id,
                g.group_name,
                g.description AS group_description,
                uga.is_admin,
                uga.has_body_access,
                a.articleId AS article_id,
                a.title AS article_title,
                a.shortDescription AS article_short_description,
                a.level AS article_level,
                a.groupIdentifiers AS article_groups
            FROM 
                users u
            LEFT JOIN 
                user_group_access uga ON u.id = uga.user_id
            LEFT JOIN 
                groups g ON uga.group_id = g.id
            LEFT JOIN 
                group_articles ga ON g.id = ga.group_id
            LEFT JOIN 
                help_articles a ON ga.article_id = a.articleId
            WHERE 
                u.username = ?;
        """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                UserDetails result = new UserDetails(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("role"),
                    rs.getBoolean("account_setup_complete"),
                    rs.getInt("group_id"),
                    rs.getString("group_name"),
                    rs.getString("group_description"),
                    rs.getBoolean("is_admin"),
                    rs.getBoolean("has_body_access"),
                    //rs.getInt("article_id"),
                    123,
                    rs.getString("article_title"),
                    rs.getString("article_short_description"),
                    rs.getString("article_level"),
                    rs.getString("article_groups")
                );
                results.add(result);
                System.out.println("user query results = " +rs.getString("email")+ rs.getBoolean("account_setup_complete")+ 
                    rs.getInt("group_id") +
                    rs.getString("group_name") );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return results;
    }

	public HelpArticle getArticleBySequenceNumber(int sequenceNumber) {
		// TODO Auto-generated method stub
		return null;
	}
}
