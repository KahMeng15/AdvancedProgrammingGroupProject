package com.smartlibrary.model;

import com.smartlibrary.model.enums.UserType;

/**
 * Librarian / Admin user with full access to library management.
 * Extends Person.
 * 
 * Assigned to: Sarah (Member Module)
 */
public class Librarian extends Person {
    // Attributes to include: staffId, username, passwordHash
    private final String staffId;

    public Librarian(String userId, String name, String email, String contactNumber,
                     String username, String passwordHash, String staffId) {
        super(userId, name, UserType.LIBRARIAN, email, contactNumber, username, passwordHash);
        this.staffId = staffId == null ? "" : staffId.trim();
    }

    public String getStaffId() { return staffId; }
}
