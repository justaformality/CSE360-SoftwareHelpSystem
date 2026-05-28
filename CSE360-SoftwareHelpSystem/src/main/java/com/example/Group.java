package com.example;

public class Group {
	private int id;
    private String name;
    private String description;

    // Constructor
    public Group(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    //constructor 2 for adding Articles to Groups
    public Group(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Getter for the name property
    public String getName() {
        return name;
    }
    
    public String getDescription() {
    	return description;
    }
    
    public void setDescription(String description) {
    	this.description = description;
    }

    // Setter for the name property
    public void setName(String name) {
        this.name = name;
    }

    // Override toString for better representation (e.g., in UI components)
    @Override
    public String toString() {
        return name;
    }
}
