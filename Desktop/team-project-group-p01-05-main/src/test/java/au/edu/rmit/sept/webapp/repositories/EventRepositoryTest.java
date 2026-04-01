package au.edu.rmit.sept.webapp.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.HashSet;
import java.util.List;
import javax.sql.DataSource;

import au.edu.rmit.sept.webapp.models.Event;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.datasource.init.UncategorizedScriptException;
import org.springframework.test.context.ActiveProfiles;

import au.edu.rmit.sept.webapp.models.Event;

@SpringBootTest
@ActiveProfiles("test")
public class EventRepositoryTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Flyway flyway;

    private EventRepository repo;

    @BeforeEach
    void setUp() {
        flyway.clean();
        flyway.migrate();
        repo = new EventRepositoryImpl(dataSource);
    }

    @AfterEach
    void tearDown() {
        flyway.clean();
    }


    private void ensureDeletedEventsTable() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("""
                 CREATE TABLE IF NOT EXISTS deleted_events (
                   id IDENTITY PRIMARY KEY,
                   event_id INT NOT NULL,
                   organizer_username VARCHAR(100),
                   deleted_by VARCHAR(100) NOT NULL,
                   deletion_reason VARCHAR(500),
                   deleted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                 )
             """)) {
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create deleted_events table", e);
        }
    }
    

    // Tests for list upcoming events function

    @Test
    void shouldListOnlyUpcomingEvents() throws Exception {
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     "INSERT INTO EVENTS (title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {

            stmt.setString(1, "Tech Meetup");
            stmt.setString(2, "A meetup for tech enthusiasts");
            stmt.setTimestamp(3, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(5, "Main Hall");
            stmt.setInt(6, 1);
            stmt.setInt(7, 4);
            stmt.setString(8, "tech,networking");
            stmt.executeUpdate();

            stmt.setString(1, "Education Seminar");
            stmt.setString(2, "Seminar on innovative teaching");
            stmt.setTimestamp(3, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(2)));
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(2).plusHours(3)));
            stmt.setString(5, "Room 101");
            stmt.setInt(6, 2);
            stmt.setInt(7, 5);
            stmt.setString(8, "education,learning");
            stmt.executeUpdate();

            stmt.setString(1, "Networking Lunch");
            stmt.setString(2, "Casual networking over lunch");
            stmt.setTimestamp(3, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(3)));
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(3).plusHours(1)));
            stmt.setString(5, "Cafeteria");
            stmt.setInt(6, 3);
            stmt.setInt(7, 6);
            stmt.setString(8, "networking,lunch");
            stmt.executeUpdate();
        }

        // Fetch upcoming events
        var events = repo.getUpcomingEvents(null, null, null, null);

        assertNotNull(events);
        assertEquals(12, events.size());
    }

    // Tests for find event by ID function

    @Test
    void shouldFindEventById() throws Exception {
        // Insert a test event
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            stmt.setInt(1, 100);
            stmt.setString(2, "Test Event");
            stmt.setString(3, "A test event for findById");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(6, "Test Location");
            stmt.setInt(7, 1);
            stmt.setInt(8, 4);
            stmt.setString(9, "test,event");
            stmt.executeUpdate();
        }
        Event foundEvent = repo.findById(100);

        assertNotNull(foundEvent);
        assertEquals(100, foundEvent.eventId());
        assertEquals("Test Event", foundEvent.title());
        assertEquals("A test event for findById", foundEvent.description());
        assertEquals("Test Location", foundEvent.location());
        assertEquals(1, foundEvent.categoryId());
    }

    @Test
    void shouldReturnNullWhenEventNotFound() throws Exception {
        // Try to find an event that doesn't exist
        Event foundEvent = repo.findById(999);

        assertNull(foundEvent);
    }

    // Unit testing for create event function

    @Test
    void shouldCreateEventAndRetrieveIt() throws Exception {
        Event event = new Event(
                20,
                "Created Event",
                "Created event description",
                java.time.LocalDateTime.now().plusDays(2),
                java.time.LocalDateTime.now().plusDays(2).plusHours(2),
                "Created Location",
                1, 6,
                new HashSet<>(List.of("tech", "ai"))
        );

        repo.createEvent(event);

        var events = repo.getUpcomingEvents(null, null, null, null);
        boolean found = events.stream().anyMatch(e -> "Created Event".equals(e.title()));
        assertEquals(true, found);
    }

    @Test
    void shouldCreateEventWithNoTags() throws Exception {
        Event event = new Event(
                21,
                "No Tags Event",
                "Event without tags",
                java.time.LocalDateTime.now().plusDays(3),
                java.time.LocalDateTime.now().plusDays(3).plusHours(1),
                "No Tags Location",
                1, 5,
                new HashSet<>()
        );

        repo.createEvent(event);

        var events = repo.getUpcomingEvents(null, null, null, null);
        boolean found = events.stream().anyMatch(e -> "No Tags Event".equals(e.title()));
        assertEquals(true, found);
    }


    // Tests for RSVP related methods

    @Test
    void shouldGetCapacityForExistingEvent() throws Exception {
        // Insert a test event with capacity
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags, capacity, rsvp_count) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            stmt.setInt(1, 200);
            stmt.setString(2, "Test Event with Capacity");
            stmt.setString(3, "A test event for capacity testing");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(6, "Test Location");
            stmt.setInt(7, 1);
            stmt.setInt(8, 4);
            stmt.setString(9, "test,capacity");
            stmt.setInt(10, 100); // capacity
            stmt.setInt(11, 25); // rsvp_count
            stmt.executeUpdate();
        }

        // Test getting capacity
        int capacity = repo.getCapacity(200);

        assertEquals(100, capacity);
    }

    @Test
    void shouldGetRsvpCountForExistingEvent() throws Exception {
        // Insert a test event with RSVP count
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags, capacity, rsvp_count) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            stmt.setInt(1, 300);
            stmt.setString(2, "Test Event with RSVPs");
            stmt.setString(3, "A test event for RSVP testing");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(6, "Test Location");
            stmt.setInt(7, 1);
            stmt.setInt(8, 4);
            stmt.setString(9, "test,rsvp");
            stmt.setInt(10, 50); // capacity
            stmt.setInt(11, 47); // rsvp_count
            stmt.executeUpdate();
        }

        // Test getting RSVP count
        int rsvpCount = repo.getRsvpCount(300);

        assertEquals(47, rsvpCount);
    }

    @Test
    void shouldThrowExceptionWhenGettingCapacityForNonExistentEvent() throws Exception {
        // Try to get capacity for an event that doesn't exist
        assertThrows(UncategorizedScriptException.class, () -> {
            repo.getCapacity(999);
        });
    }

    @Test
    void shouldThrowExceptionWhenGettingRsvpCountForNonExistentEvent() throws Exception {
        // Try to get RSVP count for an event that doesn't exist
        assertThrows(UncategorizedScriptException.class, () -> {
            repo.getRsvpCount(999);
        });
    }


    // Tests for update event method

    @Test
    void shouldUpdateExistingEvent() throws Exception {
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags, capacity, rsvp_count) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            stmt.setInt(1, 600);
            stmt.setString(2, "Original Event");
            stmt.setString(3, "Original description");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(6, "Original Location");
            stmt.setInt(7, 1);
            stmt.setInt(8, 5);
            stmt.setString(9, "tech,network");
            stmt.setInt(10, 100);
            stmt.setInt(11, 10);
            stmt.executeUpdate();
        }

        Event updatedEvent = new Event(
                600,
                "Updated Event",
                "Updated description",
                java.time.LocalDateTime.now().plusDays(2),
                java.time.LocalDateTime.now().plusDays(2).plusHours(3),
                "Updated Location",
                2, 5,
                new HashSet<>(List.of("edu", "coding"))
        );

        repo.updateEvent(updatedEvent);

        // Step 3: Retrieve updated event and assert changes
        Event foundEvent = repo.findById(600);
        assertNotNull(foundEvent);
        assertEquals("Updated Event", foundEvent.title());
        assertEquals("Updated description", foundEvent.description());
        assertEquals("Updated Location", foundEvent.location());
        assertEquals(2, foundEvent.categoryId());
        assertTrue(foundEvent.tags().contains("edu"));
        assertTrue(foundEvent.tags().contains("coding"));
        assertFalse(foundEvent.tags().contains("tech"));
        assertFalse(foundEvent.tags().contains("network"));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentEvent() {

        // Event with ID 999 does not exist
        Event nonExistentEvent = new Event(
                999,
                "Nonexistent Event",
                "This event does not exist",
                java.time.LocalDateTime.now().plusDays(1),
                java.time.LocalDateTime.now().plusDays(1).plusHours(1),
                "Nowhere",
                1, 4,
                new HashSet<>(List.of("test"))
        );

        // Verify throws correct error
        assertThrows(UncategorizedScriptException.class, () -> {
            repo.updateEvent(nonExistentEvent);
        });

        // Verify database does not change
        assertNull(repo.findById(9999));
    }

    // Tests for delete event method

    @Test
    void shouldDeleteExistingEvent() throws Exception {
        // Insert a test event
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            stmt.setInt(1, 700);
            stmt.setString(2, "Event To Delete");
            stmt.setString(3, "This will be deleted");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(6, "Delete Location");
            stmt.setInt(7, 1);
            stmt.setInt(8, 4);
            stmt.setString(9, "delete,test");
            stmt.executeUpdate();
        }

        // Verify event exists before delete
        Event foundEvent = repo.findById(700);
        assertNotNull(foundEvent);

        // Delete the event
        repo.deleteEvent(700);

        // Verify it no longer exists
        Event deletedEvent = repo.findById(700);
        assertNull(deletedEvent);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentEvent() {
        // Event with ID 888 does not exist
        assertThrows(UncategorizedScriptException.class, () -> {
            repo.deleteEvent(888);
        });
    }

    @Test
    void shouldNotAffectOtherEventsWhenDeletingOne() throws Exception {
        // Insert two events
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {

            stmt.setInt(1, 801);
            stmt.setString(2, "Keep Me");
            stmt.setString(3, "This event should stay");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(6, "Hall 1");
            stmt.setInt(7, 1);
            stmt.setInt(8, 4);
            stmt.setString(9, "keep,stay");
            stmt.executeUpdate();

            stmt.setInt(1, 802);
            stmt.setString(2, "Delete Me");
            stmt.setString(3, "This event should be deleted");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(2)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(2).plusHours(2)));
            stmt.setString(6, "Hall 2");
            stmt.setInt(7, 2);
            stmt.setInt(8, 5);
            stmt.setString(9, "delete,remove");
            stmt.executeUpdate();
        }

        // Delete only one event
        repo.deleteEvent(802);

        // Deleted event is gone
        assertNull(repo.findById(802));

        // Other event is still present
        assertNotNull(repo.findById(801));
    }

    // added helper, use for future TODO: Impleent helper across tests
    private void insertEvent(int id,
                             String title,
                             java.time.LocalDateTime start,
                             java.time.LocalDateTime end,
                             String location,
                             int categoryId,
                             int userId,
                             String tagsCsv) throws Exception {
        try (var conn = dataSource.getConnection();
             var ps = conn.prepareStatement(
                     "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, id);
            ps.setString(2, title);
            ps.setString(3, "desc");
            ps.setTimestamp(4, java.sql.Timestamp.valueOf(start));
            ps.setTimestamp(5, java.sql.Timestamp.valueOf(end));
            ps.setString(6, location);
            ps.setInt(7, categoryId);
            ps.setInt(8, userId);
            ps.setString(9, tagsCsv);
            ps.executeUpdate();
        }
    }

    // Tests for listAllEvents method

    @Test
    void listAllEvents_returnsPastOngoingFuture() throws Exception {
        var now = java.time.LocalDateTime.now();

        insertEvent(901, "Past Admin", now.minusDays(2), now.minusDays(2).plusHours(2), "Hall A", 1, 4, "admin,past");
        insertEvent(902, "Ongoing Admin", now.minusHours(1), now.plusHours(1), "Hall B", 2, 5, "admin,ongoing");
        insertEvent(903, "Future Admin", now.plusDays(1), now.plusDays(1).plusHours(2), "Hall C", 3, 6, "admin,future");

        var all = repo.listAllEvents();

        assertNotNull(all);
        assertTrue(all.size() >= 3);

        var titles = all.stream().map(Event::title).toList();
        assertTrue(titles.contains("Past Admin"));
        assertTrue(titles.contains("Ongoing Admin"));
        assertTrue(titles.contains("Future Admin"));
    }

    @Test
    void listAllEvents_returnsEmpty_whenNoRows() throws Exception {

        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement("DELETE FROM EVENTS")) {
            stmt.executeUpdate();
        }

        var all = repo.listAllEvents();

        assertNotNull(all);
        assertTrue(all.isEmpty());
    }

    // Helper function which inserts multiple test events for searching, sorting and filtering
    private void insertTestEvents() throws Exception {
        // Insert multiple test events for sorting and pagination testing
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags, capacity, rsvp_count) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {

            // Event 1
            stmt.setInt(1, 100);
            stmt.setString(2, "Alpha Event");
            stmt.setString(3, "First test event");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(6, "Location A");
            stmt.setInt(7, 1); // category_id
            stmt.setInt(8, 4); // user_id
            stmt.setString(9, "test,alpha");
            stmt.setInt(10, 50);
            stmt.setInt(11, 25);
            stmt.executeUpdate();

            // Event 2
            stmt.setInt(1, 101);
            stmt.setString(2, "Beta Event");
            stmt.setString(3, "Second test event");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(2)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(2).plusHours(2)));
            stmt.setString(6, "Location B");
            stmt.setInt(7, 2); // category_id
            stmt.setInt(8, 5); // user_id
            stmt.setString(9, "test,beta");
            stmt.setInt(10, 75);
            stmt.setInt(11, 30);
            stmt.executeUpdate();

            // Event 3
            stmt.setInt(1, 102);
            stmt.setString(2, "Charlie Event");
            stmt.setString(3, "Third test event");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(3)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(3).plusHours(2)));
            stmt.setString(6, "Location C");
            stmt.setInt(7, 3); // category_id
            stmt.setInt(8, 5); // user_id
            stmt.setString(9, "test,charlie");
            stmt.setInt(10, 100);
            stmt.setInt(11, 40);
            stmt.executeUpdate();
        }
    }

    // Tests for listAllEventsWithSortingAndPagination method

    @Test
    void shouldListAllEventsWithSortingAndPagination() throws Exception {
        // Insert test events
        insertTestEvents();

        // Test sorting by title ascending
        List<Event> events = repo.listAllEventsWithSortingAndPagination("title", "ASC", 1, 2);
        assertNotNull(events);
        assertEquals(2, events.size());
        // Should be sorted by title alphabetically
        assertTrue(events.get(0).title().compareTo(events.get(1).title()) <= 0);

        // Test sorting by title descending
        events = repo.listAllEventsWithSortingAndPagination("title", "DESC", 1, 2);
        assertNotNull(events);
        assertEquals(2, events.size());
        // Should be sorted by title reverse alphabetically
        assertTrue(events.get(0).title().compareTo(events.get(1).title()) >= 0);

        // Test pagination - second page
        events = repo.listAllEventsWithSortingAndPagination("title", "ASC", 2, 2);
        assertNotNull(events);
        // Should have remaining events on second page
        assertTrue(events.size() <= 2);
    }

    @Test
    void shouldHandleInvalidSortColumn() throws Exception {
        insertTestEvents();

        // Test with invalid sort column - should default to date_time
        List<Event> events = repo.listAllEventsWithSortingAndPagination("invalid_column", "ASC", 1, 10);
        assertNotNull(events);
        assertFalse(events.isEmpty());
    }

    @Test
    void shouldHandleInvalidSortOrder() throws Exception {
        insertTestEvents();

        // Test with invalid sort order - should default to ASC
        List<Event> events = repo.listAllEventsWithSortingAndPagination("title", "INVALID", 1, 10);
        assertNotNull(events);
        assertFalse(events.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenNoEvents() throws Exception {
        // Test with empty database
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM EVENTS")) {
            ps.executeUpdate();
        }
        List<Event> events = repo.listAllEventsWithSortingAndPagination("title", "ASC", 1, 10);
        assertNotNull(events);
        assertTrue(events.isEmpty());
    }


    // Tests for getUpcomingEvents method

    // Test getUpcomingEvents for keyword

    @Test
    void shouldReturnEventFromSearchWithLikeTitle() throws Exception {
        insertTestEvents();

        List<Event> events = repo.getUpcomingEvents("Alpha", null, null, null);
        assertNotNull(events);
        assertEquals(1, events.size());
        assertEquals("Alpha Event", events.get(0).title());
    }

    @Test
    void shouldReturnEventFromSearchWithLikeDescription() throws Exception {
        insertTestEvents();

        List<Event> events = repo.getUpcomingEvents("Second test event", null, null, null);
        assertNotNull(events);
        assertEquals(1, events.size());
        assertEquals("Beta Event", events.get(0).title());
    }

    @Test
    void shouldReturnEventFromSearchWithLikeLocation() throws Exception {
        insertTestEvents();

        List<Event> events = repo.getUpcomingEvents("Location C", null, null, null);
        assertNotNull(events);
        assertEquals(1, events.size());
        assertEquals("Charlie Event", events.get(0).title());
    }

    @Test
    void shouldReturnMultipleEventsFromSearch() throws Exception {
        insertTestEvents();

        List<Event> events = repo.getUpcomingEvents("Event", null, null, null);
        assertNotNull(events);
        assertEquals(4, events.size());
    }

    @Test
    void shouldReturnNoEventsFromSearchWhenNoMatch() throws Exception {
        insertTestEvents();

        List<Event> events = repo.getUpcomingEvents("Nonexistent Event", null, null, null);
        assertNotNull(events);
        assertEquals(0, events.size());
    }

    // Test getUpcomingEvents for category filter

    @Test
    void shouldFilterEventsByCategory() throws Exception {
        insertTestEvents();

        List<Event> events = repo.getUpcomingEvents(null, 1, null, null);
        assertNotNull(events);
        assertEquals("Ongoing Event", events.get(0).title());
        assertEquals(1, events.get(0).categoryId());
    }

    @Test
    void shouldFilterEventsBySearchAndCategory() throws Exception {
        insertTestEvents();

        List<Event> events = repo.getUpcomingEvents("Event", 2, null, null);
        assertNotNull(events);
        assertEquals(1, events.size());
        assertEquals("Beta Event", events.get(0).title());
        assertEquals(2, events.get(0).categoryId());
    }

    @Test
    void shouldReturnNoEventsWhenCategoryDoesNotMatch() throws Exception {
        insertTestEvents();

        List<Event> events = repo.getUpcomingEvents(null, 999, null, null);
        assertNotNull(events);
        assertEquals(0, events.size());
    }


    // Test getUpcomingEvents for date range filter

    @Test
    void shouldFilterEventsByDateRange() throws Exception {
        insertTestEvents();

        String startDate = java.time.LocalDateTime.now().plusDays(2).toLocalDate().toString();
        String endDate = java.time.LocalDateTime.now().plusDays(3).toLocalDate().toString();

        List<Event> events = repo.getUpcomingEvents(null, null, startDate, endDate);
        assertNotNull(events);
        assertEquals(2, events.size());
        assertTrue(events.stream().anyMatch(e -> "Beta Event".equals(e.title())));
        assertTrue(events.stream().anyMatch(e -> "Charlie Event".equals(e.title())));
    }

    @Test
    void shouldFilterEventsByStartDateOnly() throws Exception {
        insertTestEvents();

        String startDate = java.time.LocalDateTime.now().plusDays(2).toLocalDate().toString();

        List<Event> events = repo.getUpcomingEvents(null, null, startDate, null);
        assertNotNull(events);
        assertEquals(10, events.size());
        assertTrue(events.stream().anyMatch(e -> "Beta Event".equals(e.title())));
        assertTrue(events.stream().anyMatch(e -> "Charlie Event".equals(e.title())));
    }

    @Test
    void shouldFilterEventsByEndDateOnly() throws Exception {
        insertTestEvents();

        String endDate = java.time.LocalDateTime.now().plusDays(2).toLocalDate().toString();

        List<Event> events = repo.getUpcomingEvents(null, null, null, endDate);
        assertNotNull(events);
        assertEquals(3, events.size());
        assertTrue(events.stream().anyMatch(e -> "Alpha Event".equals(e.title())));
        assertTrue(events.stream().anyMatch(e -> "Beta Event".equals(e.title())));
    }

    @Test
    void shouldReturnNoEventsWhenDateRangeDoesNotMatch() throws Exception {
        insertTestEvents();

        String startDate = java.time.LocalDateTime.now().plusDays(10).toLocalDate().toString();
        String endDate = java.time.LocalDateTime.now().plusDays(15).toLocalDate().toString();

        List<Event> events = repo.getUpcomingEvents(null, null, startDate, endDate);
        assertNotNull(events);
        assertEquals(0, events.size());
    }

    // Test getUpcomingEvents with combined filters

    @Test
    void shouldFilterEventsWithAllCriteria() throws Exception {
        insertTestEvents();

        String startDate = java.time.LocalDateTime.now().plusDays(1).toLocalDate().toString();
        String endDate = java.time.LocalDateTime.now().plusDays(2).toLocalDate().toString();

        List<Event> events = repo.getUpcomingEvents("Event", 2, startDate, endDate);
        assertNotNull(events);
        assertEquals(1, events.size());
        assertEquals("Beta Event", events.get(0).title());
        assertEquals(2, events.get(0).categoryId());
    }


    @Test
    void shouldFilterEventsWithCategoryAndDateRange() throws Exception {
        insertTestEvents();

        String startDate = java.time.LocalDateTime.now().plusDays(2).toLocalDate().toString();
        String endDate = java.time.LocalDateTime.now().plusDays(3).toLocalDate().toString();

        List<Event> events = repo.getUpcomingEvents(null, 2, startDate, endDate);
        assertNotNull(events);
        assertEquals(1, events.size());
        assertEquals("Beta Event", events.get(0).title());
        assertEquals(2, events.get(0).categoryId());
    }

    @Test
    void shouldReturnNoEventsWhenAllCriteriaDoNotMatch() throws Exception {
        insertTestEvents();

        String startDate = java.time.LocalDateTime.now().plusDays(10).toLocalDate().toString();
        String endDate = java.time.LocalDateTime.now().plusDays(15).toLocalDate().toString();

        List<Event> events = repo.getUpcomingEvents("NonExistent", 999, startDate, endDate);
        assertNotNull(events);
        assertEquals(0, events.size());
    }

    @Test
    void shouldHandleNullParametersGracefully() throws Exception {
        insertTestEvents();

        List<Event> events = repo.getUpcomingEvents(null, null, null, null);
        assertNotNull(events);
        // Should return all events when all parameters are null
        assertEquals(12, events.size());
    }

    // Tests for getEventAttendance method

    @Test
    void shouldGetEventAttendanceForExistingEvent() throws Exception {
        // Insert a test event
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                 "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags, capacity, rsvp_count, attendance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            stmt.setInt(1, 1001);
            stmt.setString(2, "Test Event with Attendance");
            stmt.setString(3, "A test event for attendance testing");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(6, "Test Location");
            stmt.setInt(7, 1);
            stmt.setInt(8, 4); // user_id
            stmt.setString(9, "test,attendance");
            stmt.setInt(10, 50); 
            stmt.setInt(11, 25); 
            stmt.setInt(12, 15); 
            stmt.executeUpdate();
        }

        int attendance = repo.getEventAttendance(1001);

        assertEquals(15, attendance);
    }

    @Test
    void shouldThrowExceptionWhenGettingAttendanceForNonExistentEvent() throws Exception {
        // Event does not exist
        assertThrows(UncategorizedScriptException.class, () -> {
            repo.getEventAttendance(999);
        });
    }

    @Test
    void shouldGetDefaultAttendanceOfZero() throws Exception {
        // Insert a test event (default attendance = 0)
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                 "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags, capacity, rsvp_count) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            stmt.setInt(1, 1002);
            stmt.setString(2, "Test Event with Default Attendance");
            stmt.setString(3, "A test event with default attendance");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1)));
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusDays(1).plusHours(2)));
            stmt.setString(6, "Test Location");
            stmt.setInt(7, 1);
            stmt.setInt(8, 4); // user_id
            stmt.setString(9, "test,default");
            stmt.setInt(10, 50); 
            stmt.setInt(11, 0); 
            stmt.executeUpdate();
        }

        // Test getting default attendance
        int attendance = repo.getEventAttendance(1002);

        assertEquals(0, attendance);
    }

    @Test
    void shouldIncrementAttendanceAfterCheckIn() throws Exception {
        // Insert an ongoing test event (default attendance = 0)
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                 "INSERT INTO EVENTS (event_id, title, description, date_time, end_date_time, location, category_id, user_id, tags, capacity, rsvp_count, attendance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            stmt.setInt(1, 1003);
            stmt.setString(2, "Ongoing Event for Check-in");
            stmt.setString(3, "Test event for check-in attendance increment");
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(now.minusHours(1))); // Started 1 hour ago
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(now.plusHours(1)));  // Ends in 1 hour
            stmt.setString(6, "Test Location");
            stmt.setInt(7, 1);
            stmt.setInt(8, 1); // user_id
            stmt.setString(9, "test,checkin");
            stmt.setInt(10, 50);
            stmt.setInt(11, 1); 
            stmt.setInt(12, 0); 
            stmt.executeUpdate();
        }

        // Create RSVP for the user
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                 "INSERT INTO RSVP (user_id, event_id, status, checked_in) VALUES (?, ?, ?, ?)")) {
            stmt.setInt(1, 1);
            stmt.setInt(2, 1003);
            stmt.setString(3, "going");
            stmt.setBoolean(4, false);
            stmt.executeUpdate();
        }

        // Verify initial attendance is 0
        int initialAttendance = repo.getEventAttendance(1003);
        assertEquals(0, initialAttendance);

        // Check-in the user to ongoing event
        RsvpRepository rsvpRepo = new RsvpRepositoryImpl(dataSource);
        rsvpRepo.updateCheckInStatus(1, 1003, true);

        // Verify attendance has incremented by 1
        int updatedAttendance = repo.getEventAttendance(1003);
        assertEquals(1, updatedAttendance);
    }

    @Test
    void shouldSaveThenListThenFindDeletedEventById() throws Exception {
    ensureDeletedEventsTable();

    var now = java.time.LocalDateTime.now();
    insertEvent(991, "Seed Event 991", now.plusHours(1), now.plusHours(2), "X", 1, 4, "a,b");

    repo.saveDeletedEvent(new Event.DeletedEvent(
            0,
            991,
            "organizerA",
            "adminUser",
            now.minusMinutes(5),
            "Inappropriate"
    ));

    var all = repo.listDeletedEvents();
    assertNotNull(all);
    assertFalse(all.isEmpty());

    var found = all.stream().filter(d ->
            d.eventId() == 991 &&
            "adminUser".equals(d.deletedBy()) &&
            "Inappropriate".equals(d.deletionReason())
    ).findFirst().orElse(null);

    assertNotNull(found);
    assertTrue(found.id() > 0);

    var byId = repo.findDeletedEventById(found.id());
    assertNotNull(byId);
    assertEquals(found.id(), byId.id());
    assertEquals(991, byId.eventId());
    assertEquals("organizerA", byId.organizerUsername());
    assertEquals("adminUser", byId.deletedBy());
    assertEquals("Inappropriate", byId.deletionReason());
    }

    @Test
    void shouldListDeletedEventsOrderedByDeletedAtDesc() throws Exception {
    ensureDeletedEventsTable();

    var older = java.time.LocalDateTime.now().minusHours(2);
    var newer = java.time.LocalDateTime.now().minusMinutes(10);

    insertEvent(992, "Seed 992", older.plusMinutes(1), older.plusHours(1), "Y", 1, 4, "x");
    insertEvent(993, "Seed 993", newer.plusMinutes(1), newer.plusHours(1), "Z", 1, 4, "y");

    repo.saveDeletedEvent(new Event.DeletedEvent(0, 992, "org1", "admin1", older, "spam"));
    repo.saveDeletedEvent(new Event.DeletedEvent(0, 993, "org2", "admin2", newer, "abusive"));

    var all = repo.listDeletedEvents();
    assertEquals(2, all.size());

    var first = all.get(0);
    var second = all.get(1);

    assertEquals(993, first.eventId());
    assertEquals("admin2", first.deletedBy());

    assertEquals(992, second.eventId());
    assertEquals("admin1", second.deletedBy());
    }

    @Test
    void shouldReturnNullWhenFindingMissingDeletedEvent() {
    ensureDeletedEventsTable();
    assertNull(repo.findDeletedEventById(999_999));
    }

}