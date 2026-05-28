package com.example;



import org.junit.Test;
import static org.junit.Assert.*;

public class PasswordValidatorTest {

    @Test
    public void testIsValid_ValidPassword() {
        // Test with a valid password
        String validPassword = "Valid123!";
        assertTrue("Password should be valid.", PasswordValidator.isValid(validPassword));
    }

    @Test
    public void testIsValid_InvalidPassword() {
        // Test with an invalid password (no special character)
        String invalidPassword = "Invalid123";
        assertFalse("Password should be invalid.", PasswordValidator.isValid(invalidPassword));
    }

    @Test
    public void testIsValid_ShortPassword() {
        // Test with a short password (less than 8 characters)
        String shortPassword = "Inv!1";
        assertFalse("Password should be invalid due to length.", PasswordValidator.isValid(shortPassword));
    }

    @Test
    public void testHashPassword() {
        // Test password hashing
        String password = "Password123!";
        String hashedPassword = PasswordValidator.hashPassword(password);

        assertNotNull("Hashed password should not be null.", hashedPassword);
        assertNotEquals("Hashed password should not be equal to the plain password.", password, hashedPassword);
        assertEquals("SHA-256 hash should have a length of 64 characters.", 64, hashedPassword.length());
    }

    @Test
    public void testVerifyPassword_ValidPassword() {
        // Test password verification with correct password
        String plainPassword = "Password123!";
        String hashedPassword = PasswordValidator.hashPassword(plainPassword);

        assertTrue("Password verification should succeed.", PasswordValidator.verifyPassword(plainPassword, hashedPassword));
    }

    @Test
    public void testVerifyPassword_InvalidPassword() {
        // Test password verification with incorrect password
        String plainPassword = "Password123!";
        String wrongPassword = "WrongPass123!";
        String hashedPassword = PasswordValidator.hashPassword(plainPassword);

        assertFalse("Password verification should fail for incorrect password.", PasswordValidator.verifyPassword(wrongPassword, hashedPassword));
    }

    @Test
    public void testVerifyPassword_SameHash() {
        // Ensure that hashing the same password twice produces the same hash
        String password = "Password123!";
        String hash1 = PasswordValidator.hashPassword(password);
        String hash2 = PasswordValidator.hashPassword(password);

        assertEquals("Hash should be the same for the same password.", hash1, hash2);
    }
}