package au.edu.rmit.sept.webapp.models;

import java.time.LocalDateTime;

public record Rsvp(
    int rsvpId, 
    int userId, 
    int eventId, 
    String status, 
    LocalDateTime rsvpTime, 
    String userName,
    boolean checkedIn
    ) {
}
