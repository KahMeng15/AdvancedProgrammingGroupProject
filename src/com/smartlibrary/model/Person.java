package com.smartlibrary.model;

import com.smartlibrary.model.enums.UserType;

/**
 * Abstract base class for all persons in the system.
 * Demonstrates OOP Inheritance and Polymorphism.
 * 
 * Attributes to include:
 * - userId
 * - name
 * - userType
 * - email
 * - contactNumber
 * 
 * Assigned to: Sarah (Member Module)
 */
public abstract class Person {
    // Abstract base class definition
    private final String userId;
    private final String name;
    private final UserType userType;
    private final String email;
    private final String contactNumber;
    private final String username;
    private final String passwordHash;

    protected Person(String userId, String name, UserType userType, String email,
                     String contactNumber, String username, String passwordHash) {
        this.userId = required(userId, "User ID");
        this.name = required(name, "Name");
        this.userType = java.util.Objects.requireNonNull(userType, "User type is required.");
        this.email = required(email, "Email");
        this.contactNumber = optional(contactNumber);
        this.username = required(username, "Username");
        this.passwordHash = required(passwordHash, "Password is required.");
    }

    private static String required(String value, String field) {
        String result = optional(value);
        if (result.isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return result;
    }

    private static String optional(String value) {
        return value == null ? "" : value.trim();
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public UserType getUserType() { return userType; }
    public String getEmail() { return email; }
    public String getContactNumber() { return contactNumber; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }

    @Override
    public String toString() {
        return name + " (" + userId + ")";
    }
}
