package com.shopping.util;

import com.shopping.model.User;
import com.shopping.service.ServiceException;

/**
 * Thread-safe holder for the currently authenticated user session.
 */
public final class SessionContext {

    private static volatile User currentUser;

    private SessionContext() {
    }

    public static void login(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Cannot login with a null user.");
        }
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        User u = currentUser;
        return u != null && u.canManageAllOrders();
    }

    public static User requireUser() {
        User u = currentUser;
        if (u == null) {
            throw new ServiceException("Please sign in to continue.");
        }
        return u;
    }

    public static User requireAdmin() {
        User u = requireUser();
        if (!u.canManageUsers()) {
            throw new ServiceException("Access denied. Administrator privileges are required.");
        }
        return u;
    }
}
