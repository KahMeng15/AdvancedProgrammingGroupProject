package com.smartlibrary.model;

import com.smartlibrary.model.enums.UserType;

/**
 * Base abstract class for library borrowing members.
 * Extends Person.
 * 
 * Attributes & Polymorphic methods to include:
 * - membershipStartDate
 * - membershipEndDate
 * - getLoanLimit(): polymorphic method returning max books allowed
 * 
 * Assigned to: Sarah (Member Module)
 */
public abstract class Member extends Person {
    // Attributes to include: membershipStartDate, membershipEndDate, loanLimit
    private final java.time.LocalDate membershipStartDate;
    private final java.time.LocalDate membershipEndDate;

    protected Member(String userId, String name, UserType userType, String email,
                     String contactNumber, String username, String passwordHash,
                     java.time.LocalDate membershipStartDate,
                     java.time.LocalDate membershipEndDate) {
        super(userId, name, userType, email, contactNumber, username, passwordHash);
        this.membershipStartDate = membershipStartDate;
        this.membershipEndDate = membershipEndDate;
        if (membershipStartDate != null && membershipEndDate != null
                && membershipEndDate.isBefore(membershipStartDate)) {
            throw new IllegalArgumentException("Membership end date cannot be before start date.");
        }
    }

    public java.time.LocalDate getMembershipStartDate() { return membershipStartDate; }
    public java.time.LocalDate getMembershipEndDate() { return membershipEndDate; }
    public abstract int getLoanLimit();
}
