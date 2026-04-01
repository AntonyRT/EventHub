package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Feedback;
import au.edu.rmit.sept.webapp.repositories.FeedbackRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public FeedbackServiceImpl(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    @Override
    public void submitFeedback(int userId, int eventId, int rating, String comments) {
        // Validate rating
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        
        // Check if user has already submitted feedback for this event
        if (feedbackRepository.hasUserSubmittedFeedback(userId, eventId)) {
            throw new IllegalStateException("User has already submitted feedback for this event");
        }
        
        feedbackRepository.addFeedback(userId, eventId, rating, comments);
    }

    @Override
    public List<Feedback> getFeedbackForEvent(int eventId) {
        return feedbackRepository.findByEvent(eventId);
    }

    @Override
    public Feedback getUserFeedbackForEvent(int userId, int eventId) {
        return feedbackRepository.findByUserAndEvent(userId, eventId);
    }

    @Override
    public boolean hasUserSubmittedFeedback(int userId, int eventId) {
        return feedbackRepository.hasUserSubmittedFeedback(userId, eventId);
    }
}
