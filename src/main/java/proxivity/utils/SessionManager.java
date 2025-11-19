package proxivity.utils;

import proxivity.models.User;

public class SessionManager {
    private static User currentUser = null;
    
    public static void login(User user) {
        currentUser = user;
        System.out.println("DEBUG SessionManager: User logged in with ID: " + user.getID());
    }
    
    public static void logout() {
        if (currentUser != null) {
            System.out.println("DEBUG SessionManager: User " + currentUser.getID() + " logged out");
        }
        currentUser = null;
    }
    
    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static boolean isLoggedIn() {
        boolean loggedIn = currentUser != null;
        System.out.println("DEBUG SessionManager: isLoggedIn = " + loggedIn);
        return loggedIn;
    }
    
    public static int getCurrentUserId() {
        if (currentUser != null) {
            int userId = currentUser.getID();
            System.out.println("DEBUG SessionManager: getCurrentUserId = " + userId);
            return userId;
        }
        System.out.println("DEBUG SessionManager: getCurrentUserId = -1 (not logged in)");
        return -1;
    }
}
