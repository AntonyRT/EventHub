package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.UserBadge;
import au.edu.rmit.sept.webapp.repositories.BadgeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BadgeServiceTest {

    private BadgeRepository repo;
    private BadgeService service;

    @BeforeEach
    void setUp() {
        repo = mock(BadgeRepository.class);
        service = new BadgeServiceImpl(repo);
    }

    @Test
    void shouldReturnAllBadgesFromRepository() {
        List<Badge> mockBadges = List.of(
                new Badge(1, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "5 events RSVP'd"),
                new Badge(2, "First Timer", "/static/images/badges/first_timer.png", "1 event attended")
        );

        when(repo.findAll()).thenReturn(mockBadges);

        List<Badge> result = service.getAllBadges();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("RSVP Starter", result.get(0).name());
        assertEquals("First Timer", result.get(1).name());

        verify(repo, times(1)).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryReturnsEmpty() {
        when(repo.findAll()).thenReturn(List.of());

        List<Badge> result = service.getAllBadges();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repo, times(1)).findAll();
    }

    @Test
    void shouldReturnBadgeByName() {
        Badge mockBadge = new Badge(1, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "5 events RSVP'd");

        when(repo.findByName("RSVP Starter")).thenReturn(mockBadge);

        Badge result = service.getBadgeByName("RSVP Starter");

        assertNotNull(result);
        assertEquals(1, result.badgeId());
        assertEquals("RSVP Starter", result.name());
        assertEquals("/static/images/badges/rsvp_starter.png", result.photo());
        assertEquals("5 events RSVP'd", result.description());

        verify(repo, times(1)).findByName("RSVP Starter");
    }

    @Test
    void shouldReturnNullWhenBadgeNameNotFound() {
        when(repo.findByName("Nonexistent Badge")).thenReturn(null);

        Badge result = service.getBadgeByName("Nonexistent Badge");

        assertNull(result);

        verify(repo, times(1)).findByName("Nonexistent Badge");
    }

    @Test
    void shouldReturnBadgeById() {
        Badge mockBadge = new Badge(2, "First Timer", "/static/images/badges/first_timer.png", "1 event attended");

        when(repo.findById(2)).thenReturn(mockBadge);

        Badge result = service.getBadgeById(2);

        assertNotNull(result);
        assertEquals(2, result.badgeId());
        assertEquals("First Timer", result.name());
        assertEquals("/static/images/badges/first_timer.png", result.photo());
        assertEquals("1 event attended", result.description());

        verify(repo, times(1)).findById(2);
    }

    @Test
    void shouldReturnNullWhenBadgeIdNotFound() {
        when(repo.findById(999)).thenReturn(null);

        Badge result = service.getBadgeById(999);

        assertNull(result);

        verify(repo, times(1)).findById(999);
    }

    @Test
    void shouldReturnUserBadgesForSpecificUser() {
        List<UserBadge> mockUserBadges = List.of(
                new UserBadge(1, 123, 1, LocalDateTime.now().minusDays(5)),
                new UserBadge(2, 123, 2, LocalDateTime.now().minusDays(2))
        );

        when(repo.getUserBadges(123)).thenReturn(mockUserBadges);

        List<UserBadge> result = service.getUserBadges(123);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(123, result.get(0).userId());
        assertEquals(1, result.get(0).badgeId());
        assertEquals(123, result.get(1).userId());
        assertEquals(2, result.get(1).badgeId());

        verify(repo, times(1)).getUserBadges(123);
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoBadges() {
        when(repo.getUserBadges(999)).thenReturn(List.of());

        List<UserBadge> result = service.getUserBadges(999);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repo, times(1)).getUserBadges(999);
    }

    @Test
    void shouldReturnBadgesForUser() {
        List<Badge> mockBadges = List.of(
                new Badge(1, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "5 events RSVP'd"),
                new Badge(2, "First Timer", "/static/images/badges/first_timer.png", "1 event attended")
        );

        when(repo.getBadgesForUser(123)).thenReturn(mockBadges);

        List<Badge> result = service.getBadgesForUser(123);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("RSVP Starter", result.get(0).name());
        assertEquals("First Timer", result.get(1).name());

        verify(repo, times(1)).getBadgesForUser(123);
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoEarnedBadges() {
        when(repo.getBadgesForUser(999)).thenReturn(List.of());

        List<Badge> result = service.getBadgesForUser(999);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repo, times(1)).getBadgesForUser(999);
    }
}
