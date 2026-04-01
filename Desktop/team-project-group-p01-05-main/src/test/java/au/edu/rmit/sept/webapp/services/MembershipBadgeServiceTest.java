package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;

@SpringBootTest
class MembershipBadgeServiceTest {

    @Autowired
    private MembershipBadgeServiceImpl membershipBadgeService;

    @MockBean
    private UserService userService;

    @MockBean
    private UserBadgeService userBadgeService;

    @Test
    void shouldAwardNewMemberBadgeAfter30Days() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(30);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService).awardBadge(1, 5);
        verify(userBadgeService, never()).awardBadge(1, 6);
        verify(userBadgeService, never()).awardBadge(1, 7);
    }

    @Test
    void shouldNotAwardNewMemberBadgeBefore30Days() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(29);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService, never()).awardBadge(1, 5);
        verify(userBadgeService, never()).awardBadge(1, 6);
        verify(userBadgeService, never()).awardBadge(1, 7);
    }

    @Test
    void shouldAwardLoyalMemberBadgeAfter180Days() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(180);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService).awardBadge(1, 5);
        verify(userBadgeService).awardBadge(1, 6);
        verify(userBadgeService, never()).awardBadge(1, 7);
    }

    @Test
    void shouldNotAwardLoyalMemberBadgeBefore180Days() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(179);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService).awardBadge(1, 5);
        verify(userBadgeService, never()).awardBadge(1, 6);
        verify(userBadgeService, never()).awardBadge(1, 7);
    }

    @Test
    void shouldAwardVeteranMemberBadgeAfter365Days() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(365);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService).awardBadge(1, 5);
        verify(userBadgeService).awardBadge(1, 6);
        verify(userBadgeService).awardBadge(1, 7);
    }

    @Test
    void shouldNotAwardVeteranMemberBadgeBefore365Days() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(364);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService).awardBadge(1, 5);
        verify(userBadgeService).awardBadge(1, 6);
        verify(userBadgeService, never()).awardBadge(1, 7);
    }

    @Test
    void shouldAwardAllBadgesForVeryOldAccount() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(500);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService).awardBadge(1, 5);
        verify(userBadgeService).awardBadge(1, 6);
        verify(userBadgeService).awardBadge(1, 7);
    }

    @Test
    void shouldHandleNewAccount() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now;
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService, never()).awardBadge(anyInt(), anyInt());
    }

    @Test
    void shouldCheckAndAwardForSpecificUser() {
        LocalDateTime dateCreated = LocalDateTime.now().minusDays(100);
        User user = new User(1, "testuser", "testuser@email.com", "password", "ROLE_PARTICIPANT", true, 0, 0, dateCreated);
        
    when(userService.findById(1)).thenReturn(user);
        
        membershipBadgeService.checkAndAwardMembershipBadgesForUser(1);
        
    verify(userService).findById(1);
        verify(userBadgeService).awardBadge(1, 5);
        verify(userBadgeService, never()).awardBadge(1, 6);
        verify(userBadgeService, never()).awardBadge(1, 7);
    }

    @Test
    void shouldHandleNullUser() {
    when(userService.findById(999)).thenReturn(null);
        
        membershipBadgeService.checkAndAwardMembershipBadgesForUser(999);
        
    verify(userService).findById(999);
        verify(userBadgeService, never()).awardBadge(anyInt(), anyInt());
    }

    @Test
    void shouldProcessMultipleUsersInScheduledJob() {
        LocalDateTime dateCreated1 = LocalDateTime.now().minusDays(40);
        LocalDateTime dateCreated2 = LocalDateTime.now().minusDays(200);
        LocalDateTime dateCreated3 = LocalDateTime.now().minusDays(400);

        User user1 = new User(1, "user1", "user1@email.com", "pass", "ROLE_PARTICIPANT", true, 0, 0, dateCreated1);
        User user2 = new User(2, "user2", "user2@email.com", "pass", "ROLE_PARTICIPANT", true, 0, 0, dateCreated2);
        User user3 = new User(3, "user3", "user3@email.com", "pass", "ROLE_PARTICIPANT", true, 0, 0, dateCreated3);

        when(userService.listAllUsers()).thenReturn(Arrays.asList(user1, user2, user3));
        
        membershipBadgeService.checkAndAwardMembershipBadges();
        
        verify(userService).listAllUsers();
        
        verify(userBadgeService).awardBadge(1, 5);
        verify(userBadgeService, never()).awardBadge(1, 6);
        
        verify(userBadgeService).awardBadge(2, 5);
        verify(userBadgeService).awardBadge(2, 6);
        verify(userBadgeService, never()).awardBadge(2, 7);
        
        verify(userBadgeService).awardBadge(3, 5);
        verify(userBadgeService).awardBadge(3, 6);
        verify(userBadgeService).awardBadge(3, 7);
    }

    @Test
    void shouldHandleEmptyUserList() {
        when(userService.listAllUsers()).thenReturn(Collections.emptyList());
        
        membershipBadgeService.checkAndAwardMembershipBadges();
        
        verify(userService).listAllUsers();
        verify(userBadgeService, never()).awardBadge(anyInt(), anyInt());
    }

    @Test
    void shouldSkipUsersWithNullDateCreated() {
        User userWithoutDate = new User(1, "user1", "user1@email.com", "pass", "ROLE_PARTICIPANT", true, 0, 0, null);
        
        when(userService.listAllUsers()).thenReturn(Arrays.asList(userWithoutDate));
        
        membershipBadgeService.checkAndAwardMembershipBadges();
        
        verify(userService).listAllUsers();
        verify(userBadgeService, never()).awardBadge(anyInt(), anyInt());
    }

    @Test
    void shouldHandleExactly30Days() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(30);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService).awardBadge(1, 5);
    }

    @Test
    void shouldHandleExactly180Days() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(180);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService).awardBadge(1, 6);
    }

    @Test
    void shouldHandleExactly365Days() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateCreated = now.minusDays(365);
        
        membershipBadgeService.awardMembershipBadgesForUser(1, dateCreated, now);
        
        verify(userBadgeService).awardBadge(1, 7);
    }
}

