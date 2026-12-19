package com.smartlibrary.model;

import java.time.LocalDate;

import com.smartlibrary.model.enums.UserType;

/**
 * Staff member with staff-specific loan limits (e.g., 5 books).
 * Extends Member.
 */
public class Staff extends Member {
    // Staff member: higher loan limit than students
    private final String staffId;

    public Staff(String userId, String name, String email, String contactNumber,
                 String username, String passwordHash, LocalDate membershipStartDate,
                 LocalDate membershipEndDate, String staffId) {
        super(userId, name, UserType.STAFF, email, contactNumber, username, passwordHash,
                membershipStartDate, membershipEndDate);
        this.staffId = staffId == null ? "" : staffId.trim();
    }

    public String getStaffId() { return staffId; }

    @Override
    public int getLoanLimit() { return 5; }
}
