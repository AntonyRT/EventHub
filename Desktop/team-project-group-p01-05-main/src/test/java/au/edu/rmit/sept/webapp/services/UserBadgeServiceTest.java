package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.models.UserBadge;
import au.edu.rmit.sept.webapp.repositories.UserBadgeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class UserBadgeServiceTest {

    @Autowired
    private UserBadgeServiceImpl userBadgeService;

    @MockBean
    private UserBadgeRepository userBadgeRepository;

    private UserBadge testUserBadge;
    private User testUser;
    private Badge testBadge;

    @BeforeEach
    void setUp() {
        testUserBadge = new UserBadge(1, 1, 1, LocalDateTime.now());
        testUser = new User(1, "testuser", "testuser@example.com", "password123", "ROLE_PARTICIPANT", true);
        testBadge = new Badge(1, "First Timer", "/static/images/badges/first_timer.png", "1 event attended");
    }

    // Tests for awardBadge method

    @Test
    void shouldAwardBadgeWhenUserHasNotEarnedIt() {
        when(userBadgeRepository.hasUserEarnedBadge(1, 1)).thenReturn(false);
        when(userBadgeRepository.getUserBadge(1, 1)).thenReturn(testUserBadge);

        UserBadge result = userBadgeService.awardBadge(1, 1);

        assertNotNull(result);
        assertEquals(testUserBadge, result);
        verify(userBadgeRepository, times(1)).hasUserEarnedBadge(1, 1);
        verify(userBadgeRepository, times(1)).save(any(UserBadge.class));
        verify(userBadgeRepository, times(1)).getUserBadge(1, 1);
    }

    @Test
    void shouldReturnExistingBadgeWhenUserAlreadyEarnedIt() {
        when(userBadgeRepository.hasUserEarnedBadge(1, 1)).thenReturn(true);
        when(userBadgeRepository.getUserBadge(1, 1)).thenReturn(testUserBadge);

        UserBadge result = userBadgeService.awardBadge(1, 1);

        assertNotNull(result);
        assertEquals(testUserBadge, result);
        verify(userBadgeRepository, times(1)).hasUserEarnedBadge(1, 1);
        verify(userBadgeRepository, never()).save(any(UserBadge.class));
        verify(userBadgeRepository, times(1)).getUserBadge(1, 1);
    }

    @Test
    void shouldAwardMultipleDifferentBadges() {
        UserBadge badge1 = new UserBadge(1, 1, 1, LocalDateTime.now());
        UserBadge badge2 = new UserBadge(2, 1, 2, LocalDateTime.now());

        when(userBadgeRepository.hasUserEarnedBadge(1, 1)).thenReturn(false);
        when(userBadgeRepository.hasUserEarnedBadge(1, 2)).thenReturn(false);
        when(userBadgeRepository.getUserBadge(1, 1)).thenReturn(badge1);
        when(userBadgeRepository.getUserBadge(1, 2)).thenReturn(badge2);

        UserBadge result1 = userBadgeService.awardBadge(1, 1);
        UserBadge result2 = userBadgeService.awardBadge(1, 2);

        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(1, result1.badgeId());
        assertEquals(2, result2.badgeId());
        verify(userBadgeRepository, times(2)).save(any(UserBadge.class));
    }

    @Test
    void shouldHandleIdempotentBadgeAwarding() {
        when(userBadgeRepository.hasUserEarnedBadge(1, 1))
                .thenReturn(false)
                .thenReturn(true)
                .thenReturn(true);
        when(userBadgeRepository.getUserBadge(1, 1)).thenReturn(testUserBadge);

        UserBadge result1 = userBadgeService.awardBadge(1, 1);
        UserBadge result2 = userBadgeService.awardBadge(1, 1);
        UserBadge result3 = userBadgeService.awardBadge(1, 1);

        assertNotNull(result1);
        assertNotNull(result2);
        assertNotNull(result3);
        verify(userBadgeRepository, times(1)).save(any(UserBadge.class));
        verify(userBadgeRepository, times(3)).getUserBadge(1, 1);
    }

    // Tests for getUserBadge method

    @Test
    void shouldReturnUserBadgeWhenExists() {
        when(userBadgeRepository.getUserBadge(1, 1)).thenReturn(testUserBadge);

        UserBadge result = userBadgeService.getUserBadge(1, 1);

        assertNotNull(result);
        assertEquals(testUserBadge, result);
        assertEquals(1, result.userId());
        assertEquals(1, result.badgeId());
        verify(userBadgeRepository, times(1)).getUserBadge(1, 1);
    }

    @Test
    void shouldReturnNullWhenUserBadgeNotFound() {
        when(userBadgeRepository.getUserBadge(999, 999)).thenReturn(null);

        UserBadge result = userBadgeService.getUserBadge(999, 999);

        assertNull(result);
        verify(userBadgeRepository, times(1)).getUserBadge(999, 999);
    }

    // Tests for hasUserEarnedBadge method

    @Test
    void shouldReturnTrueWhenUserHasEarnedBadge() {
        when(userBadgeRepository.hasUserEarnedBadge(1, 1)).thenReturn(true);

        boolean result = userBadgeService.hasUserEarnedBadge(1, 1);

        assertTrue(result);
        verify(userBadgeRepository, times(1)).hasUserEarnedBadge(1, 1);
    }

    @Test
    void shouldReturnFalseWhenUserHasNotEarnedBadge() {
        when(userBadgeRepository.hasUserEarnedBadge(1, 999)).thenReturn(false);

        boolean result = userBadgeService.hasUserEarnedBadge(1, 999);

        assertFalse(result);
        verify(userBadgeRepository, times(1)).hasUserEarnedBadge(1, 999);
    }

    @Test
    void shouldReturnFalseForNonExistentUser() {
        when(userBadgeRepository.hasUserEarnedBadge(999, 1)).thenReturn(false);

        boolean result = userBadgeService.hasUserEarnedBadge(999, 1);

        assertFalse(result);
        verify(userBadgeRepository, times(1)).hasUserEarnedBadge(999, 1);
    }

    // Tests for getUserByUserBadgeId method

    @Test
    void shouldReturnUserWhenUserBadgeExists() {
        when(userBadgeRepository.getUserByUserBadgeId(1)).thenReturn(testUser);

        User result = userBadgeService.getUserByUserBadgeId(1);

        assertNotNull(result);
        assertEquals(testUser, result);
        assertEquals(1, result.userId());
        assertEquals("testuser", result.username());
        verify(userBadgeRepository, times(1)).getUserByUserBadgeId(1);
    }

    @Test
    void shouldReturnNullWhenUserBadgeIdNotFound() {
        when(userBadgeRepository.getUserByUserBadgeId(999)).thenReturn(null);

        User result = userBadgeService.getUserByUserBadgeId(999);

        assertNull(result);
        verify(userBadgeRepository, times(1)).getUserByUserBadgeId(999);
    }

    // Tests for getBadgeByUserBadgeId method

    @Test
    void shouldReturnBadgeWhenUserBadgeExists() {
        when(userBadgeRepository.getBadgeByUserBadgeId(1)).thenReturn(testBadge);

        Badge result = userBadgeService.getBadgeByUserBadgeId(1);

        assertNotNull(result);
        assertEquals(testBadge, result);
        assertEquals(1, result.badgeId());
        assertEquals("First Timer", result.name());
        verify(userBadgeRepository, times(1)).getBadgeByUserBadgeId(1);
    }

    @Test
    void shouldReturnNullWhenBadgeNotFoundForUserBadgeId() {
        when(userBadgeRepository.getBadgeByUserBadgeId(999)).thenReturn(null);

        Badge result = userBadgeService.getBadgeByUserBadgeId(999);

        assertNull(result);
        verify(userBadgeRepository, times(1)).getBadgeByUserBadgeId(999);
    }
}
