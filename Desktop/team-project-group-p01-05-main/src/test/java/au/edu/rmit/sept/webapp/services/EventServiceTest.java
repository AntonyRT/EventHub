package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.forms.EventForm;
import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.repositories.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;

import au.edu.rmit.sept.webapp.models.Event.DeletedEvent;

import au.edu.rmit.sept.webapp.services.FlexmarkSanitizingRenderer;
import au.edu.rmit.sept.webapp.services.EventServiceImpl;

@SpringBootTest
public class EventServiceTest {

  @MockBean private FlexmarkSanitizingRenderer aboutMarkdownRenderer;

    private LocalDateTime start, end;

    @BeforeEach
    void init() {
        start = LocalDateTime.now().plusDays(3).withHour(10).withMinute(0);
        end = start.plusHours(2);
    }

    @Autowired
    private EventServiceImpl eventService;

    @MockBean
    private EventRepository eventRepository;

    @Test
    void shouldReturnEventsFromRepository() {
        Event event = new Event(
                1,
                "Engineering Expo 2025",
                "A showcase of innovative engineering projects and technologies.",
                LocalDateTime.of(2025, 9, 15, 10, 0),
                LocalDateTime.of(2025, 9, 15, 17, 0),
                "Storey Hall, RMIT University",
                1, 4,
                new HashSet<>(List.of("engineering", "expo", "technology", "innovation"))
        );

        when(eventRepository.getUpcomingEvents(null, null, null, null)).thenReturn(List.of(event));

        Collection<Event> result = eventService.getUpcomingEvents(null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(event));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, null);
    }

    // VALIDATION TESTS FOR CREATE EVENT FORM
    @Test
    void shouldAcceptFormWhenAllInformationValid() {
        LocalDateTime start = LocalDateTime.now().plusDays(10).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                "MATRIX - Leet Code Workshop",
                "Interactive leet code workshop for all levels.",
                start,
                end,
                "Building 10.08.26, RMIT University",
                1, 4,
                new HashSet<>(List.of("tech", "annual"))
        );

        assertEquals("Success: Event created", result);
        verify(eventRepository, times(1)).createEvent(any(Event.class));
    }

    @Test
    void shouldAcceptFormWithoutOptionalInfo() {
        LocalDateTime start = LocalDateTime.now().plusDays(5).withHour(9).withMinute(0);
        LocalDateTime end = start.plusHours(8);

        String result = eventService.createEvent(
                "MATRIX - Leet Code Workshop",
                null, // description optional
                start,
                end,
                "Building 10.08.26, RMIT University",
                1, 5,
                null // tags optional
        );

        assertEquals("Success: Event created", result);
        verify(eventRepository, times(1)).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenEmptyTitle() {
        LocalDateTime start = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                "", // empty title
                "Short desc",
                start,
                end,
                "Building 10.08.26, RMIT University",
                1, 6,
                new HashSet<>(List.of("tech"))
        );

        assertEquals("Error: Fields left blank", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenTitleTooShort() {
        LocalDateTime start = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                "ab", // title too short (< 3 characters)
                "Short desc",
                start,
                end,
                "Building 10.08.26, RMIT University",
                1, 4,
                new HashSet<>(List.of("tech"))
        );

        assertEquals("Error: Invalid title - too short", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenNullTitle() {
        LocalDateTime start = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                null, // null title
                "Short desc",
                start,
                end,
                "Building 10.08.26, RMIT University",
                1, 5,
                new HashSet<>(List.of("tech"))
        );

        assertEquals("Error: Fields left blank", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenInvalidDescription() {
        String longDesc = "a".repeat(501);
        LocalDateTime start = LocalDateTime.now().plusDays(3).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                "RMIT Open Day",
                longDesc, // too long
                start,
                end,
                "RMIT University",
                1, 6,
                new HashSet<>(List.of("edu"))
        );

        assertEquals("Error: Invalid description - too long", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenInvalidStartDate() {
        LocalDateTime start = LocalDateTime.now().minusDays(1).withHour(10).withMinute(0);
        LocalDateTime end = LocalDateTime.now().plusDays(1).withHour(12).withMinute(0);

        String result = eventService.createEvent(
                "RMIT S.T.E.M Networking Event",
                "Networking event",
                start,
                end,
                "RMIT Building 10",
                1, 4,
                new HashSet<>(List.of("network"))
        );

        assertEquals("Error: Start time cannot be in the past", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenInvalidEndDate() {
        LocalDateTime start = LocalDateTime.now().plusDays(5).withHour(10).withMinute(0);
        LocalDateTime end = start.minusDays(1); // before start

        String result = eventService.createEvent(
                "Conference",
                "Tech conference",
                start,
                end,
                "RMIT Building 10",
                1, 5,
                new HashSet<>(List.of("conf"))
        );

        assertEquals("Error: End time cannot be before start time", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenInvalidLocation() {
        LocalDateTime start = LocalDateTime.now().plusDays(7).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                "RMIT MATRIX Hackathon",
                "Coding event",
                start,
                end,
                "", // invalid location
                1, 6,
                new HashSet<>(List.of("code"))
        );

        assertEquals("Error: Fields left blank", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenNullLocation() {
        LocalDateTime start = LocalDateTime.now().plusDays(7).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                "RMIT MATRIX Hackathon",
                "Coding event",
                start,
                end,
                null, // null location
                1, 4,
                new HashSet<>(List.of("code"))
        );

        assertEquals("Error: Fields left blank", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenInvalidCategory() {
        LocalDateTime start = LocalDateTime.now().plusDays(15).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                "MATRIX - Leet Code Workshop",
                "Interactive leet code workshop for all levels.",
                start,
                end,
                "Building 10.08.26, RMIT University",
                0, // invalid category
                5,
                new HashSet<>(List.of("coding"))
        );

        assertEquals("Error: Fields left blank", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenNegativeCategory() {
        LocalDateTime start = LocalDateTime.now().plusDays(15).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                "MATRIX - Leet Code Workshop",
                "Interactive leet code workshop for all levels.",
                start,
                end,
                "Building 10.08.26, RMIT University",
                -1, // negative category
                4,
                new HashSet<>(List.of("coding"))
        );

        assertEquals("Error: Fields left blank", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenNullStartTime() {
        LocalDateTime end = LocalDateTime.now().plusDays(1).plusHours(2);

        String result = eventService.createEvent(
                "Valid Title",
                "Valid description",
                null, // null start time
                end,
                "Valid Location",
                1,
                5,
                new HashSet<>(List.of("tech"))
        );

        assertEquals("Error: Fields left blank", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenNullEndTime() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);

        String result = eventService.createEvent(
                "Valid Title",
                "Valid description",
                start,
                null, // null end time
                "Valid Location",
                1,
                6,
                new HashSet<>(List.of("tech"))
        );

        assertEquals("Error: Fields left blank", result);
        verify(eventRepository, never()).createEvent(any(Event.class));
    }

    @Test
    void shouldRejectFormWhenDuplicateTags() {
        LocalDateTime start = LocalDateTime.now().plusDays(5).withHour(10).withMinute(0);
        LocalDateTime end = start.plusHours(2);

        String result = eventService.createEvent(
                "Valid Title",
                "Valid description",
                start,
                end,
                "Valid Location",
                1,
                4,
                new HashSet<>(List.of("tech", "tech")) 
        );

        assertEquals("Success: Event created", result); 
        verify(eventRepository, times(1)).createEvent(any(Event.class));
    }

    @Test
    void shouldReturnEventByIdFromRepository() {
        Event event = new Event(
                1,
                "Engineering Expo 2025",
                "A showcase of innovative engineering projects and technologies.",
                LocalDateTime.of(2025, 9, 15, 10, 0),
                LocalDateTime.of(2025, 9, 15, 17, 0),
                "Storey Hall, RMIT University",
                1,
                4,
                new HashSet<>(List.of("engineering", "expo", "technology", "innovation"))
        );

        when(eventRepository.findById(1)).thenReturn(event);

        // when
        Event result = eventService.getEventById(1);

        // then
        assertNotNull(result);
        assertEquals(event, result);
        assertEquals(1, result.eventId());
        assertEquals("Engineering Expo 2025", result.title());
        verify(eventRepository, times(1)).findById(1);
    }

    @Test
    void shouldReturnNullWhenEventNotFound() {
        when(eventRepository.findById(999)).thenReturn(null);

        // when
        Event result = eventService.getEventById(999);

        // then
        assertNull(result);
        verify(eventRepository, times(1)).findById(999);
    }

    @Test
    void shouldCalculateRemainingSpotsWhenEventExists() {
        // Given: Event with capacity 50 and 47 RSVPs
        Event event = new Event(
                1,
                "Engineering Expo 2025",
                "A showcase of innovative engineering projects and technologies.",
                LocalDateTime.of(2025, 9, 15, 10, 0),
                LocalDateTime.of(2025, 9, 15, 17, 0),
                "Storey Hall, RMIT University",
                1,
                4,
                new HashSet<>(List.of("engineering", "expo", "technology", "innovation"))
        );

        when(eventRepository.findById(1)).thenReturn(event);
        when(eventRepository.getRsvpCount(1)).thenReturn(47);
        when(eventRepository.getCapacity(1)).thenReturn(50);

        // when
        int remainingSpots = eventService.calculateRemainingSpots(1);

        // then
        assertEquals(3, remainingSpots); // 50 - 47 = 3
        verify(eventRepository, times(1)).findById(1);
        verify(eventRepository, times(1)).getRsvpCount(1);
        verify(eventRepository, times(1)).getCapacity(1);
    }

    @Test
    void shouldReturnZeroWhenEventIsFull() {
        // Given: Event with capacity 50 and 50 RSVPs (full)
        Event event = new Event(
                1,
                "Engineering Expo 2025",
                "A showcase of innovative engineering projects and technologies.",
                LocalDateTime.of(2025, 9, 15, 10, 0),
                LocalDateTime.of(2025, 9, 15, 17, 0),
                "Storey Hall, RMIT University",
                1,
                4,
                new HashSet<>(List.of("engineering", "expo", "technology", "innovation"))
        );

        when(eventRepository.findById(1)).thenReturn(event);
        when(eventRepository.getRsvpCount(1)).thenReturn(50);
        when(eventRepository.getCapacity(1)).thenReturn(50);

        // when
        int remainingSpots = eventService.calculateRemainingSpots(1);

        // then
        assertEquals(0, remainingSpots); // 50 - 50 = 0
        verify(eventRepository, times(1)).findById(1);
        verify(eventRepository, times(1)).getRsvpCount(1);
        verify(eventRepository, times(1)).getCapacity(1);
    }

    @Test
    void shouldReturnZeroWhenOverbooked() {
        // Given: Event with capacity 50 and 55 RSVPs (overbooked)
        Event event = new Event(
                1,
                "Engineering Expo 2025",
                "A showcase of innovative engineering projects and technologies.",
                LocalDateTime.of(2025, 9, 15, 10, 0),
                LocalDateTime.of(2025, 9, 15, 17, 0),
                "Storey Hall, RMIT University",
                1,
                5,
                new HashSet<>(List.of("engineering", "expo", "technology", "innovation"))
        );

        when(eventRepository.findById(1)).thenReturn(event);
        when(eventRepository.getRsvpCount(1)).thenReturn(55);
        when(eventRepository.getCapacity(1)).thenReturn(50);

        // when
        int remainingSpots = eventService.calculateRemainingSpots(1);

        // then
        assertEquals(0, remainingSpots); // Clamped to 0 when over capacity (50 - 55 = -5, clamped to 0)
        verify(eventRepository, times(1)).findById(1);
        verify(eventRepository, times(1)).getRsvpCount(1);
        verify(eventRepository, times(1)).getCapacity(1);
    }

    @Test
    void shouldThrowExceptionWhenEventNotFound() {
        // Given: Event doesn't exist
        when(eventRepository.findById(999)).thenReturn(null);

        // when & then
        assertThrows(IllegalArgumentException.class, () -> {
            eventService.calculateRemainingSpots(999);
        });
        
        verify(eventRepository, times(1)).findById(999);
        verify(eventRepository, never()).getRsvpCount(anyInt());
        verify(eventRepository, never()).getCapacity(anyInt());
    }

    @Test
    void shouldReturnTrueWhenRsvpDeadlineHasPassed() {
        // Given: Event exists and RSVP deadline is in the past
        Event event = new Event(
                1,
                "Engineering Expo 2025",
                "A showcase of innovative engineering projects and technologies.",
                LocalDateTime.of(2025, 9, 15, 10, 0),
                LocalDateTime.of(2025, 9, 15, 17, 0),
                "Storey Hall, RMIT University",
                1,
                6,
                new HashSet<>(List.of("engineering", "expo", "technology", "innovation"))
        );

        LocalDateTime pastDeadline = LocalDateTime.now().minusDays(1); // Yesterday

        when(eventRepository.findById(1)).thenReturn(event);
        when(eventRepository.getRsvpDeadline(1)).thenReturn(pastDeadline);

        // when
        boolean isRsvpClosed = eventService.isRsvpClosed(1);

        // then
        assertTrue(isRsvpClosed);
        verify(eventRepository, times(1)).findById(1);
        verify(eventRepository, times(1)).getRsvpDeadline(1);
    }

    @Test
    void shouldReturnFalseWhenRsvpDeadlineIsInFuture() {
        // Given: Event exists and RSVP deadline is in the future
        Event event = new Event(
                1,
                "Engineering Expo 2025",
                "A showcase of innovative engineering projects and technologies.",
                LocalDateTime.of(2025, 9, 15, 10, 0),
                LocalDateTime.of(2025, 9, 15, 17, 0),
                "Storey Hall, RMIT University",
                1,
                4,
                new HashSet<>(List.of("engineering", "expo", "technology", "innovation"))
        );

        LocalDateTime futureDeadline = LocalDateTime.now().plusDays(1); // Tomorrow

        when(eventRepository.findById(1)).thenReturn(event);
        when(eventRepository.getRsvpDeadline(1)).thenReturn(futureDeadline);

        // when
        boolean isRsvpClosed = eventService.isRsvpClosed(1);

        // then
        assertFalse(isRsvpClosed);
        verify(eventRepository, times(1)).findById(1);
        verify(eventRepository, times(1)).getRsvpDeadline(1);
    }

    @Test
    void shouldReturnTrueWhenRsvpDeadlineIsExactlyNow() {
        // Given: Event exists and RSVP deadline is exactly now (should be considered closed)
        Event event = new Event(
                1,
                "Engineering Expo 2025",
                "A showcase of innovative engineering projects and technologies.",
                LocalDateTime.of(2025, 9, 15, 10, 0),
                LocalDateTime.of(2025, 9, 15, 17, 0),
                "Storey Hall, RMIT University",
                1,
                5,
                new HashSet<>(List.of("engineering", "expo", "technology", "innovation"))
        );

        LocalDateTime nowDeadline = LocalDateTime.now();

        when(eventRepository.findById(1)).thenReturn(event);
        when(eventRepository.getRsvpDeadline(1)).thenReturn(nowDeadline);

        // when
        boolean isRsvpClosed = eventService.isRsvpClosed(1);

        // then
        assertTrue(isRsvpClosed); // Deadline has passed, RSVP should be closed
        verify(eventRepository, times(1)).findById(1);
        verify(eventRepository, times(1)).getRsvpDeadline(1);
    }

    @Test
    void shouldThrowExceptionWhenEventNotFoundForRsvpCheck() {
        // Given: Event doesn't exist
        when(eventRepository.findById(999)).thenReturn(null);

        // when & then
        assertThrows(IllegalArgumentException.class, () -> {
            eventService.isRsvpClosed(999);
        });
        
        verify(eventRepository, times(1)).findById(999);
        verify(eventRepository, never()).getRsvpDeadline(anyInt());
    }

    @Test
    void shouldUpdateEventSuccessfully() {
        // Given: existing event in repository
        Event existingEvent = new Event(
                1,
                "Old Title",
                "Old Description",
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now().plusDays(5).plusHours(2),
                "Old Location",
                1,
                6,
                new HashSet<>(List.of("oldTag"))
        );
        when(eventRepository.findById(1)).thenReturn(existingEvent);

        // EventForm to update
        EventForm form = new EventForm();
        form.setEventId(1);
        form.setTitle("New Title");
        form.setDescription("New Description");
        form.setDateTime(LocalDateTime.now().plusDays(6));
        form.setEndDateTime(LocalDateTime.now().plusDays(6).plusHours(3));
        form.setLocation("New Location");
        form.setCategoryId(2);
        form.setTags(List.of("newTag", "anotherTag"));

        // When
        String result = eventService.updateEvent(form);

        // Then
        assertEquals("Success: Event updated", result);

        // Verify repository update was called with correct Event
        verify(eventRepository, times(1)).updateEvent(argThat(event ->
                event.eventId() == 1 &&
                event.title().equals("New Title") &&
                event.description().equals("New Description") &&
                event.location().equals("New Location") &&
                event.categoryId() == 2 &&
                event.tags().contains("newTag") &&
                event.tags().contains("anotherTag")
        ));
    }

    @Test
    void shouldReturnErrorWhenEventDoesNotExist() {
        // Given: no event exists
        when(eventRepository.findById(999)).thenReturn(null);

        EventForm form = new EventForm();
        form.setEventId(999);
        form.setTitle("Title");
        form.setDescription("Desc");
        form.setDateTime(LocalDateTime.now().plusDays(1));
        form.setEndDateTime(LocalDateTime.now().plusDays(1).plusHours(1));
        form.setLocation("Location");
        form.setCategoryId(1);
        form.setTags(List.of("tag1"));

        // When
        String result = eventService.updateEvent(form);

        // Then
        assertEquals("Error: Event not found", result);

        // Verify repository update was never called
        verify(eventRepository, never()).updateEvent(any());
    }

    @Test
    void shouldReturnErrorWhenValidationFailsDuringUpdate() {
        // Given: existing event in repository
        Event existingEvent = new Event(
                1,
                "Old Title",
                "Old Description",
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now().plusDays(5).plusHours(2),
                "Old Location",
                1,
                4,
                new HashSet<>(List.of("oldTag"))
        );
        when(eventRepository.findById(1)).thenReturn(existingEvent);

        // EventForm with invalid data (empty title)
        EventForm form = new EventForm();
        form.setEventId(1);
        form.setTitle(""); // invalid - empty title
        form.setDescription("Desc");
        form.setDateTime(LocalDateTime.now().plusDays(6));
        form.setEndDateTime(LocalDateTime.now().plusDays(6).plusHours(3));
        form.setLocation("Location");
        form.setCategoryId(1);
        form.setTags(List.of("tag1"));

        // When
        String result = eventService.updateEvent(form);

        // Then
        assertEquals("Error: Fields left blank", result);

        // Verify repository update was never called
        verify(eventRepository, never()).updateEvent(any());
    }

    @Test
    void shouldReturnErrorWhenTitleTooShortDuringUpdate() {
        // Given: existing event in repository
        Event existingEvent = new Event(
                1,
                "Old Title",
                "Old Description",
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now().plusDays(5).plusHours(2),
                "Old Location",
                1,
                5,
                new HashSet<>(List.of("oldTag"))
        );
        when(eventRepository.findById(1)).thenReturn(existingEvent);

        // EventForm with invalid data (title too short)
        EventForm form = new EventForm();
        form.setEventId(1);
        form.setTitle("ab"); // invalid - title too short
        form.setDescription("Desc");
        form.setDateTime(LocalDateTime.now().plusDays(6));
        form.setEndDateTime(LocalDateTime.now().plusDays(6).plusHours(3));
        form.setLocation("Location");
        form.setCategoryId(1);
        form.setTags(List.of("tag1"));

        // When
        String result = eventService.updateEvent(form);

        // Then
        assertEquals("Error: Invalid title - too short", result);

        // Verify repository update was never called
        verify(eventRepository, never()).updateEvent(any());
    }

    @Test
    void listAllEvents_returnsRepoData() {
        var e1 = new Event(1, "Past", "d",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().minusDays(1).plusHours(2),
                "Loc A", 1, 4, new HashSet<>());
        var e2 = new Event(2, "Future", "d",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Loc B", 2, 5, new HashSet<>());

        when(eventRepository.listAllEvents()).thenReturn(List.of(e1, e2));

        Collection<Event> all = eventService.listAllEvents();

        assertNotNull(all);
        assertEquals(2, all.size());
        assertTrue(all.containsAll(List.of(e1, e2)));
        verify(eventRepository, times(1)).listAllEvents();
        verifyNoMoreInteractions(eventRepository);
    }

    @Test
    void listAllEvents_returnsEmpty_whenRepoEmpty() {
        when(eventRepository.listAllEvents()).thenReturn(List.of());

        Collection<Event> all = eventService.listAllEvents();

        assertNotNull(all);
        assertTrue(all.isEmpty());
        verify(eventRepository, times(1)).listAllEvents();
        verifyNoMoreInteractions(eventRepository);
    }

    @Test
    void shouldListAllEventsWithSortingAndPagination() {
        // Given: Mock repository returns events
        List<Event> mockEvents = List.of(
            new Event(1, "Event A", "Description A", LocalDateTime.now(), LocalDateTime.now().plusHours(2), "Location A", 1, 4, new HashSet<>()),
            new Event(2, "Event B", "Description B", LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), "Location B", 2, 5, new HashSet<>())
        );

        when(eventRepository.listAllEventsWithSortingAndPagination("title", "ASC", 1, 10))
            .thenReturn(mockEvents);

        // When: Service method is called
        Collection<Event> result = eventService.listAllEventsWithSortingAndPagination("title", "ASC", 1, 10);

        // Then: Repository method is called with correct parameters
        verify(eventRepository, times(1)).listAllEventsWithSortingAndPagination("title", "ASC", 1, 10);
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void shouldThrowExceptionForInvalidPageNumber() {
        // When & Then: Should throw exception for page < 1
        assertThrows(IllegalArgumentException.class, () -> {
            eventService.listAllEventsWithSortingAndPagination("title", "ASC", 0, 10);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            eventService.listAllEventsWithSortingAndPagination("title", "ASC", -1, 10);
        });

        // Verify repository is not called
        verifyNoInteractions(eventRepository);
    }

    @Test
    void shouldThrowExceptionForInvalidPageSize() {
        // When & Then: Should throw exception for pageSize < 1
        assertThrows(IllegalArgumentException.class, () -> {
            eventService.listAllEventsWithSortingAndPagination("title", "ASC", 1, 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            eventService.listAllEventsWithSortingAndPagination("title", "ASC", 1, -1);
        });

        // Verify repository is not called
        verifyNoInteractions(eventRepository);
    }

    @Test
    void shouldHandleValidPaginationParameters() {
        // Given: Mock repository returns events
        List<Event> mockEvents = List.of(
            new Event(1, "Event A", "Description A", LocalDateTime.now(), LocalDateTime.now().plusHours(2), "Location A", 1, 4, new HashSet<>())
        );

        when(eventRepository.listAllEventsWithSortingAndPagination("date_time", "DESC", 2, 5))
            .thenReturn(mockEvents);

        // When: Service method is called with valid parameters
        Collection<Event> result = eventService.listAllEventsWithSortingAndPagination("date_time", "DESC", 2, 5);

        // Then: Repository method is called with correct parameters
        verify(eventRepository, times(1)).listAllEventsWithSortingAndPagination("date_time", "DESC", 2, 5);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // DELETE EVENT TESTS
    @Test
    void shouldDeleteEventSuccessfully() {
        // Given: existing event in repository
        Event existingEvent = new Event(
                1,
                "Event to Delete",
                "Description",
                LocalDateTime.now().plusDays(5),
                LocalDateTime.now().plusDays(5).plusHours(2),
                "Location",
                1,
                5,
                new HashSet<>(List.of("tag"))
        );
        when(eventRepository.findById(1)).thenReturn(existingEvent);

        // When
        String result = eventService.deleteEvent(1);

        // Then
        assertEquals("Success: Event deleted", result);
        verify(eventRepository, times(1)).findById(1);
        verify(eventRepository, times(1)).deleteEvent(1);
    }

    @Test
    void shouldReturnErrorWhenDeletingNonExistentEvent() {
        // Given: no event exists
        when(eventRepository.findById(999)).thenReturn(null);

        // When
        String result = eventService.deleteEvent(999);

        // Then
        assertEquals("Error: Event not found", result);
        verify(eventRepository, times(1)).findById(999);
        verify(eventRepository, never()).deleteEvent(anyInt());
    }

    @Test
    void shouldReturnErrorWhenDeletingWithInvalidEventId() {
        // Given: invalid event ID
        when(eventRepository.findById(0)).thenReturn(null);

        // When
        String result = eventService.deleteEvent(0);

        // Then
        assertEquals("Error: Event not found", result);
        verify(eventRepository, times(1)).findById(0);
        verify(eventRepository, never()).deleteEvent(anyInt());
    }

    

    @Test
    void createEvent_storesRawMarkdown_descriptionUnchanged() {
        String md = "# Title\n**bold** text";

        String result = eventService.createEvent(
                "MD Event", md, start, end, "Loc", 1, 4, new HashSet<>(List.of("tag"))
        );

        assertEquals("Success: Event created", result);
        verify(eventRepository).createEvent(argThat(e -> e.description().equals(md)));
        verifyNoInteractions(aboutMarkdownRenderer);
    }

    @Test
    void updateEvent_storesRawMarkdown_descriptionUnchanged() {
        Event existing = new Event(42, "Old", "Old desc", start, end, "Loc", 1, 5, new HashSet<>());
        when(eventRepository.findById(42)).thenReturn(existing);

        EventForm form = new EventForm();
        form.setEventId(42);
        form.setTitle("New");
        form.setDescription("**bold** _italics_");
        form.setDateTime(start.plusDays(1));
        form.setEndDateTime(start.plusDays(1).plusHours(1));
        form.setLocation("New Loc");
        form.setCategoryId(2);
        form.setTags(List.of("a","b"));

        String result = eventService.updateEvent(form);

        assertEquals("Success: Event updated", result);
        verify(eventRepository).updateEvent(argThat(e ->
                e.eventId() == 42 && e.description().equals("**bold** _italics_")
        ));
        verifyNoInteractions(aboutMarkdownRenderer);
    }

    @Test
    void getRenderedAbout_rendersMarkdownToSafeHtml() {
        String md = "**bold** <script>alert(1)</script>";
        Event stored = new Event(7, "T", md, start, end, "Loc", 1, 4, new HashSet<>());
        when(eventRepository.findById(7)).thenReturn(stored);
        when(aboutMarkdownRenderer.toSafeHtml(md)).thenReturn("<p><strong>bold</strong></p>");


        String html = eventService.getRenderedAbout(7);

        assertEquals("<p><strong>bold</strong></p>", html);
        verify(aboutMarkdownRenderer).toSafeHtml(md);
    }


    @Test
    void getRenderedAbout_returnsEmptyString_whenNoDescription() {
        Event stored = new Event(9, "T", null, start, end, "Loc", 1, 5, new HashSet<>());
        when(eventRepository.findById(9)).thenReturn(stored);

        when(aboutMarkdownRenderer.toSafeHtml("")).thenReturn("");

        String html = eventService.getRenderedAbout(9);

        assertEquals("", html);
        verify(aboutMarkdownRenderer).toSafeHtml("");
    }

    @Test
    void getRenderedAbout_throwsForMissingEvent() {
        when(eventRepository.findById(999)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> eventService.getRenderedAbout(999));
        verifyNoInteractions(aboutMarkdownRenderer);
    }

    @Test
    void shouldDeleteEventWithAudit() {
        var now = java.time.LocalDateTime.now().plusDays(1);
        Event ev = new Event(77, "ToDelete", "desc", now, now.plusHours(2), "Loc", 1, new java.util.HashSet<>());

        when(eventRepository.findById(77)).thenReturn(ev);

        eventService.deleteEventWithAudit(77, "adminUser", "Inappropriate");

        verify(eventRepository).saveDeletedEvent(argThat((DeletedEvent d) ->
            d.eventId() == 77 &&
            "adminUser".equals(d.deletedBy()) &&
            "Inappropriate".equals(d.deletionReason())
        ));

        verify(eventRepository).deleteEvent(77);
    }
}


