package com.smartlibrary.util;

import com.smartlibrary.model.Person;
import com.smartlibrary.model.enums.UserType;

/**
 * Global Session Context storing the currently authenticated user
 * (Librarian, Student, or Staff).
 */
public class SessionContext {
    private static Person currentUser = null;

    private SessionContext() {}

    public static Person getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(Person user) {
        currentUser = user;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isLibrarian() {
        return currentUser != null && currentUser.getUserType() == UserType.LIBRARIAN;
    }

    public static void clear() {
        currentUser = null;
    }
}
