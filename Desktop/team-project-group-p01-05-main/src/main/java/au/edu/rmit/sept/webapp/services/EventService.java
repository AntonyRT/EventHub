package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.forms.EventForm;
import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.Event.DeletedEvent;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

public interface EventService {
    String getRenderedAbout(int eventId);

    String createEvent(
            String title,
            String description,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String location,
            int categoryId,
            int userId,
            HashSet<String> tags
    );

    String updateEvent(EventForm form);
    String deleteEvent(int eventId);
    Event getEventById(int eventId);
    int calculateRemainingSpots(int eventId);
    boolean isRsvpClosed(int eventId);
    Collection<Event> listAllEvents();
    Collection<Event> listAllEventsWithSortingAndPagination(String sortBy, String sortOrder, int page, int pageSize);
    Collection<Event> getUpcomingEvents(String keyword, Integer categoryId, String startDate, String endDate);
    // Admin features
    void deleteEventWithAudit(int eventId, String deletedBy, String reason);
    List<DeletedEvent> listDeletedEvents();
}
