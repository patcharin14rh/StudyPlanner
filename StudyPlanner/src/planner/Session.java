package planner;

public class Session {
    private static int userId;

    // Get the current userId from the session
    public static int getUserId() {
        return userId;
    }

    // Set the current userId in the session
    public static void setUserId(int userId) {
        Session.userId = userId;
    }
}
