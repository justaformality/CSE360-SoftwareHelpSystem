package com.example;

import javafx.stage.Stage;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginControllerTest {
    private LoginController loginController;

    @Mock
    private Main mockMainApp; // Mocked Main class

    @Mock
    private Stage mockStage; // Mocked Stage

    @Mock
    private Connection mockConnection; // Mocked Connection

    @Mock
    private PreparedStatement mockPreparedStatement; // Mocked PreparedStatement

    @Mock
    private ResultSet mockResultSet; // Mocked ResultSet

    @SuppressWarnings("deprecation")
	@Before
    public void setUp() {
        MockitoAnnotations.initMocks(this); // Initialize mocks
        loginController = new LoginController(mockMainApp);
    }

    @Test
    public void testCreateLoginScene() {
        // Verify the Scene creation process does not throw any exceptions
        loginController.createLoginScene(mockStage);

        // Assert or verify any expected interactions
        verifyNoInteractions(mockMainApp); // No interactions expected on Main yet
    }

    @Test
    public void testValidateLogin_Success() throws SQLException {
        // Mocking DatabaseConnection
        when(DatabaseConnection.connect()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getString("password")).thenReturn("hashed_password");
        when(mockResultSet.getBoolean("account_setup_complete")).thenReturn(true);
        when(mockResultSet.getString("role")).thenReturn("admin");

        // Assuming PasswordValidator.verifyPassword is properly implemented
        mockStatic(PasswordValidator.class);
        when(PasswordValidator.verifyPassword("test_password", "hashed_password")).thenReturn(true);

        // Test the method
        String role = loginController.validateLogin("test_user", "test_password", mockStage);

        // Assert that the role is correctly returned
        assertEquals("admin", role);
    }

    @Test
    public void testValidateLogin_Failure() throws SQLException {
        // Mocking DatabaseConnection
        when(DatabaseConnection.connect()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        // Test the method
        String role = loginController.validateLogin("test_user", "wrong_password", mockStage);

        // Assert that null is returned for invalid login
        assertNull(role);
    }
}