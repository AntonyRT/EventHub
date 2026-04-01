package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.Rsvp;
import au.edu.rmit.sept.webapp.repositories.RsvpRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;


@Service
public class RsvpServiceImpl implements RsvpService {

    private final RsvpRepository repo;
    private final EventService eventService;
    private final UserBadgeService userBadgeService;
    private static final int RSVP_STARTER_BADGE_ID = 1;
    private static final int FIRST_TIMER_BADGE_ID = 2;
    private static final int REGULAR_ATTENDEE_BADGE_ID = 3;
    private static final int SUPER_ATTENDEE_BADGE_ID = 4;


    private static final Set<String> ALLOWED = Set.of("going", "maybe", "not_going");


    public RsvpServiceImpl(RsvpRepository repo, EventService eventService, UserBadgeService userBadgeService) {
        this.repo = repo;
        this.eventService = eventService;
        this.userBadgeService = userBadgeService;
    }

    @Override
    public boolean existsByUserIdAndEventId(int userId, int eventId) {
        return repo.existsByUserIdAndEventId(userId, eventId);
    }

    @Override
    public void addRsvp(int userId, int eventId, String status) {
        String normalized = (status == null ? "" : status.trim().toLowerCase(Locale.ROOT));
        if (!ALLOWED.contains(normalized)) {
            throw new IllegalArgumentException("Invalid RSVP status: " + status);
        }
        if (existsByUserIdAndEventId(userId, eventId)) {
            throw new RsvpAlreadyExistsException("User has already RSVP'd to this event.");
        }

        repo.addRsvp(userId, eventId, normalized);

        // Check for RSVP Starter badge (5 RSVPs )
        List<Rsvp> userRsvps = repo.getRsvpsByUserId(userId);
        if (userRsvps.size() >= 5) {
            userBadgeService.awardBadge(userId, RSVP_STARTER_BADGE_ID);
        }
    }

    @Override
    public int countForEvent(int eventId, String status) {
        return repo.countByEventAndStatus(eventId, status);
    }

    @Override
    public Map<String, Integer> getSummaryForEvent(int eventId) {
        return repo.getRsvpSummaryForEvent(eventId);
    }

    @Override
    public void updateRsvp(int userId, int eventId, String status) {
        String normalized = (status == null ? "" : status.trim().toLowerCase(Locale.ROOT));
        if (!existsByUserIdAndEventId(userId, eventId)) {
            throw new IllegalStateException("No RSVP found for this user and event");
        }
        if (!ALLOWED.contains(normalized)) {
            throw new IllegalArgumentException("Invalid RSVP status: " + status);
        }
        repo.updateRsvp(userId, eventId, normalized);
    }

    @Override
    public List<Rsvp> findByEvent(int eventId) {
        return repo.findByEvent(eventId);
    }

    @Override
    public String getCurrentRsvpStatus(int userId, int eventId) {
        return repo.getCurrentRsvpStatus(userId, eventId);
    }

    @Override
    public void updateCheckInStatus(int userId, int eventId, boolean checkedIn) {

        // Ensure RSVP exists
        String rsvpStatus = getCurrentRsvpStatus(userId, eventId);
        if (rsvpStatus == null) {
            throw new IllegalArgumentException("RSVP not found for user " + userId + " and event " + eventId);
        }

        // Ensure event exists
        Event event = eventService.getEventById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }

        // Check event is ongoing
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime eventStart = event.dateTime();
        LocalDateTime eventEnd = event.endDateTime();

        if (now.isBefore(eventStart)) {
            throw new IllegalStateException("Event has not started yet");
        }
        if (now.isAfter(eventEnd)) {
            throw new IllegalStateException("Event has already ended");
        }

        // Call helper method to ensure user is not already checked in
        boolean currentlyCheckedIn = isUserCheckedIn(userId, eventId);

        if (currentlyCheckedIn && checkedIn) {
            return;
        }

        // Check user is "going"
        if (!"going".equals(rsvpStatus)) {
            throw new IllegalStateException("Only users with 'going' status can check in. Current status: " + rsvpStatus);
        }

        // Update the repository
        try {
            repo.updateCheckInStatus(userId, eventId, checkedIn);
        } catch (Exception e) {
            throw new RuntimeException("Failed to check in user " + userId + " for event " + eventId, e);
        }

        // Award badges if checking in
        if (checkedIn) {
            List<Rsvp> userRsvps = repo.getRsvpsByUserId(userId);
            long checkedInCount = userRsvps.stream()
                    .filter(Rsvp::checkedIn)
                    .count();

            // Award First Timer badge (1 event)
            if (checkedInCount >= 1) {
                userBadgeService.awardBadge(userId, FIRST_TIMER_BADGE_ID);
            }

            // Award Regular Attendee badge (5 events)
            if (checkedInCount >= 5) {
                userBadgeService.awardBadge(userId, REGULAR_ATTENDEE_BADGE_ID);
            }
            // Award Super attendee(10 events)
            if (checkedInCount >= 10) {
                userBadgeService.awardBadge(userId, SUPER_ATTENDEE_BADGE_ID);
            }
        }
    }


    public boolean isUserCheckedIn(int userId, int eventId) {
        List<Rsvp> rsvps = repo.findByEvent(eventId);
        return rsvps.stream()
                   .filter(rsvp -> rsvp.userId() == userId)
                   .findFirst()
                   .map(Rsvp::checkedIn)
                   .orElse(false);
    }
}
