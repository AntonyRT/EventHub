package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.services.BadgeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest
@AutoConfigureMockMvc
public class BadgeControllerTest {

    private static final String URL = "/api/badges";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private BadgeService badgeService;

    // Tests for getAllBadges endpoint

    @Test
    @WithMockUser
    void shouldReturnAllBadges() throws Exception {
        List<Badge> badges = List.of(
                new Badge(1, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "5 events RSVP'd"),
                new Badge(2, "First Timer", "/static/images/badges/first_timer.png", "1 event attended"),
                new Badge(3, "Regular Attendee", "/static/images/badges/regular_attendee.png", "5 events attended")
        );

        when(badgeService.getAllBadges()).thenReturn(badges);

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].badgeId").value(1))
                .andExpect(jsonPath("$[0].name").value("RSVP Starter"))
                .andExpect(jsonPath("$[0].photo").value("/static/images/badges/rsvp_starter.png"))
                .andExpect(jsonPath("$[0].description").value("5 events RSVP'd"))
                .andExpect(jsonPath("$[1].name").value("First Timer"))
                .andExpect(jsonPath("$[2].name").value("Regular Attendee"));
    }

    @Test
    @WithMockUser
    void shouldReturnEmptyListWhenNoBadges() throws Exception {
        when(badgeService.getAllBadges()).thenReturn(List.of());

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // Tests for getBadgeById endpoint

    @Test
    @WithMockUser
    void shouldReturnBadgeById() throws Exception {
        Badge badge = new Badge(1, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "5 events RSVP'd");

        when(badgeService.getBadgeById(1)).thenReturn(badge);

        mvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.badgeId").value(1))
                .andExpect(jsonPath("$.name").value("RSVP Starter"))
                .andExpect(jsonPath("$.photo").value("/static/images/badges/rsvp_starter.png"))
                .andExpect(jsonPath("$.description").value("5 events RSVP'd"));
    }

    @Test
    @WithMockUser
    void shouldReturn404WhenBadgeIdNotFound() throws Exception {
        when(badgeService.getBadgeById(999)).thenReturn(null);

        mvc.perform(get(URL + "/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void shouldHandleMultipleBadgeIdRequests() throws Exception {
        Badge badge1 = new Badge(1, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "5 events RSVP'd");
        Badge badge2 = new Badge(2, "First Timer", "/static/images/badges/first_timer.png", "1 event attended");

        when(badgeService.getBadgeById(1)).thenReturn(badge1);
        when(badgeService.getBadgeById(2)).thenReturn(badge2);

        mvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("RSVP Starter"));

        mvc.perform(get(URL + "/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("First Timer"));
    }

    // Tests for getBadgeByName endpoint

    @Test
    @WithMockUser
    void shouldReturnBadgeByName() throws Exception {
        Badge badge = new Badge(1, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "5 events RSVP'd");

        when(badgeService.getBadgeByName("RSVP Starter")).thenReturn(badge);

        mvc.perform(get(URL + "/name/RSVP Starter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.badgeId").value(1))
                .andExpect(jsonPath("$.name").value("RSVP Starter"))
                .andExpect(jsonPath("$.photo").value("/static/images/badges/rsvp_starter.png"))
                .andExpect(jsonPath("$.description").value("5 events RSVP'd"));
    }

    @Test
    @WithMockUser
    void shouldReturn404WhenBadgeNameNotFound() throws Exception {
        when(badgeService.getBadgeByName("Nonexistent Badge")).thenReturn(null);

        mvc.perform(get(URL + "/name/Nonexistent Badge"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void shouldReturnCorrectBadgeForMultipleNames() throws Exception {
        Badge badge1 = new Badge(1, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "5 events RSVP'd");
        Badge badge2 = new Badge(4, "Super Attendee", "/static/images/badges/super_attendee.png", "10 events attended");

        when(badgeService.getBadgeByName("RSVP Starter")).thenReturn(badge1);
        when(badgeService.getBadgeByName("Super Attendee")).thenReturn(badge2);

        mvc.perform(get(URL + "/name/RSVP Starter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.badgeId").value(1));

        mvc.perform(get(URL + "/name/Super Attendee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.badgeId").value(4));
    }

    // Additional edge case tests

    @Test
    @WithMockUser
    void shouldReturnCorrectContentTypeForAllEndpoints() throws Exception {
        Badge badge = new Badge(1, "Test Badge", "/static/images/badges/test.png", "Test description");

        when(badgeService.getAllBadges()).thenReturn(List.of(badge));
        when(badgeService.getBadgeById(1)).thenReturn(badge);
        when(badgeService.getBadgeByName("Test Badge")).thenReturn(badge);

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));

        mvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));

        mvc.perform(get(URL + "/name/Test Badge"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));
    }

    @Test
    @WithMockUser
    void shouldHandleAllSevenDefaultBadges() throws Exception {
        List<Badge> badges = List.of(
                new Badge(1, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "5 events RSVP'd"),
                new Badge(2, "First Timer", "/static/images/badges/first_timer.png", "1 event attended"),
                new Badge(3, "Regular Attendee", "/static/images/badges/regular_attendee.png", "5 events attended"),
                new Badge(4, "Super Attendee", "/static/images/badges/super_attendee.png", "10 events attended"),
                new Badge(5, "New Member", "/static/images/badges/new_member.png", "1 month user"),
                new Badge(6, "Loyal Member", "/static/images/badges/loyal_member.png", "6 month user"),
                new Badge(7, "Veteran Member", "/static/images/badges/veteran_member.png", "1 year user")
        );

        when(badgeService.getAllBadges()).thenReturn(badges);

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[0].name").value("RSVP Starter"))
                .andExpect(jsonPath("$[6].name").value("Veteran Member"));
    }
}
