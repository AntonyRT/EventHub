// RsvpControllerTest.java
package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.services.EventService;
import au.edu.rmit.sept.webapp.services.FeedbackService;
import au.edu.rmit.sept.webapp.services.RsvpService;
import au.edu.rmit.sept.webapp.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class RsvpControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private RsvpService rsvpService;

    @MockBean
    private EventService eventService;

    @MockBean
    private UserService userService;

    @MockBean
    private FeedbackService feedbackService;

    @Test
    @WithMockUser(username = "testUser", roles = "PARTICIPANT")
    void shouldCreateNewRsvp() throws Exception {
        when(userService.getUserIdByUsername("testUser")).thenReturn(1);

        mvc.perform(post("/events/5/rsvp")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .param("status", "going"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/events/5"));

        verify(rsvpService).addRsvp(1, 5, "going");
    }

    @Test
    @WithMockUser(username = "testUser", roles = "PARTICIPANT")
    void shouldUpdateExistingRsvp() throws Exception {
        when(userService.getUserIdByUsername("testUser")).thenReturn(1);

        mvc.perform(put("/events/5/rsvp")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .param("status", "maybe"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/events/5"));

        verify(rsvpService).updateRsvp(1, 5, "maybe");
    }

    @Test
    @WithMockUser(username = "testUser", roles = "PARTICIPANT")
    void shouldHandleUpdateError() throws Exception {
        when(userService.getUserIdByUsername("testUser")).thenReturn(1);
        doThrow(new IllegalStateException("No RSVP found"))
                .when(rsvpService).updateRsvp(anyInt(), anyInt(), anyString());

        when(eventService.getEventById(5)).thenReturn(
            new Event(5, "Test Event", "Description",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Location", 1, 4, null)
        );

        // Mock the existsByUserIdAndEventId call for hasRsvpd attribute
        when(rsvpService.existsByUserIdAndEventId(1, 5)).thenReturn(true);

        mvc.perform(put("/events/5/rsvp")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .param("status", "maybe"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/details"))
                .andExpect(model().attributeExists("rsvpError"))
                .andExpect(model().attribute("rsvpError", "No RSVP found"))
                .andExpect(model().attributeExists("event"))
                .andExpect(model().attribute("isAdmin", false))
                .andExpect(model().attribute("hasRsvpd", true))
                .andExpect(model().attribute("isComplete", false));
    }

    // Should update check-in status
    @Test
    @WithMockUser(username = "testUser", roles = "PARTICIPANT")
    void shouldSuccessfullyCheckInUser() throws Exception {
        when(userService.getUserIdByUsername("testUser")).thenReturn(1);

        mvc.perform(post("/events/5/checkin")
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/events/5"));

        verify(rsvpService).updateCheckInStatus(1, 5, true);
    }

    @Test
    @WithMockUser(username = "testUser", roles = "PARTICIPANT")
    void shouldHandleCheckInErrorWhenUserNotRsvped() throws Exception {
        when(userService.getUserIdByUsername("testUser")).thenReturn(1);
        doThrow(new IllegalStateException("User has not RSVP'd to this event"))
                .when(rsvpService).updateCheckInStatus(anyInt(), anyInt(), anyBoolean());

        when(eventService.getEventById(5)).thenReturn(
            new Event(5, "Test Event", "Description",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Location", 1, 5, null)
        );
        when(rsvpService.existsByUserIdAndEventId(1, 5)).thenReturn(false);

        mvc.perform(post("/events/5/checkin")
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("events/details"))
                .andExpect(model().attributeExists("rsvpError"))
                .andExpect(model().attribute("rsvpError", "User has not RSVP'd to this event"))
                .andExpect(model().attributeExists("event"))
                .andExpect(model().attribute("isAdmin", false))
                .andExpect(model().attribute("hasRsvpd", false));
    }

    @Test
    @WithMockUser(username = "testUser", roles = "PARTICIPANT")
    void shouldHandleCheckInErrorWhenEventNotOngoing() throws Exception {
        when(userService.getUserIdByUsername("testUser")).thenReturn(1);
        doThrow(new IllegalStateException("Event is not currently ongoing"))
                .when(rsvpService).updateCheckInStatus(anyInt(), anyInt(), anyBoolean());

        when(eventService.getEventById(5)).thenReturn(
            new Event(5, "Test Event", "Description",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Location", 1, 5, null)
        );
        when(rsvpService.existsByUserIdAndEventId(1, 5)).thenReturn(true);

        mvc.perform(post("/events/5/checkin")
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("events/details"))
                .andExpect(model().attributeExists("rsvpError"))
                .andExpect(model().attribute("rsvpError", "Event is not currently ongoing"))
                .andExpect(model().attributeExists("event"))
                .andExpect(model().attribute("isAdmin", false))
                .andExpect(model().attribute("hasRsvpd", true));
    }

    @Test
    @WithMockUser(username = "testUser", roles = "PARTICIPANT")
    void shouldHandleCheckInErrorWhenAlreadyCheckedIn() throws Exception {
        when(userService.getUserIdByUsername("testUser")).thenReturn(1);
        doThrow(new IllegalArgumentException("User is already checked in to this event"))
                .when(rsvpService).updateCheckInStatus(anyInt(), anyInt(), anyBoolean());

        when(eventService.getEventById(5)).thenReturn(
            new Event(5, "Test Event", "Description",
                LocalDateTime.now().minusHours(1),
                LocalDateTime.now().plusHours(1),
                "Location", 1, 5, null)
        );
        when(rsvpService.existsByUserIdAndEventId(1, 5)).thenReturn(true);

        mvc.perform(post("/events/5/checkin")
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("events/details"))
                .andExpect(model().attributeExists("rsvpError"))
                .andExpect(model().attribute("rsvpError", "User is already checked in to this event"))
                .andExpect(model().attributeExists("event"))
                .andExpect(model().attribute("isAdmin", false))
                .andExpect(model().attribute("hasRsvpd", true));
    }
}
