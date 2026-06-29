package com.invoiceapp.utils;

public class Session {
    private static String loggedInUsername;

    public static String getLoggedInUsername() {
        return loggedInUsername;
    }

    public static void setLoggedInUsername(String username) {
        loggedInUsername = username;
    }

    public static void clear() {
        loggedInUsername = null;
    }
}
