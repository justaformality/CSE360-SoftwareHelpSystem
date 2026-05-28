package com.example;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initDatabase() {
        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement()) {
        	 
            // 1. Create or update the users table with additional fields
            createUsersTable(stmt);

            // 2. Create the invitations table
            createInvitationsTable(stmt);

            // 3. Create the one_time_passwords table for password resets
            createOTPsTable(stmt);
            
            // 4. Create Articles Table for the help articles
            createArticlesTable(stmt);
            
            // 5. Create groups table for special access groups
            createGroupsTable(stmt);

            // 6. Create the user_group_access table to manage user access to groups
            createUserGroupAccessTable(stmt);

            // 7. Create the group_articles table to manage article access by groups
            createGroupArticlesTable(stmt);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to create or update the users table
    private static void createUsersTable(Statement stmt) throws SQLException {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(255) UNIQUE," +
                "password VARCHAR(255)," +
                "email VARCHAR(255) UNIQUE," +
                "first_name VARCHAR(255)," +
                "last_name VARCHAR(255)," +
                "middle_name VARCHAR(255)," +
                "preferred_name VARCHAR(255)," +
                "role VARCHAR(50) NOT NULL, " +  // admin, student, instructor
                "account_setup_complete BOOLEAN DEFAULT FALSE" +
                ");";
        
        stmt.execute(createUsersTable);
        System.out.println("Users table created or already exists.");
    }

    // Method to create the invitations table
    private static void createInvitationsTable(Statement stmt) throws SQLException {
        String createInvitationsTable = "CREATE TABLE IF NOT EXISTS invitations (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "email VARCHAR(255) UNIQUE NOT NULL," +
                "invitation_code VARCHAR(255) UNIQUE NOT NULL," +
                "role VARCHAR(50) NOT NULL, " +  // student, instructor
                "expires_at TIMESTAMP NOT NULL" +
                ");";

        stmt.execute(createInvitationsTable);
        System.out.println("Invitations table created or already exists.");
    }

    // Method to create the one_time_passwords table for password resets
    private static void createOTPsTable(Statement stmt) throws SQLException {
        String createOTPsTable = "CREATE TABLE IF NOT EXISTS one_time_passwords (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "user_id INT NOT NULL," +
                "one_time_password VARCHAR(255) NOT NULL," +
                "expires_at TIMESTAMP NOT NULL," +
                "used BOOLEAN DEFAULT FALSE," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +  // FK constraint to users table
                ");";

        stmt.execute(createOTPsTable);
        System.out.println("One-time passwords table created or already exists.");
    }

    // Method to create the articles table
    private static void createArticlesTable(Statement stmt) throws SQLException {
        String createArticlesTable = "CREATE TABLE IF NOT EXISTS help_articles (" +
                     "articleId BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                     "level VARCHAR(50), " +
                     "groupIdentifiers VARCHAR(255), " +
                     "title VARCHAR(255), " +
                     "shortDescription TEXT, " +
                     "sensitiveTitle VARCHAR(255), " +
                     "sensitiveDescription TEXT, " +
                     "keywords TEXT, " +
                     "body TEXT, " +
                     "references TEXT" +
                     ");";
        
        stmt.execute(createArticlesTable);
        System.out.println("Articles table created or already exists");
    }

    // Method to create the groups table (special access groups)
    private static void createGroupsTable(Statement stmt) throws SQLException {
        String createGroupsTable = "CREATE TABLE IF NOT EXISTS groups (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "group_name VARCHAR(255) UNIQUE NOT NULL," +  // The name of the special access group
                "description TEXT" +  // Description of the group
                ");";

        stmt.execute(createGroupsTable);
        System.out.println("Groups table created or already exists.");
    }

    // Method to create the user_group_access table
	    private static void createUserGroupAccessTable(Statement stmt) throws SQLException {
	        String createUserGroupAccessTable = "CREATE TABLE IF NOT EXISTS user_group_access (" +
	                "id INT AUTO_INCREMENT PRIMARY KEY," +
	                "user_id INT NOT NULL," +
	                "group_id INT NOT NULL," +
	                "is_admin BOOLEAN DEFAULT FALSE," +  // Flag for admin rights within the group
	                "has_body_access BOOLEAN DEFAULT FALSE," +  // Flag for access to body of articles
	                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
	                "FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE" +
	                ");";
	
	        stmt.execute(createUserGroupAccessTable);
	        System.out.println("User-Group Access table created or already exists.");
	    }

    // Method to create the group_articles table (linking articles to groups)
    private static void createGroupArticlesTable(Statement stmt) throws SQLException {
        String createGroupArticlesTable = "CREATE TABLE IF NOT EXISTS group_articles (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "article_id BIGINT NOT NULL," +
                "group_id INT NOT NULL," +
                "FOREIGN KEY (article_id) REFERENCES help_articles(articleId) ON DELETE CASCADE," +
                "FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE" +
                ");";

        stmt.execute(createGroupArticlesTable);
        System.out.println("Group Articles table created or already exists.");
    }
    
    
}