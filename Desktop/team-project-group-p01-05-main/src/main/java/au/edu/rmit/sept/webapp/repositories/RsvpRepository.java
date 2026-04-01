package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Rsvp;

import java.util.List;
import java.util.Map;

public interface RsvpRepository {
    void addRsvp(int userId, int eventId, String status);
    void updateRsvp(int userId, int eventId, String status);
    List<Rsvp> findByEvent(int eventId);
    int countByEventAndStatus(int eventId, String status);
    Map<String, Integer> getRsvpSummaryForEvent(int eventId);
    boolean existsByUserIdAndEventId(int userId, int eventId);
    String getCurrentRsvpStatus(int userId, int eventId);
    void updateCheckInStatus(int userId, int eventId, boolean checkedIn);
    List<Rsvp> getRsvpsByUserId(int userId);
}