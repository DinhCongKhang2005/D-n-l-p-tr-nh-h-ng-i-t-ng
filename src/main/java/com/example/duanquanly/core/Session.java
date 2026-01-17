package com.example.duanquanly.core;

import com.example.duanquanly.model.User;

public class Session {
    private static User currentUser;
    private static String currentProjectId;

    public static void setUser(User user) { currentUser = user; }
    public static User getUser() { return currentUser; }
    public static boolean isLoggedIn() { return currentUser != null; }

    public static void setCurrentProjectId(String projectId) { currentProjectId = projectId; }
    public static String getCurrentProjectId() { return currentProjectId; }

    public static void clearAll() {
        currentUser = null;
        currentProjectId = null;
    }
}
