package com.smartlibrary.model;

import com.smartlibrary.model.enums.UserType;
import java.time.LocalDate;

/**
 * Student member with student-specific loan limits (e.g., 3 books).
 * Extends Member.
 * 
 * Attributes to include:
 * - studentId
 * 
 * Assigned to: Sarah (Member Module)
 */
public class Student extends Member {
    // Student member: standard loan limit
    private final String studentId;

    public Student(String userId, String name, String email, String contactNumber,
                   String username, String passwordHash, LocalDate membershipStartDate,
                   LocalDate membershipEndDate, String studentId) {
        super(userId, name, UserType.STUDENT, email, contactNumber, username, passwordHash,
                membershipStartDate, membershipEndDate);
        this.studentId = studentId == null ? "" : studentId.trim();
    }

    public String getStudentId() { return studentId; }

    @Override
    public int getLoanLimit() { return 3; }
}
