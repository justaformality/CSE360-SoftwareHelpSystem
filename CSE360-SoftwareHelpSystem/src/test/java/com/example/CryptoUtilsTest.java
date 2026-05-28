package com.example;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;

public class CryptoUtilsTest {

    // Test case for generating AES Key
    @Test
    public void testGenerateAESKey() throws NoSuchAlgorithmException {
        SecretKey key = CryptoUtils.generateAESKey();
        assertNotNull("AES Key should not be null", key);
        assertEquals("AES", key.getAlgorithm());
        assertEquals(128, key.getEncoded().length * 8); // Check for 128-bit key size
    }

    // Test case for encryption and decryption
    @Test
    public void testEncryptDecrypt() throws Exception {
        String originalText = "Hello, World!";
        SecretKey secretKey = CryptoUtils.generateAESKey();

        // Encrypt the plain text
        String encryptedText = CryptoUtils.encrypt(originalText, secretKey);
        assertNotNull("Encrypted text should not be null", encryptedText);
        assertNotEquals("Encrypted text should not be the same as original text", originalText, encryptedText);

        // Decrypt the encrypted text
        String decryptedText = CryptoUtils.decrypt(encryptedText, secretKey);
        assertNotNull("Decrypted text should not be null", decryptedText);
        assertEquals("Decrypted text should match the original text", originalText, decryptedText);
    }

    // Test case for converting byte array to SecretKey
    @Test
    public void testGetKeyFromBytes() throws NoSuchAlgorithmException {
        // Generate a random AES key and convert it back from bytes
        SecretKey originalKey = CryptoUtils.generateAESKey();
        byte[] keyBytes = originalKey.getEncoded();

        // Convert byte array back to SecretKey
        SecretKey keyFromBytes = CryptoUtils.getKeyFromBytes(keyBytes);

        // Assert that the keys are equivalent
        assertArrayEquals("The key from bytes should be equal to the original key", originalKey.getEncoded(), keyFromBytes.getEncoded());
    }

    // Test case for invalid encryption/decryption (e.g., incorrect key)
    @Test(expected = Exception.class)
    public void testEncryptDecryptWithInvalidKey() throws Exception {
        String originalText = "Sensitive data";
        SecretKey secretKey = CryptoUtils.generateAESKey();
        SecretKey wrongKey = CryptoUtils.generateAESKey();  // A different key

        // Encrypt with one key
        String encryptedText = CryptoUtils.encrypt(originalText, secretKey);

        // Try to decrypt with a different key, which should throw an exception
        CryptoUtils.decrypt(encryptedText, wrongKey);
    }
}