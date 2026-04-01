package au.edu.rmit.sept.webapp.models;

import java.time.LocalDateTime;

public record Feedback(int id, int eventId, int userId, int rating, String comments, LocalDateTime createdAt) {
}
