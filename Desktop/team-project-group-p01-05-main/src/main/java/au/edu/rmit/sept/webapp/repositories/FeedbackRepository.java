package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Feedback;
import java.util.List;

public interface FeedbackRepository {
    void addFeedback(int userId, int eventId, int rating, String comments);
    List<Feedback> findByEvent(int eventId);
    Feedback findByUserAndEvent(int userId, int eventId);
    boolean hasUserSubmittedFeedback(int userId, int eventId);
}
