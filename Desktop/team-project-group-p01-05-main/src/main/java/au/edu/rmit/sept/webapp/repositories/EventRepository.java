package au.edu.rmit.sept.webapp.repositories;

import java.time.LocalDateTime;
import java.util.List;
import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.Event.DeletedEvent;

public interface EventRepository {
    public Event findById(int eventId);
    public void createEvent(Event event);
    public void updateEvent(Event event);
    public void deleteEvent(int eventId);
    public int getCapacity(int eventId);
    public int getRsvpCount(int eventId);
    public LocalDateTime getRsvpDeadline(int eventId);
    public List<Event> listAllEvents();
    public List<Event> listAllEventsWithSortingAndPagination(String sortBy, String sortOrder, int page, int pageSize);
    public List<Event> getUpcomingEvents(String keyword, Integer categoryId, String startDate, String endDate);
    public int getEventAttendance(int eventId);
    // Admin delete audit
    void saveDeletedEvent(Event.DeletedEvent record);
    java.util.List<Event.DeletedEvent> listDeletedEvents();
    Event.DeletedEvent findDeletedEventById(int id);

}






