package com.example;

import java.util.Arrays;
import java.util.List;

import javax.crypto.SecretKey;

public class HelpArticle {
    private long articleId;
    private String title;
    private String shortDescription;
    private String level;
    private String groupIdentifiers;
    private List<String> keywords;
    private String body;
    private String references;
    // AES key for encryption/decryption (typically, you would store the key securely)
    private SecretKey secretKey;

    // Constructor
    public HelpArticle(long articleId, String title, String shortDescription, String level, 
                       String groupIdentifiers, String keywords, String body, String references) {
        this.articleId = articleId;
        this.title = title;
        this.shortDescription = shortDescription;
        this.level = level;
        this.groupIdentifiers = groupIdentifiers;
        setKeywordsFromString(keywords);
        this.references = references;
        try {
            this.secretKey = CryptoUtils.generateAESKey(); // Generate a new AES key for each article (replace with secure storage logic)
            setEncryptedBody(body); // Encrypt the body before storing
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    //constructor 2 to support assigning helpArticle to Group
    public HelpArticle(long articleId, String title, String shortDescription) {
        this.articleId = articleId;
        this.title = title;
        this.shortDescription = shortDescription;
        // Set default values for other fields
        this.level = "";          // or null if you prefer
        this.groupIdentifiers = "";
        this.keywords = Arrays.asList();
        this.body = "";
        this.references = "";
    }
    
    public void setEncryptedBody(String body) {
        try {
            this.body = CryptoUtils.encrypt(body, secretKey);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to decrypt the body when accessing it
    public String getDecryptedBody() {
        try {
            return CryptoUtils.decrypt(this.body, secretKey);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Getters and Setters
    public long getArticleId() {
        return articleId;
    }

    public void setArticleId(long articleId) {
        this.articleId = articleId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getGroupIdentifiers() {
        return groupIdentifiers;
    }

    public void setGroupIdentifiers(String groupIdentifiers) {
        this.groupIdentifiers = groupIdentifiers;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public void setKeywordsFromString(String keywords) {
        this.keywords = Arrays.asList(((String) keywords).split(","));
    }

    public String getKeywordsAsString() {
        return String.join(",", keywords);
    }

    public String getBody() {
        return body;
    }

    /*public void setBody(String body) {
        this.body = body;
    }*/

    public String getReferences() {
        return references;
    }

    public void setReferences(String references) {
        this.references = references;
    }

    // Custom toString for serialization
    @Override
    public String toString() {
        return articleId + "|" + title + "|" + shortDescription + "|" + level + "|" + groupIdentifiers + "|" +
               getKeywordsAsString() + "|" + body + "|" + references;
    }

    // Static method to create a HelpArticle from a serialized string
    public static HelpArticle fromString(String serializedArticle) {
        String[] fields = serializedArticle.split("\\|");
        if (fields.length != 8) {
            throw new IllegalArgumentException("Invalid serialized article format.");
        }
        return new HelpArticle(
            Long.parseLong(fields[0]), fields[1], fields[2], fields[3],
            fields[4], fields[5], fields[6], fields[7]
        );
    }


}