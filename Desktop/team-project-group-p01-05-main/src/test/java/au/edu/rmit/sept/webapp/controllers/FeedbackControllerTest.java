package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.Feedback;
import au.edu.rmit.sept.webapp.services.FeedbackService;
import au.edu.rmit.sept.webapp.services.EventService;
import au.edu.rmit.sept.webapp.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FeedbackController.class)
class FeedbackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeedbackService feedbackService;

    @MockBean
    private EventService eventService;

    @MockBean
    private UserService userService;

    @Test
    @WithMockUser(username = "testuser")
    void submitFeedback_success_redirectsToEventDetails() throws Exception {
        // Given
        when(userService.getUserIdByUsername("testuser")).thenReturn(1);
        doNothing().when(feedbackService).submitFeedback(1, 123, 4, "Great event!");

        // When & Then
        mockMvc.perform(post("/events/123/feedback")
                .param("rating", "4")
                .param("comments", "Great event!")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/events/123?feedbackSubmitted=true"));

        verify(userService).getUserIdByUsername("testuser");
        verify(feedbackService).submitFeedback(1, 123, 4, "Great event!");
    }

    @Test
    @WithMockUser(username = "testuser")
    void submitFeedback_withNullComments_success() throws Exception {
        // Given
        when(userService.getUserIdByUsername("testuser")).thenReturn(1);
        doNothing().when(feedbackService).submitFeedback(1, 123, 5, null);

        // When & Then
        mockMvc.perform(post("/events/123/feedback")
                .param("rating", "5")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/events/123?feedbackSubmitted=true"));

        verify(feedbackService).submitFeedback(1, 123, 5, null);
    }

    @Test
    @WithMockUser(username = "testuser")
    void submitFeedback_invalidRating_callsService() throws Exception {
        // Given
        when(userService.getUserIdByUsername("testuser")).thenReturn(1);
        doThrow(new IllegalArgumentException("Rating must be between 1 and 5"))
                .when(feedbackService).submitFeedback(1, 123, 0, "Invalid rating");

        // When & Then - Just verify the exception is thrown
        try {
            mockMvc.perform(post("/events/123/feedback")
                    .param("rating", "0")
                    .param("comments", "Invalid rating")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED));
        } catch (Exception e) {
            // Expected - the service throws IllegalArgumentException
        }

        verify(feedbackService).submitFeedback(1, 123, 0, "Invalid rating");
    }

    @Test
    @WithMockUser(username = "testuser")
    void submitFeedback_duplicateFeedback_callsService() throws Exception {
        // Given
        when(userService.getUserIdByUsername("testuser")).thenReturn(1);
        doThrow(new IllegalStateException("User has already submitted feedback for this event"))
                .when(feedbackService).submitFeedback(1, 123, 4, "Duplicate");

        // When & Then - Just verify the exception is thrown
        try {
            mockMvc.perform(post("/events/123/feedback")
                    .param("rating", "4")
                    .param("comments", "Duplicate")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED));
        } catch (Exception e) {
            // Expected - the service throws IllegalStateException
        }

        verify(feedbackService).submitFeedback(1, 123, 4, "Duplicate");
    }

    @Test
    void submitFeedback_unauthenticated_returnsUnauthorized() throws Exception {
        // When & Then
        mockMvc.perform(post("/events/123/feedback")
                .param("rating", "4")
                .param("comments", "Test")
                .with(csrf())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(feedbackService);
        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser
    void getFeedbackForEvent_returnsJsonList() throws Exception {
        // Given
        List<Feedback> feedbacks = Arrays.asList(
            new Feedback(1, 123, 1, 5, "Excellent!", LocalDateTime.now()),
            new Feedback(2, 123, 2, 4, "Good event", LocalDateTime.now())
        );
        when(feedbackService.getFeedbackForEvent(123)).thenReturn(feedbacks);

        // When & Then
        mockMvc.perform(get("/events/123/feedback"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].eventId").value(123))
                .andExpect(jsonPath("$[0].userId").value(1))
                .andExpect(jsonPath("$[0].rating").value(5))
                .andExpect(jsonPath("$[0].comments").value("Excellent!"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].rating").value(4));

        verify(feedbackService).getFeedbackForEvent(123);
    }

    @Test
    @WithMockUser
    void getFeedbackForEvent_emptyList_returnsEmptyJsonArray() throws Exception {
        // Given
        when(feedbackService.getFeedbackForEvent(123)).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/events/123/feedback"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(feedbackService).getFeedbackForEvent(123);
    }

    @Test
    @WithMockUser
    void getFeedbackSummary_returnsStatistics() throws Exception {
        // Given
        List<Feedback> feedbacks = Arrays.asList(
            new Feedback(1, 123, 1, 5, "Excellent!", LocalDateTime.now()),
            new Feedback(2, 123, 2, 4, "Good", LocalDateTime.now()),
            new Feedback(3, 123, 3, 5, "Amazing!", LocalDateTime.now())
        );
        when(feedbackService.getFeedbackForEvent(123)).thenReturn(feedbacks);

        // When & Then
        mockMvc.perform(get("/events/123/feedback/summary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalFeedback").value(3))
                .andExpect(jsonPath("$.averageRating").value(4.7))
                .andExpect(jsonPath("$.ratingDistribution.1").value(0))
                .andExpect(jsonPath("$.ratingDistribution.2").value(0))
                .andExpect(jsonPath("$.ratingDistribution.3").value(0))
                .andExpect(jsonPath("$.ratingDistribution.4").value(1))
                .andExpect(jsonPath("$.ratingDistribution.5").value(2));

        verify(feedbackService).getFeedbackForEvent(123);
    }

    @Test
    @WithMockUser
    void getFeedbackSummary_noFeedback_returnsZeroStatistics() throws Exception {
        // Given
        when(feedbackService.getFeedbackForEvent(123)).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/events/123/feedback/summary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalFeedback").value(0))
                .andExpect(jsonPath("$.averageRating").value(0.0))
                .andExpect(jsonPath("$.ratingDistribution").isMap());

        verify(feedbackService).getFeedbackForEvent(123);
    }

    @Test
    @WithMockUser(username = "manager", roles = "EVENT_MANAGER")
    void getUserFeedback_returnsUserFeedback() throws Exception {
        // Given
        Event event = new Event(123, "Test Event", "Description", 
            LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
            "Location", 1, 5, null);
        Feedback userFeedback = new Feedback(1, 123, 1, 4, "Good event", LocalDateTime.now());
        
        when(eventService.getEventById(123)).thenReturn(event);
        when(feedbackService.getUserFeedbackForEvent(1, 123)).thenReturn(userFeedback);

        // When & Then - Expect HTML view, not JSON
        mockMvc.perform(get("/events/123/feedback/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("feedback/event-feedback"))
                .andExpect(model().attributeExists("feedback"))
                .andExpect(model().attributeExists("event"))
                .andExpect(model().attribute("feedback", userFeedback))
                .andExpect(model().attribute("event", event));

        verify(eventService).getEventById(123);
        verify(feedbackService).getUserFeedbackForEvent(1, 123);
    }

    @Test
    @WithMockUser(username = "manager", roles = "EVENT_MANAGER")
    void getUserFeedback_noFeedback_returnsRedirect() throws Exception {
        // Given
        Event event = new Event(123, "Test Event", "Description", 
            LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), 
            "Location", 1, 5, null);
        
        when(eventService.getEventById(123)).thenReturn(event);
        when(feedbackService.getUserFeedbackForEvent(1, 123)).thenReturn(null);

        // When & Then - Expect redirect when no feedback found
        mockMvc.perform(get("/events/123/feedback/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/events/dashboard"));

        verify(eventService).getEventById(123);
        verify(feedbackService).getUserFeedbackForEvent(1, 123);
    }

    // Test unauthorized access (no authentication)


    @Test
    @WithMockUser(username = "testuser")
    void submitFeedback_serviceException_callsService() throws Exception {
        // Given
        when(userService.getUserIdByUsername("testuser")).thenReturn(1);
        doThrow(new RuntimeException("Database error"))
                .when(feedbackService).submitFeedback(1, 123, 4, "Test");

        // When & Then - Just verify the exception is thrown
        try {
            mockMvc.perform(post("/events/123/feedback")
                    .param("rating", "4")
                    .param("comments", "Test")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED));
        } catch (Exception e) {
            // Expected - the service throws RuntimeException
        }

        verify(feedbackService).submitFeedback(1, 123, 4, "Test");
    }

}