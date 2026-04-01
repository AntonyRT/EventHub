package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.services.BadgeService;
import au.edu.rmit.sept.webapp.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {
    private static String ADMIN_USERS_URL = "/admin/users";
    private static String PROFILE_URL = "/profile";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private UserService userService;

    @MockBean
    private BadgeService badgeService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDisplayAllUsers() throws Exception {
        // Mock user data
        List<User> mockUsers = List.of(
            new User(1, "participant", "participant@email.com", "password", "ROLE_PARTICIPANT", true),
            new User(2, "manager", "manager@email.com", "password", "ROLE_EVENT_MANAGER", true),
            new User(3, "admin", "admin@email.com", "password", "ROLE_ADMIN", true)
        );
        when(userService.listAllUsersSorted("username", "asc")).thenReturn(mockUsers);

        mvc.perform(get(ADMIN_USERS_URL))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("participant"),
                        containsString("manager"),
                        containsString("admin"),
                        containsString("ROLE_PARTICIPANT"),
                        containsString("ROLE_EVENT_MANAGER"),
                        containsString("ROLE_ADMIN")
                )));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowSortingByUsername() throws Exception {
        // Mock sorted user data
        List<User> mockUsers = List.of(
            new User(3, "admin", "admin@email.com", "password", "ROLE_ADMIN", true),
            new User(2, "manager", "manager@email.com", "password", "ROLE_EVENT_MANAGER", true),
            new User(1, "participant", "participant@email.com", "password", "ROLE_PARTICIPANT", true)
        );
        when(userService.listAllUsersSorted("username", "asc")).thenReturn(mockUsers);

        mvc.perform(get(ADMIN_USERS_URL)
                        .param("sort", "username")
                        .param("dir", "asc"))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("Username"),
                        containsString("participant"),
                        containsString("manager"),
                        containsString("admin")
                )));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldShowMessageWhenNoUsersExist() throws Exception {
        // Mock empty user list
        when(userService.listAllUsersSorted("username", "asc")).thenReturn(List.of());

        mvc.perform(get(ADMIN_USERS_URL)
                        .param("empty", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No user accounts found.")));
    }

    @Test
    @WithMockUser(username = "testuser")
    void shouldDisplayUserProfile() throws Exception {
        // Mock user data
        User mockUser = new User(1, "testuser", "testuser@email.com", "password", "ROLE_PARTICIPANT", true);
        when(userService.findByUsername("testuser")).thenReturn(mockUser);
        when(badgeService.getBadgesForUser(1)).thenReturn(List.of());

        mvc.perform(get(PROFILE_URL))
                .andExpect(status().isOk())
                .andExpect(view().name("user/view-account"))
                .andExpect(content().string(containsString("My Account")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminUsersList_shouldIncludeBadgeCounts() throws Exception {
        // Mock user data
        List<User> mockUsers = List.of(
            new User(1, "participant", "participant@email.com", "password", "ROLE_PARTICIPANT", true),
            new User(2, "manager", "manager@email.com", "password", "ROLE_EVENT_MANAGER", true)
        );
        when(userService.listAllUsersSorted("username", "asc")).thenReturn(mockUsers);

        // Mock badge counts for each user
        Map<Integer, Integer> badgeCounts = new HashMap<>();
        badgeCounts.put(1, 3); // participant has 3 badges
        badgeCounts.put(2, 1); // manager has 1 badge
        when(badgeService.getBadgeCountForUsers(List.of(1, 2))).thenReturn(badgeCounts);

        mvc.perform(get(ADMIN_USERS_URL))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attributeExists("badgeCounts"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminViewUserBadges_shouldDisplayUserBadges() throws Exception {
        // Mock user data
        User mockUser = new User(1, "participant", "participant@email.com", "password", "ROLE_PARTICIPANT", true);
    when(userService.findById(1)).thenReturn(mockUser);

        // Mock badges for this user
        List<Badge> mockBadges = List.of(
            new Badge(1, "First Timer", "/static/images/badges/first_timer.png", "Attend your first event"),
            new Badge(2, "RSVP Starter", "/static/images/badges/rsvp_starter.png", "RSVP to 5 events")
        );
        when(badgeService.getBadgesForUser(1)).thenReturn(mockBadges);

        mvc.perform(get("/admin/users/1/badges"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-badges"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attributeExists("userBadges"))
                .andExpect(model().attribute("user", mockUser))
                .andExpect(model().attribute("userBadges", mockBadges));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminViewUserBadges_shouldHandleNoBadges() throws Exception {
        // Mock user with no badges
        User mockUser = new User(1, "newuser", "newuser@email.com", "password", "ROLE_PARTICIPANT", true);
    when(userService.findById(1)).thenReturn(mockUser);
        when(badgeService.getBadgesForUser(1)).thenReturn(List.of());

        mvc.perform(get("/admin/users/1/badges"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-badges"))
                .andExpect(model().attribute("userBadges", List.of()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminViewUserBadges_shouldAllowAccessToAdmin() throws Exception {
        // Mock user data
        User mockUser = new User(1, "testuser", "testuser@email.com", "password", "ROLE_PARTICIPANT", true);
    when(userService.findById(1)).thenReturn(mockUser);
        when(badgeService.getBadgesForUser(1)).thenReturn(List.of());

        mvc.perform(get("/admin/users/1/badges"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-badges"));
    }

    @Test
    @WithMockUser(roles = "EVENT_MANAGER")
    void adminViewUserBadges_shouldAllowAccessToEventManager() throws Exception {
        // Mock user data
        User mockUser = new User(1, "testuser", "testuser@email.com", "password", "ROLE_EVENT_MANAGER", true);
    when(userService.findById(1)).thenReturn(mockUser);
        when(badgeService.getBadgesForUser(1)).thenReturn(List.of());

        mvc.perform(get("/admin/users/1/badges"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-badges"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserEnabled_shouldDisableUser() throws Exception {
        int userId = 10;
        User mockUser = org.mockito.Mockito.mock(User.class);
        org.mockito.Mockito.when(mockUser.enabled()).thenReturn(true);
        org.mockito.Mockito.when(userService.findById(userId)).thenReturn(mockUser);

        mvc.perform(post("/admin/users/" + userId + "/toggle").with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/users"));

        org.mockito.Mockito.verify(userService).updateUserEnabled(userId, false);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldEnableUser() throws Exception {
        int userId = 11;
        User mockUser = org.mockito.Mockito.mock(User.class);
        org.mockito.Mockito.when(mockUser.enabled()).thenReturn(false);
        org.mockito.Mockito.when(userService.findById(userId)).thenReturn(mockUser);

        mvc.perform(post("/admin/users/" + userId + "/toggle").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        org.mockito.Mockito.verify(userService).updateUserEnabled(userId, true);
    }   


}
