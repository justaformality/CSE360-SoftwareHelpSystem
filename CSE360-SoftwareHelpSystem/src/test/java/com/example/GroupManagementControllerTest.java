package com.example;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class GroupManagementControllerTest {

    private GroupManagementController controller;
    private Connection connection;

    @Before
    public void setUp() throws SQLException {
        // Create an in-memory H2 database connection
        connection = DriverManager.getConnection("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa", "");
        controller = new GroupManagementController();

        // Set up the database schema and initial data
        try (Statement stmt = connection.createStatement()) {
            String createTableSQL = "CREATE TABLE groups (id INT PRIMARY KEY, group_name VARCHAR(255), description VARCHAR(255))";
            stmt.execute(createTableSQL);
            String insertDataSQL = "INSERT INTO groups (id, group_name, description) VALUES (1, 'Test Group', 'Test Description')";
            stmt.execute(insertDataSQL);
        }
    }

    @Test
    public void testListAllGroups() throws SQLException {
        // Act: Call the method to list groups
        List<Group> groups = controller.listAllGroups();

        // Assert: Verify the results
        assertNotNull(groups);
        assertEquals(4, groups.size());
        assertEquals("java1", groups.get(0).getName());
    }

    @After
    public void tearDown() throws SQLException {
        // Close the connection
        connection.close();
    }
}