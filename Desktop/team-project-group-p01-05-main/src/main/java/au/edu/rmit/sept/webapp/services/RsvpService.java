package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Rsvp;
import java.util.List;
import java.util.Map;

public interface RsvpService {
    void addRsvp(int userId, int eventId, String status);
    int countForEvent(int eventId, String status);
    public Map<String, Integer> getSummaryForEvent(int eventId);
    List<Rsvp> findByEvent(int eventId);
    boolean existsByUserIdAndEventId(int userId, int eventId);
    void updateRsvp(int userId, int eventId, String status);
    String getCurrentRsvpStatus(int userId, int eventId);
    void updateCheckInStatus(int userId, int eventId, boolean checkedIn);
    boolean isUserCheckedIn(int userId, int eventId);
}
