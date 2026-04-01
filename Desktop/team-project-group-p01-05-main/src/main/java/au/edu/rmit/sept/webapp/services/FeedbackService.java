package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Feedback;
import java.util.List;

public interface FeedbackService {
    void submitFeedback(int userId, int eventId, int rating, String comments);
    List<Feedback> getFeedbackForEvent(int eventId);
    Feedback getUserFeedbackForEvent(int userId, int eventId);
    boolean hasUserSubmittedFeedback(int userId, int eventId);
}
