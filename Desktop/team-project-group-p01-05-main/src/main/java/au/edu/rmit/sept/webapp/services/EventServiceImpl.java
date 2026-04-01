package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.forms.EventForm;
import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.Event.DeletedEvent;
import au.edu.rmit.sept.webapp.repositories.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import au.edu.rmit.sept.webapp.services.FlexmarkSanitizingRenderer;


@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final FlexmarkSanitizingRenderer renderer;

    @Autowired
    public EventServiceImpl(EventRepository eventRepository,
                            FlexmarkSanitizingRenderer renderer) {
        this.eventRepository = eventRepository;
        this.renderer = renderer;
    }

    private String validateEvent(
            String title,
            String description,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String location,
            int categoryId,
            Set<String> tags
    ) {
        if (title == null || title.trim().isEmpty()
                || startTime == null || endTime == null
                || location == null || location.trim().isEmpty()
                || categoryId <= 0) {
            return "Error: Fields left blank";
        }

        if (title.length() < 3) return "Error: Invalid title - too short";
        if (description != null && description.length() > 500) return "Error: Invalid description - too long";
        if (startTime.isBefore(LocalDateTime.now())) return "Error: Start time cannot be in the past";
        if (endTime.isBefore(startTime)) return "Error: End time cannot be before start time";
        if (tags != null && tags.size() != new HashSet<>(tags).size()) return "Error: Tags must be unique";

        return "OK";
    }

    @Override
    public String getRenderedAbout(int eventId) {
        Event e = eventRepository.findById(eventId);
        if (e == null) throw new IllegalArgumentException("Event not found");
        String md = e.description() == null ? "" : e.description();
        return renderer.toSafeHtml(md);
    }

    @Override
    public String createEvent(
            String title,
            String description,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String location,
            int categoryId,
            int userId,
            HashSet<String> tags
    ) {
        String validation = validateEvent(title, description, startTime, endTime, location, categoryId, tags);
        if (!"OK".equals(validation)) return validation;

        Event event = new Event(
                0,
                title,
                description,
                startTime,
                endTime,
                location,
                categoryId,
                userId,
                tags != null ? new HashSet<>(tags) : new HashSet<>()
        );
        eventRepository.createEvent(event);
        return "Success: Event created";
    }

    @Override
    public String updateEvent(EventForm form) {
        Event existingEvent = eventRepository.findById(form.getEventId());
        if (existingEvent == null) return "Error: Event not found";

        String validation = validateEvent(
                form.getTitle(),
                form.getDescription(),
                form.getDateTime(),
                form.getEndDateTime(),
                form.getLocation(),
                form.getCategoryId(),
                form.getTagsAsSet()
        );
        if (!"OK".equals(validation)) return validation;

        Event updatedEvent = new Event(
                existingEvent.eventId(),
                form.getTitle(),
                form.getDescription(),
                form.getDateTime(),
                form.getEndDateTime(),
                form.getLocation(),
                form.getCategoryId(),
                existingEvent.userId(),
                form.getTagsAsSet()
        );
        eventRepository.updateEvent(updatedEvent);
        return "Success: Event updated";
    }

    @Override
    public String deleteEvent(int eventId) {
        Event existingEvent = eventRepository.findById(eventId);
        if (existingEvent == null || eventId <= 0) return "Error: Event not found";
        eventRepository.deleteEvent(eventId);
        return "Success: Event deleted";
    }

    @Override
    public Event getEventById(int eventId) {
        return eventRepository.findById(eventId);
    }

    @Override
    public int calculateRemainingSpots(int eventId) {
        Event event = eventRepository.findById(eventId);
        if (event == null) throw new IllegalArgumentException("Event with ID " + eventId + " not found");

        int capacity = eventRepository.getCapacity(eventId);
        int rsvpCount = eventRepository.getRsvpCount(eventId);
        int remainingSpots = capacity - rsvpCount;
        return Math.max(0, remainingSpots);
    }

    @Override
    public boolean isRsvpClosed(int eventId) {
        Event event = eventRepository.findById(eventId);
        if (event == null) throw new IllegalArgumentException("Event with ID " + eventId + " not found");

        LocalDateTime rsvpDeadline = eventRepository.getRsvpDeadline(eventId);
        LocalDateTime now = LocalDateTime.now();
        // if rsvpDeadline can be null in your schema, consider: return rsvpDeadline == null || !rsvpDeadline.isAfter(now);
        return !rsvpDeadline.isAfter(now);
    }

    @Override
    public Collection<Event> listAllEvents() {
        return eventRepository.listAllEvents();
    }

    @Override
    public Collection<Event> listAllEventsWithSortingAndPagination(String sortBy, String sortOrder, int page, int pageSize) {
        if (page < 1) throw new IllegalArgumentException("Page number must be greater than 0");
        if (pageSize < 1) throw new IllegalArgumentException("Page size must be greater than 0");
        return eventRepository.listAllEventsWithSortingAndPagination(sortBy, sortOrder, page, pageSize);
    }

    @Override
    public Collection<Event> getUpcomingEvents(String keyword, Integer categoryId, String startDate, String endDate) {
        String validKeyword = validateKeyword(keyword);
        Integer validCategoryId = validateCategoryId(categoryId);
        String validStartDate = validateDateString(startDate);
        String validEndDate = validateDateString(endDate);
        return eventRepository.getUpcomingEvents(validKeyword, validCategoryId, validStartDate, validEndDate);
    }

    private String validateKeyword(String keyword) {
        if (keyword == null) return null;
        String trimmed = keyword.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Integer validateCategoryId(Integer categoryId) {
        if (categoryId == null) return null;
        return (categoryId <= 0) ? null : categoryId;
    }

    private String validateDateString(String dateString) {
        if (dateString == null) return null;
        String trimmed = dateString.trim();
        if (trimmed.isEmpty()) return null;
        return isValidDateFormat(trimmed) ? trimmed : null;
    }

    private boolean isValidDateFormat(String date) {
        if (date.length() != 10) return false;
        if (date.charAt(4) != '-' || date.charAt(7) != '-') return false;
        try {
            String[] parts = date.split("-");
            if (parts.length != 3) return false;
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);
            if (year < 1900 || year > 2100) return false;
            if (month < 1 || month > 12) return false;
            return day >= 1 && day <= 31;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    @Override
    public void deleteEventWithAudit(int eventId, String deletedBy, String reason) {
        Event ev = eventRepository.findById(eventId);
        if (ev == null) {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }

        DeletedEvent de = new DeletedEvent(
                0,
                eventId,
                null,
                deletedBy,
                LocalDateTime.now(),
                (reason == null ? "" : reason)
        );
        eventRepository.saveDeletedEvent(de); 

        String result = this.deleteEvent(eventId);
        if (result.startsWith("Error:")) {
            throw new IllegalStateException(result);
        }
    }
    @Override
    public List<DeletedEvent> listDeletedEvents() {
        return eventRepository.listDeletedEvents(); 
    }
}
