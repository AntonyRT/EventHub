package au.edu.rmit.sept.webapp.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.repositories.EventRepository;

@SpringBootTest
public class FilterEventServiceTest {

    @Autowired
    private EventServiceImpl eventService;

    @MockBean
    private EventRepository eventRepository;


    // Tests for getUpcomingEvents method

    // Test getUpcomingEvents for keyword search

    @Test
    void shouldReturnFilteredEventsWhenKeywordProvided() {
        String keyword = "tech";
        Event techEvent1 = new Event(1, "Tech Conference", "Technology event", 
                                    LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                    "Tech Center", 1, 4, new HashSet<>(List.of("tech", "conference")));
        Event techEvent2 = new Event(2, "Tech Workshop", "Hands-on tech workshop", 
                                    LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(3), 
                                    "Workshop Room", 1, 5, new HashSet<>(List.of("tech", "workshop")));
        
        when(eventRepository.getUpcomingEvents(keyword, null, null, null)).thenReturn(List.of(techEvent1, techEvent2));

        Collection<Event> result = eventService.getUpcomingEvents(keyword, null, null, null    );

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(techEvent1));
        assertTrue(result.contains(techEvent2));
        verify(eventRepository, times(1)).getUpcomingEvents(keyword, null, null, null);
    }

    @Test
    void shouldReturnFilteredEventsWhenKeywordIsNull() {
        Event upcomingEvent = new Event(1, "Upcoming Event", "Description", 
                                    LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                    "Location", 1, 4, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, null, null, null)).thenReturn(List.of(upcomingEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(upcomingEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, null);
    }

    @Test
    void shouldReturnFilteredEventsWhenKeywordIsEmpty() {
        Event upcomingEvent = new Event(1, "Upcoming Event", "Description", 
                                    LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                    "Location", 1, 5, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, null, null, null)).thenReturn(List.of(upcomingEvent));

        Collection<Event> result = eventService.getUpcomingEvents("", null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(upcomingEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, null);
    }

    @Test
    void shouldReturnFilteredEventsWhenKeywordIsWhitespace() {
        Event upcomingEvent = new Event(1, "Upcoming Event", "Description", 
                                    LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                    "Location", 1, 5, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, null, null, null)).thenReturn(List.of(upcomingEvent));

        Collection<Event> result = eventService.getUpcomingEvents("   ", null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(upcomingEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, null);
    }

    @Test
    void shouldTrimKeywordBeforeSearching() {
        String keywordWithSpaces = "  conference  ";
        String trimmedKeyword = "conference";
        Event conferenceEvent = new Event(1, "Annual Conference", "Yearly event", 
                                        LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                        "Conference Hall", 1, 4, new HashSet<>());

        when(eventRepository.getUpcomingEvents(trimmedKeyword, null, null, null)).thenReturn(List.of(conferenceEvent));

        Collection<Event> result = eventService.getUpcomingEvents(keywordWithSpaces, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(conferenceEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(trimmedKeyword, null, null, null);
    }

    @Test
    void shouldReturnEmptyListWhenNoEventsMatch() {
        String keyword = "nonexistent";
        when(eventRepository.getUpcomingEvents(keyword, null, null, null)).thenReturn(List.of());

        Collection<Event> result = eventService.getUpcomingEvents(keyword, null, null, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(eventRepository, times(1)).getUpcomingEvents(keyword, null, null, null);
    }

    @Test
    void shouldHandleSpecialCharactersInKeyword() {
        String keyword = "C++ & Java";
        Event programmingEvent = new Event(1, "C++ and Java Workshop", "Programming languages", 
                                        LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                        "Lab Room", 1, 5, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(keyword, null, null, null)).thenReturn(List.of(programmingEvent));

        Collection<Event> result = eventService.getUpcomingEvents(keyword, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(programmingEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(keyword, null, null, null);
    }

    // Test getUpcomingEvents for category filtering

    @Test
    void shouldFilterEventsByCategory() {
        Integer categoryId = 2;
        Event artEvent = new Event(1, "Art Workshop", "Creative workshop", 
                                  LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                  "Art Studio", categoryId, 6, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, categoryId, null, null)).thenReturn(List.of(artEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, categoryId, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(artEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, categoryId, null, null);
    }

    @Test
    void shouldFilterEventsByCategoryAndSearch() {
        String keyword = "workshop";
        Integer categoryId = 1;
        Event techWorkshop = new Event(1, "Tech Workshop", "Technology workshop", 
                                      LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                      "Tech Lab", categoryId, 4, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(keyword, categoryId, null, null)).thenReturn(List.of(techWorkshop));

        Collection<Event> result = eventService.getUpcomingEvents(keyword, categoryId, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(techWorkshop));
        verify(eventRepository, times(1)).getUpcomingEvents(keyword, categoryId, null, null);
    }

    @Test
    void shouldIgnoreInvalidCategoryId() {
        Integer invalidCategoryId = -1;
        Event upcomingEvent = new Event(1, "Regular Event", "Standard event", 
                                       LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                       "Event Hall", 1, 5, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, null, null, null)).thenReturn(List.of(upcomingEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, invalidCategoryId, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(upcomingEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, null);
    }

    @Test
    void shouldIgnoreZeroCategoryId() {
        Integer zeroCategoryId = 0;
        Event upcomingEvent = new Event(1, "Regular Event", "Standard event", 
                                       LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                       "Event Hall", 1, 6, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, null, null, null)).thenReturn(List.of(upcomingEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, zeroCategoryId, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(upcomingEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, null);
    }

    // Test getUpcomingEvents for date range filtering

    @Test
    void shouldFilterEventsByDateRange() {
        String startDate = "2025-09-01";
        String endDate = "2025-09-30";
        Event septemberEvent = new Event(1, "September Event", "Event in September", 
                                        LocalDateTime.of(2025, 9, 15, 10, 0), 
                                        LocalDateTime.of(2025, 9, 15, 12, 0), 
                                        "Event Center", 1, 4, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, null, startDate, endDate)).thenReturn(List.of(septemberEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, null, startDate, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(septemberEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, startDate, endDate);
    }

    @Test
    void shouldFilterEventsByStartDateOnly() {
        String startDate = "2025-09-01";
        Event futureEvent = new Event(1, "Future Event", "Event after start date", 
                                     LocalDateTime.of(2025, 9, 15, 10, 0), 
                                     LocalDateTime.of(2025, 9, 15, 12, 0), 
                                     "Event Center", 1, 5, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, null, startDate, null)).thenReturn(List.of(futureEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, null, startDate, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(futureEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, startDate, null);
    }

    @Test
    void shouldFilterEventsByEndDateOnly() {
        String endDate = "2025-12-31";
        Event beforeEndEvent = new Event(1, "End Year Event", "Event before end date", 
                                        LocalDateTime.of(2025, 12, 15, 10, 0), 
                                        LocalDateTime.of(2025, 12, 15, 12, 0), 
                                        "Event Center", 1, 6, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, null, null, endDate)).thenReturn(List.of(beforeEndEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, null, null, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(beforeEndEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, endDate);
    }

    @Test
    void shouldFilterEventsWithAllCriteria() {
        String searchKeyword = "workshop";
        Integer categoryId = 1;
        String startDate = "2025-09-01";
        String endDate = "2025-09-30";
        Event filteredEvent = new Event(1, "Tech Workshop", "September tech workshop", 
                                       LocalDateTime.of(2025, 9, 15, 10, 0), 
                                       LocalDateTime.of(2025, 9, 15, 12, 0), 
                                       "Tech Lab", categoryId, 4, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(searchKeyword, categoryId, startDate, endDate))
                .thenReturn(List.of(filteredEvent));

        Collection<Event> result = eventService.getUpcomingEvents(searchKeyword, categoryId, startDate, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(filteredEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(searchKeyword, categoryId, startDate, endDate);
    }

    @Test
    void shouldIgnoreInvalidDateFormats() {
        String invalidStartDate = "invalid-date";
        String invalidEndDate = "also-invalid";
        Event upcomingEvent = new Event(1, "Regular Event", "Standard event", 
                                       LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                       "Event Hall", 1, 5, new HashSet<>());

        when(eventRepository.getUpcomingEvents(null, null, null, null)).thenReturn(List.of(upcomingEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, null, invalidStartDate, invalidEndDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(upcomingEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, null);
    }

    @Test
    void shouldIgnoreEmptyDateStrings() {
        String emptyStartDate = "";
        String emptyEndDate = "";
        Event upcomingEvent = new Event(1, "Regular Event", "Standard event", 
                                       LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                       "Event Hall", 1, 6, new HashSet<>());

        when(eventRepository.getUpcomingEvents(null, null, null, null)).thenReturn(List.of(upcomingEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, null, emptyStartDate, emptyEndDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(upcomingEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, null);
    }

    @Test
    void shouldIgnoreWhitespaceOnlyDateStrings() {
        String whitespaceStartDate = "   ";
        String whitespaceEndDate = "\t\n  ";
        Event upcomingEvent = new Event(1, "Regular Event", "Standard event", 
                                       LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                       "Event Hall", 1, 4, new HashSet<>());

        when(eventRepository.getUpcomingEvents(null, null, null, null)).thenReturn(List.of(upcomingEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, null, whitespaceStartDate, whitespaceEndDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(upcomingEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, null, null);
    }

    @Test
    void shouldTrimDateStringsBeforeFiltering() {
        String startDateWithSpaces = "  2025-09-01  ";
        String endDateWithSpaces = "\t2025-09-30\n";
        String trimmedStartDate = "2025-09-01";
        String trimmedEndDate = "2025-09-30";
        Event filteredEvent = new Event(1, "September Event", "Event in September", 
                                       LocalDateTime.of(2025, 9, 15, 10, 0), 
                                       LocalDateTime.of(2025, 9, 15, 12, 0), 
                                       "Event Center", 1, 5, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, null, trimmedStartDate, trimmedEndDate))
                .thenReturn(List.of(filteredEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, null, startDateWithSpaces, endDateWithSpaces);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(filteredEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, null, trimmedStartDate, trimmedEndDate);
    }

    // Test getUpcomingEvents combining all parameters

    @Test
    void shouldReturnEmptyListWhenNoEventsMatchFilters() {
        String keyword = "nonexistent";
        Integer categoryId = 999;
        String startDate = "2025-09-01";
        String endDate = "2025-09-30";
        
        when(eventRepository.getUpcomingEvents(keyword, categoryId, startDate, endDate)).thenReturn(List.of());

        Collection<Event> result = eventService.getUpcomingEvents(keyword, categoryId, startDate, endDate);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(eventRepository, times(1)).getUpcomingEvents(keyword, categoryId, startDate, endDate);
    }

    @Test
    void shouldFilterEventsByKeywordAndCategory() {
        String keyword = "workshop";
        Integer categoryId = 2;
        Event artWorkshop = new Event(1, "Art Workshop", "Creative workshop for artists", 
                                     LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
                                     "Art Studio", categoryId, 4, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(keyword, categoryId, null, null)).thenReturn(List.of(artWorkshop));

        Collection<Event> result = eventService.getUpcomingEvents(keyword, categoryId, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(artWorkshop));
        verify(eventRepository, times(1)).getUpcomingEvents(keyword, categoryId, null, null);
    }

    @Test
    void shouldFilterEventsByKeywordAndDateRange() {
        String keyword = "conference";
        String startDate = "2025-09-01";
        String endDate = "2025-09-30";
        Event septemberConference = new Event(1, "Tech Conference", "Technology conference in September", 
                                             LocalDateTime.of(2025, 9, 15, 10, 0), 
                                             LocalDateTime.of(2025, 9, 15, 17, 0), 
                                             "Convention Center", 1, 5, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(keyword, null, startDate, endDate)).thenReturn(List.of(septemberConference));

        Collection<Event> result = eventService.getUpcomingEvents(keyword, null, startDate, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(septemberConference));
        verify(eventRepository, times(1)).getUpcomingEvents(keyword, null, startDate, endDate);
    }

    @Test
    void shouldFilterEventsByCategoryAndDateRange() {
        Integer categoryId = 3;
        String startDate = "2025-10-01";
        String endDate = "2025-10-31";
        Event octoberSportsEvent = new Event(1, "Marathon", "City marathon in October", 
                                            LocalDateTime.of(2025, 10, 15, 8, 0), 
                                            LocalDateTime.of(2025, 10, 15, 14, 0), 
                                            "City Center", categoryId, 6, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(null, categoryId, startDate, endDate)).thenReturn(List.of(octoberSportsEvent));

        Collection<Event> result = eventService.getUpcomingEvents(null, categoryId, startDate, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(octoberSportsEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(null, categoryId, startDate, endDate);
    }

    @Test
    void shouldFilterEventsByKeywordCategoryAndStartDate() {
        String keyword = "music";
        Integer categoryId = 4;
        String startDate = "2025-11-01";
        Event musicFestival = new Event(1, "Music Festival", "Annual music festival", 
                                       LocalDateTime.of(2025, 11, 20, 18, 0), 
                                       LocalDateTime.of(2025, 11, 20, 23, 0), 
                                       "Festival Grounds", categoryId, 4, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(keyword, categoryId, startDate, null)).thenReturn(List.of(musicFestival));

        Collection<Event> result = eventService.getUpcomingEvents(keyword, categoryId, startDate, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(musicFestival));
        verify(eventRepository, times(1)).getUpcomingEvents(keyword, categoryId, startDate, null);
    }

    @Test
    void shouldFilterEventsByKeywordCategoryAndEndDate() {
        String keyword = "workshop";
        Integer categoryId = 1;
        String endDate = "2025-12-31";
        Event yearEndWorkshop = new Event(1, "Year End Workshop", "Final workshop of the year", 
                                         LocalDateTime.of(2025, 12, 20, 14, 0), 
                                         LocalDateTime.of(2025, 12, 20, 17, 0), 
                                         "Training Room", categoryId, 5, new HashSet<>());
        
        when(eventRepository.getUpcomingEvents(keyword, categoryId, null, endDate)).thenReturn(List.of(yearEndWorkshop));

        Collection<Event> result = eventService.getUpcomingEvents(keyword, categoryId, null, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(yearEndWorkshop));
        verify(eventRepository, times(1)).getUpcomingEvents(keyword, categoryId, null, endDate);
    }


    @Test
    void shouldFilterEventsUsingAllFiltersSimultaneously() {
        String searchKeyword = "technology";
        Integer categoryId = 1;
        String startDate = "2025-09-01";
        String endDate = "2025-09-30";
        
        Event techConferenceEvent = new Event(1, "Technology Conference 2025", 
                                            "Annual technology conference featuring latest innovations", 
                                            LocalDateTime.of(2025, 9, 10, 9, 0), 
                                            LocalDateTime.of(2025, 9, 10, 17, 0), 
                                            "Convention Center Hall A", categoryId, 4,
                                            new HashSet<>(List.of("technology", "conference", "innovation")));
        
        Event techWorkshopEvent = new Event(2, "Advanced Technology Workshop", 
                                        "Hands-on technology workshop for professionals", 
                                        LocalDateTime.of(2025, 9, 25, 14, 0), 
                                        LocalDateTime.of(2025, 9, 25, 18, 0), 
                                        "Tech Lab Building 5", categoryId, 5,
                                        new HashSet<>(List.of("technology", "workshop", "hands-on")));
        
        when(eventRepository.getUpcomingEvents(searchKeyword, categoryId, startDate, endDate))
                .thenReturn(List.of(techConferenceEvent, techWorkshopEvent));

        Collection<Event> result = eventService.getUpcomingEvents(searchKeyword, categoryId, startDate, endDate);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(techConferenceEvent));
        assertTrue(result.contains(techWorkshopEvent));
        verify(eventRepository, times(1)).getUpcomingEvents(searchKeyword, categoryId, startDate, endDate);
    }
    
}
