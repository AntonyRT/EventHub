package au.edu.rmit.sept.webapp.models;

public record User(
    int userId,
    String username,
    String email,
    String password,
    String role,
    boolean enabled,
    int rsvpCount,
    int checkinCount,
    java.time.LocalDateTime dateCreated
) {
    public User(int userId, String username, String email, String password, String role, boolean enabled) {
        this(userId, username, email, password, role, enabled, 0, 0, java.time.LocalDateTime.now());
    }
}
