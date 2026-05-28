package com.example;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GroupManagementController {
   
	// Retrieve all groups from the database
   	public List<Group> listAllGroups() {
	List<Group> groups = new ArrayList<>();
    try (Connection conn = DatabaseConnection.connect()) {
        String sql = "SELECT * FROM groups";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        while (rs.next()) {
        	Group group = mapResultSetToGroup(rs);
            groups.add(group);
         // Print the group ID and details
            System.out.println("Fetched Group: " + group);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return groups;
	}
	
	private Group mapResultSetToGroup(ResultSet rs) throws SQLException {
		int id = rs.getInt("id");		
        String groupName = rs.getString("group_name");
        String description = rs.getString("description");
        return new Group(id,groupName, description);
    }

    // Create a new group
    public boolean createGroup(String groupName, String groupDescription) {
        try (Connection conn = DatabaseConnection.connect()) {
            String query = "INSERT INTO groups (group_name, description) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query);
            //pstmt.setInt(1, (int) System.currentTimeMillis());
            pstmt.setString(1, groupName);
            pstmt.setString(2, groupDescription);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to create group.");
            e.printStackTrace();
            return false;
        }
    }

 // Assign a user to a group with specific rights
    public boolean assignUserToGroup(int userId, int groupId, boolean isAdmin, boolean hasBodyAccess) {
    	System.out.println("isadmin valu in assignusertoGroup=" + isAdmin);
        System.out.println("hasBodyAccess value in assignUserToGroup=" + hasBodyAccess);
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "INSERT INTO user_group_access (user_id, group_id, is_admin, has_body_access) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, groupId);
            pstmt.setBoolean(3, isAdmin);
            pstmt.setBoolean(4, hasBodyAccess);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to assign user to group.");
            e.printStackTrace();
            return false;
        }
    }
    
 // Retrieve users in a group
    public List<UserGroupAccess> getUsersInGroup(int groupId) {
        List<UserGroupAccess> userAccessList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "SELECT uga.user_id, uga.is_admin, uga.has_body_access, u.username, u.first_name, u.last_name " +
                         "FROM user_group_access uga " +
                         "JOIN users u ON uga.user_id = u.id WHERE uga.group_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, groupId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                UserGroupAccess access = new UserGroupAccess(
                        rs.getInt("user_id"),
                        rs.getBoolean("is_admin"),
                        rs.getBoolean("has_body_access"),
                        rs.getString("username"),
                        rs.getString("first_name"),
                        rs.getString("last_name")
                );
                userAccessList.add(access);
            }
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to retrieve users in group.");
            e.printStackTrace();
        }
        return userAccessList;
    }

    // Update user access in a group
    public boolean updateUserAccess(int userId, int groupId, boolean isAdmin, boolean hasBodyAccess) {
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "UPDATE user_group_access SET is_admin = ?, has_body_access = ? WHERE user_id = ? AND group_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setBoolean(1, isAdmin);
            pstmt.setBoolean(2, hasBodyAccess);
            pstmt.setInt(3, userId);
            pstmt.setInt(4, groupId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to update user access.");
            e.printStackTrace();
            return false;
        }
    }

    // Remove a user from a group
    public boolean removeUserFromGroup(int userId, int groupId) {
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "DELETE FROM user_group_access WHERE user_id = ? AND group_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, groupId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to remove user from group.");
            e.printStackTrace();
            return false;
        }
    }
    
 // Method to retrieve the role of a user by their userId
    public String getUserRole(int userId) {
        String role = null;

        // Database query to get the role of the user
        String query = "SELECT role FROM users WHERE id = ?";

        try (Connection conn = DatabaseConnection.connect()) {
            // Prepare statement
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, userId);

            // Execute the query
            ResultSet rs = pstmt.executeQuery();

            // If the user exists, retrieve the role
            if (rs.next()) {
                role = rs.getString("role");
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving user role for userId: " + userId);
            e.printStackTrace();
        }

        return role; // Return the role (can be null if not found)
    }
    
    //Is first instructor added to the group check
    public boolean isFirstInstructorAdded(int groupId) {
        // Query to check if any instructor is in the group
        String query = "SELECT COUNT(*) FROM user_group_access " +
                       "JOIN users ON user_group_access.user_id = users.id " +
                       "WHERE user_group_access.group_id = ? AND users.role = 'Instructor'";

        try (Connection conn = DatabaseConnection.connect()) {
            // Prepare statement
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, groupId);

            // Execute the query
            ResultSet rs = pstmt.executeQuery();
            
            System.out.println("is there one isntructor in the group? "+ rs.getFetchSize());
            
            // If the result is greater than 0, that means there is at least one instructor
            if (rs.next()) {
            	return rs.getInt(1) > 0; // Return true if instructor exists
            }
        } catch (SQLException e) {
            System.err.println("Error checking first instructor for group: " + groupId);
            e.printStackTrace();
        }
        
        return false; // Return false if no instructor is found
    }
    
 // Method to get all users
    public List<User> getAllUsers() {
        List<User> userList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "SELECT id, username, first_name, last_name FROM users";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("first_name"),
                        rs.getString("last_name")
                );
                userList.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to retrieve users.");
            e.printStackTrace();
        }
        return userList;
    }

    // Check if a user has admin rights in a group
    public boolean isUserAdmin(int userId, int groupId) {
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "SELECT is_admin FROM user_group_access WHERE user_id = ? AND group_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, groupId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getBoolean("is_admin");
            }
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to check admin status.");
            e.printStackTrace();
        }
        return false;
    }

    
    // Update an existing group
    public boolean updateGroup(String oldGroupName, String newGroupName) {
        try (Connection conn = DatabaseConnection.connect()) {
            String query = "UPDATE groups SET group_name = ? WHERE group_name = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, newGroupName);
            pstmt.setString(2, oldGroupName);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to update group.");
            e.printStackTrace();
            return false;
        }
    }

    // Delete a group
    public boolean deleteGroup(String groupName) {
        try (Connection conn = DatabaseConnection.connect()) {
            // Check if the group has any admin roles before deleting
            if (isLastAdmin(groupName)) {
                System.err.println("Cannot delete group: At least one admin required.");
                return false;
            }

            String query = "DELETE FROM groups WHERE group_name = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, groupName);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to delete group.");
            e.printStackTrace();
            return false;
        }
    }

    // Check if deleting the group leaves no admins
    private boolean isLastAdmin(String groupName) {
        try (Connection conn = DatabaseConnection.connect()) {
            String query = "SELECT COUNT(*) FROM group_roles WHERE group_name = ? AND role = 'admin'";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, groupName);
            ResultSet rs = pstmt.executeQuery();
            rs.next();
            return rs.getInt(1) <= 1; // True if there's only one or zero admins
        } catch (SQLException e) {
            System.err.println("Database Error: Failed to check admin status.");
            e.printStackTrace();
            return false;
        }
    }
    
    //assign articles to Group
    public boolean assignArticleToGroup(long articleId, int groupId) {
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "INSERT INTO group_articles (article_id, group_id) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, articleId);
            pstmt.setInt(2, groupId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0; // Return true if insertion was successful
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
   //Method to retrieve HelpArticles assigned to a Group 
    public List<HelpArticle> getArticlesForGroup(int groupId) {
        List<HelpArticle> articles = new ArrayList<>();
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "SELECT ha.articleId, ha.title, ha.shortDescription FROM help_articles ha " +
                    "JOIN group_articles ga ON ha.articleId = ga.article_id WHERE ga.group_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, groupId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                HelpArticle article = new HelpArticle(
                        rs.getLong("articleId"),
                        rs.getString("title"),
                        rs.getString("shortDescription")
                );
                articles.add(article);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return articles;
    }
}