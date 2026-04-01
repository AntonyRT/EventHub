package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.services.EventService;
import au.edu.rmit.sept.webapp.services.RsvpService;
import au.edu.rmit.sept.webapp.services.CategoryService;
import au.edu.rmit.sept.webapp.services.FeedbackService;
import au.edu.rmit.sept.webapp.repositories.UserRepository;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.hamcrest.Matchers.*;


@SpringBootTest
@AutoConfigureMockMvc
public class EventsControllerTest {
    private static String URL = "/events";

    @Autowired
    private MockMvc mvc;

    @MockBean
    EventService service;

    @MockBean
    RsvpService rsvpService;

    @MockBean
    CategoryService categoryService;

    @MockBean
    FeedbackService feedbackService;

    @MockBean
    UserRepository userRepository;

    // Tests for displayEvent function

    @Test
    void shouldUseCorrectTemplateForEventList() throws Exception {
        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"));
    }

    @Test
    void shouldContainHeading() throws Exception {
        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Upcoming Events")));
    }

    @Test
    void shouldListUpcomingEvents() throws Exception {
        var events = new Event(1, "Hackathon", "desc",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(3),
                "RMIT", 1, 6, new java.util.HashSet<>());

        given(service.getUpcomingEvents(null, null, null, null)).willReturn(List.of(events));

        mvc.perform(get("/events"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"))
                .andExpect(model().attributeExists("events"))
                .andExpect(model().attribute("events", List.of(events)));
    }

    @Test
    void shouldListEventTitles() throws Exception {
        Collection<Event> events = List.of(
                new Event(1, "Engineering Expo 2025", "desc",
                        LocalDateTime.of(2025, 9, 15, 10, 0),
                        LocalDateTime.of(2025, 9, 15, 17, 0),
                        "Storey Hall, RMIT University", 1, 4,
                        new HashSet<>(List.of("expo"))),
                new Event(2, "Creative Arts Festival", "desc",
                        LocalDateTime.of(2025, 10, 5, 12, 0),
                        LocalDateTime.of(2025, 10, 5, 17, 0),
                        "RMIT Gallery", 2, 5,
                        new HashSet<>(List.of("exhibition")))
        );

        when(service.getUpcomingEvents(null, null, null, null)).thenReturn(events);

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Engineering Expo 2025")))
                .andExpect(content().string(containsString("Creative Arts Festival")));
    }

    @Test
    void shouldListEventLocations() throws Exception {
        Collection<Event> events = List.of(
                new Event(1, "Engineering Expo 2025", "desc",
                        LocalDateTime.of(2025, 9, 15, 10, 0),
                        LocalDateTime.of(2025, 9, 15, 17, 0),
                        "Storey Hall, RMIT University", 1, 4,
                        new HashSet<>(List.of("expo"))),
                new Event(2, "Creative Arts Festival", "desc",
                        LocalDateTime.of(2025, 10, 5, 12, 0),
                        LocalDateTime.of(2025, 10, 5, 17, 0),
                        "RMIT Gallery", 2, 5,
                        new HashSet<>(List.of("exhibition")))
        );

        when(service.getUpcomingEvents(null, null, null, null)).thenReturn(events);

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Storey Hall, RMIT University")))
                .andExpect(content().string(containsString("RMIT Gallery")));
    }

    @Test
    void shouldListEventDates() throws Exception {
        Collection<Event> events = List.of(
                new Event(1, "Engineering Expo 2025", "desc",
                        LocalDateTime.of(2025, 9, 15, 10, 0),
                        LocalDateTime.of(2025, 9, 15, 17, 0),
                        "Storey Hall, RMIT University", 1, 4,
                        new HashSet<>(List.of("expo")))
        );

        when(service.getUpcomingEvents(null, null, null, null)).thenReturn(events);

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("15 Sep 2025 10:00")));
    }

    @Test
    void shouldDisplayNoEventsAvailableMessage() throws Exception {
        when(service.getUpcomingEvents(null, null, null, null)).thenReturn(List.of());

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No upcoming events available at the moment.")));
    }

    // Tests for displayEvents with search parameter

    @Test
    void shouldHandleSearchParameter() throws Exception {
        String searchKeyword = "tech";
        Collection<Event> searchResults = List.of(
                new Event(1, "Tech Conference", "Technology event",
                        LocalDateTime.now().plusDays(1),
                        LocalDateTime.now().plusDays(1).plusHours(2),
                        "Tech Center", 1, 6, new HashSet<>())
        );

        when(service.getUpcomingEvents(searchKeyword, null, null, null)).thenReturn(searchResults);

        mvc.perform(get(URL).param("search", searchKeyword))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"))
                .andExpect(model().attributeExists("events"))
                .andExpect(model().attributeExists("searchKeyword"))
                .andExpect(model().attribute("searchKeyword", searchKeyword));
    }

    @Test
    void shouldPassSearchKeywordToTemplate() throws Exception {
        String searchKeyword = "workshop";
        when(service.getUpcomingEvents(searchKeyword, null, null, null)).thenReturn(List.of());

        mvc.perform(get(URL).param("search", searchKeyword))
                .andExpect(status().isOk())
                .andExpect(model().attribute("searchKeyword", searchKeyword));
    }

    // Tests for displayEvents with a category filter

    @Test
    void shouldHandleCategoryFilter() throws Exception {
        Integer categoryId = 2;
        Collection<Event> categoryEvents = List.of(
                new Event(1, "Art Workshop", "Creative arts event",
                        LocalDateTime.now().plusDays(1),
                        LocalDateTime.now().plusDays(1).plusHours(2),
                        "Art Studio", categoryId, 5, new HashSet<>())
        );

        when(service.getUpcomingEvents(null, categoryId, null, null)).thenReturn(categoryEvents);

        mvc.perform(get(URL).param("category", categoryId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"))
                .andExpect(model().attributeExists("events"))
                .andExpect(model().attributeExists("selectedCategory"))
                .andExpect(model().attribute("selectedCategory", categoryId))
                .andExpect(model().attribute("events", categoryEvents));
    }

    @Test
    void shouldHandleCombinedSearchAndCategoryFilter() throws Exception {
        String searchKeyword = "workshop";
        Integer categoryId = 1;
        Collection<Event> filteredEvents = List.of(
                new Event(1, "Tech Workshop", "Technology workshop",
                        LocalDateTime.now().plusDays(1),
                        LocalDateTime.now().plusDays(1).plusHours(2),
                        "Tech Lab", categoryId, 4, new HashSet<>())
        );

        when(service.getUpcomingEvents(searchKeyword, categoryId, null, null)).thenReturn(filteredEvents);

        mvc.perform(get(URL)
                        .param("search", searchKeyword)
                        .param("category", categoryId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"))
                .andExpect(model().attributeExists("events"))
                .andExpect(model().attributeExists("searchKeyword"))
                .andExpect(model().attributeExists("selectedCategory"))
                .andExpect(model().attribute("searchKeyword", searchKeyword))
                .andExpect(model().attribute("selectedCategory", categoryId))
                .andExpect(model().attribute("events", filteredEvents));
    }

    @Test
    void shouldIgnoreInvalidCategoryFilter() throws Exception {
        Collection<Event> upcomingEvents = List.of(
                new Event(1, "Regular Event", "Standard event",
                        LocalDateTime.now().plusDays(1),
                        LocalDateTime.now().plusDays(1).plusHours(2),
                        "Event Hall", 1, 5, new HashSet<>())
        );

        when(service.getUpcomingEvents(null, null, null, null)).thenReturn(upcomingEvents);

        mvc.perform(get(URL).param("category", "invalid"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"))
                .andExpect(model().attributeExists("events"))
                .andExpect(model().attribute("events", upcomingEvents))
                .andExpect(model().attributeDoesNotExist("selectedCategory"));
    }

    // Tests for displayEvents with a date range filter


    @Test
    void shouldHandleDateRangeFilter() throws Exception {
        String startDate = "2025-09-01";
        String endDate = "2025-09-30";
        Collection<Event> dateFilteredEvents = List.of(
                new Event(1, "September Event", "Event in September",
                        LocalDateTime.of(2025, 9, 15, 10, 0),
                        LocalDateTime.of(2025, 9, 15, 12, 0),
                        "Event Center", 1, 4, new HashSet<>())
        );

        when(service.getUpcomingEvents(null, null, startDate, endDate)).thenReturn(dateFilteredEvents);

        mvc.perform(get(URL)
                        .param("startDate", startDate)
                        .param("endDate", endDate))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"))
                .andExpect(model().attributeExists("events"))
                .andExpect(model().attributeExists("startDate"))
                .andExpect(model().attributeExists("endDate"))
                .andExpect(model().attribute("startDate", startDate))
                .andExpect(model().attribute("endDate", endDate))
                .andExpect(model().attribute("events", dateFilteredEvents));
    }

    @Test
    void shouldHandleStartDateOnly() throws Exception {
        String startDate = "2025-09-01";
        Collection<Event> dateFilteredEvents = List.of(
                new Event(1, "Future Event", "Event after start date",
                        LocalDateTime.of(2025, 9, 15, 10, 0),
                        LocalDateTime.of(2025, 9, 15, 12, 0),
                        "Event Center", 1, 6, new HashSet<>())
        );

        when(service.getUpcomingEvents(null, null, startDate, null)).thenReturn(dateFilteredEvents);

        mvc.perform(get(URL).param("startDate", startDate))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"))
                .andExpect(model().attributeExists("events"))
                .andExpect(model().attributeExists("startDate"))
                .andExpect(model().attribute("startDate", startDate))
                .andExpect(model().attribute("events", dateFilteredEvents))
                .andExpect(model().attributeDoesNotExist("endDate"));
    }

    @Test
    void shouldHandleEndDateOnly() throws Exception {
        String endDate = "2025-12-31";
        Collection<Event> dateFilteredEvents = List.of(
                new Event(1, "End Year Event", "Event before end date",
                        LocalDateTime.of(2025, 12, 15, 10, 0),
                        LocalDateTime.of(2025, 12, 15, 12, 0),
                        "Event Center", 1, 5, new HashSet<>())
        );

        when(service.getUpcomingEvents(null, null, null, endDate)).thenReturn(dateFilteredEvents);

        mvc.perform(get(URL).param("endDate", endDate))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"))
                .andExpect(model().attributeExists("events"))
                .andExpect(model().attributeExists("endDate"))
                .andExpect(model().attribute("endDate", endDate))
                .andExpect(model().attribute("events", dateFilteredEvents))
                .andExpect(model().attributeDoesNotExist("startDate"));
    }

    // Test display events with all filters

    @Test
    void shouldHandleAllFiltersSimultaneously() throws Exception {
        String searchKeyword = "workshop";
        Integer categoryId = 1;
        String startDate = "2025-09-01";
        String endDate = "2025-09-30";
        Collection<Event> filteredEvents = List.of(
                new Event(1, "Tech Workshop", "September tech workshop",
                        LocalDateTime.of(2025, 9, 15, 10, 0),
                        LocalDateTime.of(2025, 9, 15, 12, 0),
                        "Tech Lab", categoryId, 4, new HashSet<>())
        );

        when(service.getUpcomingEvents(searchKeyword, categoryId, startDate, endDate))
                .thenReturn(filteredEvents);

        mvc.perform(get(URL)
                        .param("search", searchKeyword)
                        .param("category", categoryId.toString())
                        .param("startDate", startDate)
                        .param("endDate", endDate))
                .andExpect(status().isOk())
                .andExpect(view().name("events/list"))
                .andExpect(model().attributeExists("events"))
                .andExpect(model().attributeExists("searchKeyword"))
                .andExpect(model().attributeExists("selectedCategory"))
                .andExpect(model().attributeExists("startDate"))
                .andExpect(model().attributeExists("endDate"))
                .andExpect(model().attribute("searchKeyword", searchKeyword))
                .andExpect(model().attribute("selectedCategory", categoryId))
                .andExpect(model().attribute("startDate", startDate))
                .andExpect(model().attribute("endDate", endDate))
                .andExpect(model().attribute("events", filteredEvents));
    }

// Tests for event detail view



    // Should correctly show event details for standard user
    @Test
    void shouldShowEventDetailsForStandardUser() throws Exception {
        Event event = new Event(1, "Test Event", "Event description",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Test Location", 1, 4, new HashSet<>());

        when(service.getEventById(1)).thenReturn(event);
        when(service.getRenderedAbout(1)).thenReturn("<p>Event description</p>");
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/details"))
                .andExpect(model().attribute("event", event))
                .andExpect(model().attribute("hasRsvpd", false))
                .andExpect(model().attribute("hasFeedback", false))
                .andExpect(model().attribute("isComplete", false))
                .andExpect(model().attribute("showFeedbackForm", false));
    }

    // Should show event details + RSVP buttons if user is logged in as participant
    @Test
    @WithMockUser(username = "participant", roles = "PARTICIPANT")
    void shouldShowRsvpButtonsForLoggedInParticipant() throws Exception {
        Event event = new Event(1, "Test Event", "Event description",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Test Location", 1, 4, new HashSet<>());
        
        User mockUser = new User(1, "participant", "participant@eventhub.com", "password", "ROLE_PARTICIPANT", true);

        when(service.getEventById(1)).thenReturn(event);
        when(service.getRenderedAbout(1)).thenReturn("<p>Event description</p>");
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(userRepository.findByUsername("participant")).thenReturn(mockUser);
        when(rsvpService.existsByUserIdAndEventId(1, 1)).thenReturn(false);
        when(feedbackService.hasUserSubmittedFeedback(1, 1)).thenReturn(false);

        mvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/details"))
                .andExpect(content().string(containsString("I'm going")))
                .andExpect(content().string(containsString("Maybe")))
                .andExpect(content().string(containsString("Not going")))
                .andExpect(model().attribute("hasRsvpd", false))
                .andExpect(model().attribute("showFeedbackForm", false));
    }

    // Should not show RSVP buttons form if event is past
    @Test
    @WithMockUser(username = "participant", roles = "PARTICIPANT")
    void shouldNotShowRsvpButtonsForPastEvent() throws Exception {
        Event pastEvent = new Event(1, "Past Event", "Event description",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().minusDays(1).plusHours(2),
                "Test Location", 1, 4, new HashSet<>());
        
        User mockUser = new User(1, "participant", "participant@eventhub.com", "password", "ROLE_PARTICIPANT", true);

        when(service.getEventById(1)).thenReturn(pastEvent);
        when(service.getRenderedAbout(1)).thenReturn("<p>Event description</p>");
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(userRepository.findByUsername("participant")).thenReturn(mockUser);
        when(rsvpService.existsByUserIdAndEventId(1, 1)).thenReturn(false);
        when(feedbackService.hasUserSubmittedFeedback(1, 1)).thenReturn(false);

        mvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("isComplete", true))
                .andExpect(content().string(not(containsString("I'm going"))))
                .andExpect(content().string(not(containsString("Maybe"))))
                .andExpect(content().string(not(containsString("Not going"))));
    }

    // Should show check-in button if user has RSVP'd and event is ongoing
    @Test
    @WithMockUser(username = "participant", roles = "PARTICIPANT")
    void shouldShowCheckInButtonForOngoingEventWithRsvp() throws Exception {
        Event ongoingEvent = new Event(1, "Ongoing Event", "Event description",
                LocalDateTime.now().minusHours(1), // Started 1 hour ago
                LocalDateTime.now().plusHours(1),  // Ends in 1 hour
                "Test Location", 1, 5, new HashSet<>());
        
        User mockUser = new User(1, "participant", "email", "password", "ROLE_PARTICIPANT", true);

        when(service.getEventById(1)).thenReturn(ongoingEvent);
        when(service.getRenderedAbout(1)).thenReturn("<p>Event description</p>");
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(userRepository.findByUsername("participant")).thenReturn(mockUser);
        when(rsvpService.existsByUserIdAndEventId(1, 1)).thenReturn(true);
        when(rsvpService.getCurrentRsvpStatus(1, 1)).thenReturn("going");
        when(feedbackService.hasUserSubmittedFeedback(1, 1)).thenReturn(false);

        mvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/details"))
                .andExpect(model().attribute("hasRsvpd", true))
                .andExpect(model().attribute("isOngoing", true))
                .andExpect(model().attribute("isComplete", false))
                .andExpect(content().string(containsString("Check In")));
    }

    // Should show feedback form if user is logged in, event is complete and user has RSVP'd
    @Test
    @WithMockUser(username = "participant", roles = "PARTICIPANT")
    void shouldShowFeedbackFormForCompletedEventWithRsvp() throws Exception {
        Event pastEvent = new Event(1, "Past Event", "Event description",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().minusDays(1).plusHours(2),
                "Test Location", 1, 4, new HashSet<>());
        
        User mockUser = new User(1, "participant", "participant@eventhub.com", "password", "ROLE_PARTICIPANT", true);

        when(service.getEventById(1)).thenReturn(pastEvent);
        when(service.getRenderedAbout(1)).thenReturn("<p>Event description</p>");
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(userRepository.findByUsername("participant")).thenReturn(mockUser);
        when(rsvpService.existsByUserIdAndEventId(1, 1)).thenReturn(true);
        when(feedbackService.hasUserSubmittedFeedback(1, 1)).thenReturn(false);

        mvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("hasRsvpd", true))
                .andExpect(model().attribute("hasFeedback", false))
                .andExpect(model().attribute("isComplete", true))
                .andExpect(model().attribute("showFeedbackForm", true))
                .andExpect(content().string(containsString("Event Feedback")))
                .andExpect(content().string(containsString("Rate this event")))
                .andExpect(content().string(containsString("Submit Feedback")));
    }

    // Should not render form if user has not RSVP'd but event is complete
    @Test
    @WithMockUser(username = "participant", roles = "PARTICIPANT")
    void shouldNotShowFeedbackFormIfUserDidNotRsvp() throws Exception {
        Event pastEvent = new Event(1, "Past Event", "Event description",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().minusDays(1).plusHours(2),
                "Test Location", 1, 4, new HashSet<>());
        
        User mockUser = new User(1, "participant", "participant@eventhub.com", "password", "ROLE_PARTICIPANT", true);

        when(service.getEventById(1)).thenReturn(pastEvent);
        when(service.getRenderedAbout(1)).thenReturn("<p>Event description</p>");
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(userRepository.findByUsername("participant")).thenReturn(mockUser);
        when(rsvpService.existsByUserIdAndEventId(1, 1)).thenReturn(false);
        when(feedbackService.hasUserSubmittedFeedback(1, 1)).thenReturn(false);

        mvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("hasRsvpd", false))
                .andExpect(model().attribute("isComplete", true))
                .andExpect(model().attribute("showFeedbackForm", false))
                .andExpect(content().string(not(containsString("Rate this event"))))
                .andExpect(content().string(not(containsString("Submit Feedback"))));
    }

    // Should not render form if user has RSVP'd but event is not complete
    @Test
    @WithMockUser(username = "participant", roles = "PARTICIPANT")
    void shouldNotShowFeedbackFormIfEventNotComplete() throws Exception {
        Event futureEvent = new Event(1, "Future Event", "Event description",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Test Location", 1, 4, new HashSet<>());
        
        User mockUser = new User(1, "participant", "participant@eventhub.com", "password", "ROLE_PARTICIPANT", true);

        when(service.getEventById(1)).thenReturn(futureEvent);
        when(service.getRenderedAbout(1)).thenReturn("<p>Event description</p>");
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(userRepository.findByUsername("participant")).thenReturn(mockUser);
        when(rsvpService.existsByUserIdAndEventId(1, 1)).thenReturn(true);
        when(feedbackService.hasUserSubmittedFeedback(1, 1)).thenReturn(false);

        mvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("hasRsvpd", true))
                .andExpect(model().attribute("isComplete", false))
                .andExpect(model().attribute("showFeedbackForm", false))
                .andExpect(content().string(not(containsString("Rate this event"))))
                .andExpect(content().string(not(containsString("Submit Feedback"))));
    }

    
    @Test
    @WithMockUser(username = "participant", roles = "PARTICIPANT")
    void shouldShowFeedbackSuccessMessageWhenFeedbackSubmitted() throws Exception {
        Event pastEvent = new Event(1, "Past Event", "Event description",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().minusDays(1).plusHours(2),
                "Test Location", 1, 4, new HashSet<>());
        
        User mockUser = new User(1, "participant", "participant@eventhub.com", "password", "ROLE_PARTICIPANT", true);

        when(service.getEventById(1)).thenReturn(pastEvent);
        when(service.getRenderedAbout(1)).thenReturn("<p>Event description</p>");
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(userRepository.findByUsername("participant")).thenReturn(mockUser);
        when(rsvpService.existsByUserIdAndEventId(1, 1)).thenReturn(true);
        when(feedbackService.hasUserSubmittedFeedback(1, 1)).thenReturn(true);

        mvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("hasRsvpd", true))
                .andExpect(model().attribute("hasFeedback", true))
                .andExpect(model().attribute("isComplete", true))
                .andExpect(model().attribute("showFeedbackForm", false))
                .andExpect(content().string(containsString("Thank you for your feedback!")))
                .andExpect(content().string(not(containsString("Submit Feedback"))));
    }


    // Tests for edit/update event functions

    @Test
    @WithMockUser(roles = "EVENT_MANAGER")
    void shouldShowEditFormWithEventData() throws Exception {
        int eventId = 42;
        Event event = new Event(eventId, "Workshop", "desc",
                LocalDateTime.now().plusDays(2),
                LocalDateTime.now().plusDays(2).plusHours(2),
                "Bldg 80", 1, 4, new HashSet<>());

        given(service.getEventById(eventId)).willReturn(event);

        mvc.perform(get("/events/edit/{eventId}", eventId))
                .andExpect(status().isOk())
                .andExpect(view().name("events/create-event"))
                .andExpect(model().attributeExists("eventForm"))
                .andExpect(model().attribute("editMode", true))
                .andExpect(model().attribute("eventForm", Matchers.hasProperty("title", Matchers.is("Workshop"))));
    }

    @Test
    @WithMockUser(roles = "EVENT_MANAGER")
    void shouldUpdateEventSuccessfully() throws Exception {
        int eventId = 42;

        // mock service to return success message
        given(service.updateEvent(org.mockito.ArgumentMatchers.any())).willReturn("Success: Event updated");

        mvc.perform(post("/events/edit/{eventId}", eventId)
                        .param("title", "Updated Workshop")
                        .param("description", "Updated desc")
                        .param("dateTime", "2025-09-25T10:00")
                        .param("endDateTime", "2025-09-25T12:00")
                        .param("location", "Bldg 90")
                        .param("categoryId", "1")
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/events"))
                .andExpect(flash().attribute("successMessage", "Event updated successfully!"));
    }

    @Test
    @WithMockUser(roles = "EVENT_MANAGER")
    void shouldReturnEditFormWithErrorWhenUpdateFails() throws Exception {
        int eventId = 42;

        // mock service to return an error
        given(service.updateEvent(org.mockito.ArgumentMatchers.any())).willReturn("Error: Event not found");

        mvc.perform(post("/events/edit/{eventId}", eventId)
                        .param("title", "Updated Workshop")
                        .param("description", "Updated desc")
                        .param("dateTime", "2025-09-25T10:00")
                        .param("endDateTime", "2025-09-25T12:00")
                        .param("location", "Bldg 90")
                        .param("categoryId", "1")
                )
                .andExpect(status().isOk())
                .andExpect(view().name("events/create-event"))
                .andExpect(model().attributeExists("errorMessage"))
                .andExpect(model().attribute("editMode", true))
                .andExpect(model().attribute("errorMessage", "Error: Event not found"));
    }

    // Tests for eventDetails function

    @Test
    void showsEventDetailsById() throws Exception {
        var event = new Event(42, "Workshop", "desc",
                LocalDateTime.now().plusDays(2),
                LocalDateTime.now().plusDays(2).plusHours(2),
                "Bldg 80", 1, 6, new java.util.HashSet<>());

        given(service.getEventById(42)).willReturn(event);

        mvc.perform(get("/events/42"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/details"))
                .andExpect(model().attributeExists("event"))
                .andExpect(model().attribute("event", event));
    }

    // Tests for event management list view

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUseCorrectTemplateForManagementList() throws Exception {
        when(service.listAllEvents()).thenReturn(List.of());

        mvc.perform(get("/events/manage/events"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/admin-view-events"));
    }

    private Event ev(int id, String title, LocalDateTime start, LocalDateTime end) {
        return new Event(
                id,
                title,
                "desc",
                start,
                end,
                "Somewhere",
                1, 4,
                new HashSet<>()
        );
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDisplayAllEventsInTableWithRequiredColumnsAndLinks() throws Exception {
        var now = LocalDateTime.now();
        when(service.listAllEventsWithSortingAndPagination(anyString(), anyString(), anyInt(), anyInt())).thenReturn(List.of(
                ev(1, "Past Event", now.minusDays(3), now.minusDays(3).plusHours(2)),
                ev(2, "Ongoing Event", now.minusHours(1), now.plusHours(1)),
                ev(3, "Future Event", now.plusDays(1), now.plusDays(1).plusHours(2))
        ));

        mvc.perform(get("/events/manage/events"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Past Event")))
                .andExpect(content().string(containsString("Ongoing Event")))
                .andExpect(content().string(containsString("Future Event")))
                .andExpect(content().string(containsString("Title")))
                .andExpect(content().string(containsString("Start")))
                .andExpect(content().string(containsString("End")))
//                .andExpect(content().string(containsString("Status")))
                .andExpect(content().string(containsString("Organizer")))
                .andExpect(content().string(containsString("/events/1")))
                .andExpect(content().string(containsString("/events/2")))
                .andExpect(content().string(containsString("/events/3")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldShowMessageWhenNoEventsExist() throws Exception {
        when(service.listAllEvents()).thenReturn(List.of());

        mvc.perform(get("/events/manage/events"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No events found")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldLinkToEventDetailsPageAdminView() throws Exception {
        Event ev = ev(10, "Admin Test Event",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2));

        when(service.listAllEventsWithSortingAndPagination(anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(List.of(ev));

        mvc.perform(get("/events/manage/events"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/events/10")))
                .andExpect(content().string(containsString("Admin Test Event")));
    }

    @Test
    void shouldLoadCreateEventPage() throws Exception {
        mvc.perform(get("/events/create-event")
                        .with(user("testUser").roles("EVENT_MANAGER"))) // authorize to access page
                .andExpect(status().isOk()) // now it returns the HTML content
                .andExpect(content().string(containsString("Create Your Event")))
                .andExpect(content().string(containsString("Event Details")));
    }

    @Test
    void shouldContainFormFields() throws Exception {
        mvc.perform(get("/events/create-event")
                        .with(user("testUser").roles("EVENT_MANAGER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"title\"")))
                .andExpect(content().string(containsString("name=\"description\"")))
                .andExpect(content().string(containsString("name=\"dateTime\"")))
                .andExpect(content().string(containsString("name=\"endDateTime\"")))
                .andExpect(content().string(containsString("name=\"location\"")))
                .andExpect(content().string(containsString("name=\"categoryId\"")))
                .andExpect(content().string(containsString("name=\"tags\"")));
    }

    @Test
    void eventDetails_rendersMarkdownHtml() throws Exception {
        Event event = new Event(7, "Test Event", "**bold**",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(1),
                "Location", 1, 4, new HashSet<>());

        Mockito.when(service.getEventById(7)).thenReturn(event);
        Mockito.when(service.getRenderedAbout(7))
                .thenReturn("<p><strong>bold</strong></p>");

        mvc.perform(get("/events/7"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<p><strong>bold</strong></p>")))
                .andExpect(content().string(not(containsString("&lt;p&gt;"))));
    }

    @Test
    void eventDetails_rendersEmptyWhenNoAbout() throws Exception {
        Event event = new Event(8, "Event Without About", "",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(1),
                "Location", 1, 5, new HashSet<>());

        Mockito.when(service.getEventById(8)).thenReturn(event);
        Mockito.when(service.getRenderedAbout(8))
                .thenReturn("");

        mvc.perform(get("/events/8"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<h2>About</h2>")))
                .andExpect(content().string(containsString("<div></div>")));
    }

    @Test
    void editEvent_prefillsRawMarkdown() throws Exception {
        String rawMd = "# Title\n**bold** _italics_";
        Event event = new Event(
                42,
                "Test",
                rawMd,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(1),
                "Loc",
                1,
                6,
                new HashSet<>()
        );

        Mockito.when(service.getEventById(42)).thenReturn(event);

        mvc.perform(get("/events/edit/42")
                        .with(user("testUser").roles("EVENT_MANAGER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(rawMd)))
                .andExpect(content().string(not(containsString("<strong>bold</strong>"))));
    }


    @Test
    void eventDetails_neverOutputsScriptTags() throws Exception {
        Event event = new Event(11, "Event With XSS", "malicious content",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(1),
                "Location", 1, 4, new HashSet<>());

        Mockito.when(service.getEventById(11)).thenReturn(event);
        // Pretend service gives something that could  be dangerous if unsanitised
        Mockito.when(service.getRenderedAbout(11))
                .thenReturn("<p>safe</p><script>alert('xss')</script>");

        mvc.perform(get("/events/11"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<p>safe</p>")));
        // should never include <script>
    }

    @Test
    void eventDetails_displaysShareButton() throws Exception {
        Event event = new Event(21, "Sharable Event", "Description",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Location", 1, 5, new HashSet<>());

        Mockito.when(service.getEventById(21)).thenReturn(event);
        Mockito.when(service.getRenderedAbout(21)).thenReturn("<p>Description</p>");

        mvc.perform(get("/events/21"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"copyBtn\"")))
                .andExpect(content().string(containsString("Copy Link")));
    }

    @Test
    void eventDetails_displaysShareLinkInput() throws Exception {
        Event event = new Event(22, "Event With Link", "About",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Location", 1, 6, new HashSet<>());

        Mockito.when(service.getEventById(22)).thenReturn(event);
        Mockito.when(service.getRenderedAbout(22)).thenReturn("<p>About</p>");

        mvc.perform(get("/events/22"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"eventLink\"")))
                .andExpect(content().string(containsString("type=\"hidden\"")))
                .andExpect(content().string(containsString("data-path=\"/events/22\"")))
                .andExpect(content().string(containsString("id=\"copyBtn\"")));
    }

    @Test
    void createEventPage_doesNotShowShareUi() throws Exception {
        mvc.perform(get("/events/create-event"))
                .andExpect(status().isFound())
                .andExpect(content().string(not(containsString("id=\"copyBtn\""))))
                .andExpect(content().string(not(containsString("id=\"eventLink\""))));
    }

        // Tests for "Your Events" page

      @Test
      void shouldRenderYourEventsWithDefaults() throws Exception {
        mvc.perform(get("/events/your-events"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/your-events"))
                .andExpect(model().attribute("show", "upcoming"))
                .andExpect(model().attribute("sort", "dateDesc"))
                .andExpect(content().string(containsString("Your Events")));
        }

        @Test
        void shouldKeepFiltersStickyOnYourEvents() throws Exception {
                mvc.perform(get("/events/your-events")
                        .param("show", "completed")
                        .param("sort", "dateAsc"))
                        .andExpect(status().isOk())
                        .andExpect(view().name("events/your-events"))
                        .andExpect(model().attribute("show", "completed"))
                        .andExpect(model().attribute("sort", "dateAsc"));
        }

        @Test
        void shouldSupportAllViewOnYourEvents() throws Exception {
        mvc.perform(get("/events/your-events")
                .param("show", "all")
                .param("sort", "dateDesc"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/your-events"))
                .andExpect(model().attribute("show", "all"))
                .andExpect(model().attribute("sort", "dateDesc"))
                .andExpect(content().string(containsString("Apply")))
                .andExpect(content().string(containsString("Clear")));
        }

        @Test
        @WithMockUser(username = "adminUser", roles = "ADMIN")
        void shouldHandleAdminDeleteAndRedirect() throws Exception {
                var now = java.time.LocalDateTime.now().plusDays(1);
                Event ev = new Event(55, "Bad", "d", now, now.plusHours(1), "Loc", 1, 4, new java.util.HashSet<>());
                when(service.getEventById(55)).thenReturn(ev);

                mvc.perform(
                        post("/events/admin/events/55/delete")
                        .param("reason", "Inappropriate")
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/events/manage/events"));
                org.mockito.Mockito.verify(service).deleteEventWithAudit(55, "adminUser", "Inappropriate");

        }

        @Test
        @WithMockUser(username = "admin", roles = "ADMIN")
        void shouldRenderDeletedEventsPage_withRows() throws Exception {
                var now = LocalDateTime.now();

                var row = new Event.DeletedEvent(
                1,           
                55,          
                "orgUser",   
                "admin",     
                now,         
                "inappropriate"
                );

                when(service.listDeletedEvents()).thenReturn(List.of(row));

                mvc.perform(get("/events/admin/deleted-events"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/deleted-events"))
                .andExpect(model().attributeExists("deletedEvents"))
                .andExpect(content().string(containsString("Deleted Events")))
                .andExpect(content().string(containsString("Event ID")))
                .andExpect(content().string(containsString("orgUser")))
                .andExpect(content().string(containsString("inappropriate")));
        }

        @Test
        @WithMockUser(username = "admin", roles = "ADMIN")
        void shouldRenderDeletedEventsPage_emptyState() throws Exception {
                when(service.listDeletedEvents()).thenReturn(List.of());
                mvc.perform(get("/events/admin/deleted-events"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/deleted-events"))
                .andExpect(model().attributeExists("deletedEvents"))
                .andExpect(content().string(containsString("No deleted events yet.")));
        }


        @Test
        @WithMockUser(username = "adminUser", roles = "ADMIN")
        void shouldFlashSuccessMessage_afterAdminDelete() throws Exception {
        var now = LocalDateTime.now().plusDays(1);
        Event ev = new Event(99, "Some Event", "desc", now, now.plusHours(1), "Loc", 1, 4, new java.util.HashSet<>());
        when(service.getEventById(99)).thenReturn(ev);

        mvc.perform(
                post("/events/admin/events/99/delete")
                .param("reason", "violates policy")
        )
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/events/manage/events"))
        .andExpect(flash().attribute("successMessage",
                containsString("was deleted"))); 

        org.mockito.Mockito.verify(service)
            .deleteEventWithAudit(99, "adminUser", "violates policy");
        }

}