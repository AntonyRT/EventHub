package au.edu.rmit.sept.webapp.models;

import java.time.LocalDateTime;
import java.util.HashSet;

public record Event(
        int eventId,
        String title,
        String description,
        LocalDateTime dateTime,
        LocalDateTime endDateTime,
        String location,
        int categoryId,
        int userId,
        HashSet<String> tags,
        int capacity,
        int rsvpCount,
        int attendance
) {
    // 9-arg ctor including userId (used by service code)
    public Event(
            int eventId,
            String title,
            String description,
            LocalDateTime dateTime,
            LocalDateTime endDateTime,
            String location,
            int categoryId,
            int userId,
            HashSet<String> tags
    ) {
        this(eventId, title, description, dateTime, endDateTime, location, categoryId, userId,
             (tags == null ? new HashSet<>() : tags), 50, 0, 0);
    }

    // helper for 8-arg ctor to keep signature simple
    private static HashSet<String> toStrings(HashSet<?> tags) {
        HashSet<String> out = new HashSet<>();
        if (tags != null) {
            for (Object o : tags) if (o != null) out.add(o.toString());
        }
        return out;
    }

    // 8-arg convenience ctor (tests use this), default userId = 4
    public Event(
            int eventId,
            String title,
            String description,
            LocalDateTime dateTime,
            LocalDateTime endDateTime,
            String location,
            int categoryId,
            HashSet<?> tags
    ) {
        this(eventId, title, description, dateTime, endDateTime, location, categoryId, 4,
             toStrings(tags), 50, 0, 0);
    }

    public static record DeletedEvent(
        int id,
        int eventId,
        String organizerUsername,
        String deletedBy,
        LocalDateTime deletedAt,
        String deletionReason
    ) {}
}
