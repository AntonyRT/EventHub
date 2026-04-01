package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class UserServiceTest {

    @Autowired
    private UserServiceImpl userService;

    @MockBean
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User(1, "testuser", "testuser@eventhub.com", "password123", "ROLE_PARTICIPANT", true);
    }

    // Tests for getUserIdByUsername method

    @Test
    void shouldReturnUserIdWhenUserExists() {
        when(userRepository.getUserIdByUsername("testuser")).thenReturn(1);

        int userId = userService.getUserIdByUsername("testuser");

        assertEquals(1, userId);
        verify(userRepository, times(1)).getUserIdByUsername("testuser");
    }

    @Test
    void shouldReturnCorrectUserIdForParticipant() {
        when(userRepository.getUserIdByUsername("participant")).thenReturn(1);

        int userId = userService.getUserIdByUsername("participant");

        assertEquals(1, userId);
        verify(userRepository, times(1)).getUserIdByUsername("participant");
    }

    @Test
    void shouldReturnCorrectUserIdForManager() {
        when(userRepository.getUserIdByUsername("manager")).thenReturn(2);

        int userId = userService.getUserIdByUsername("manager");

        assertEquals(2, userId);
        verify(userRepository, times(1)).getUserIdByUsername("manager");
    }

    @Test
    void shouldReturnCorrectUserIdForAdmin() {
        when(userRepository.getUserIdByUsername("admin")).thenReturn(3);

        int userId = userService.getUserIdByUsername("admin");

        assertEquals(3, userId);
        verify(userRepository, times(1)).getUserIdByUsername("admin");
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundForGetUserId() {
        when(userRepository.getUserIdByUsername("nonexistent"))
                .thenThrow(new IllegalArgumentException("User not found: nonexistent"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.getUserIdByUsername("nonexistent")
        );
        
        assertEquals("User not found: nonexistent", exception.getMessage());
        verify(userRepository, times(1)).getUserIdByUsername("nonexistent");
    }

    @Test
    void shouldThrowExceptionWhenEmptyUsernameForGetUserId() {
        when(userRepository.getUserIdByUsername(""))
                .thenThrow(new IllegalArgumentException("User not found: "));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.getUserIdByUsername("")
        );
        
        assertEquals("User not found: ", exception.getMessage());
        verify(userRepository, times(1)).getUserIdByUsername("");
    }

    @Test
    void shouldThrowExceptionWhenNullUsernameForGetUserId() {
        when(userRepository.getUserIdByUsername(null))
                .thenThrow(new IllegalArgumentException("User not found: null"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.getUserIdByUsername(null)
        );
        
        assertEquals("User not found: null", exception.getMessage());
        verify(userRepository, times(1)).getUserIdByUsername(null);
    }

    // Tests for findByUsername method

    @Test
    void shouldReturnUserWhenUserExists() {
        when(userRepository.findByUsername("testuser")).thenReturn(testUser);

        User result = userService.findByUsername("testuser");

        assertNotNull(result);
        assertEquals(testUser, result);
        assertEquals(1, result.userId());
        assertEquals("testuser", result.username());
        assertEquals("password123", result.password());
        assertEquals("ROLE_PARTICIPANT", result.role());
        assertTrue(result.enabled());
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    void shouldReturnParticipantUser() {
        User participantUser = new User(1, "participant", "participant@eventhub.com", "participant", "ROLE_PARTICIPANT", true);
        when(userRepository.findByUsername("participant")).thenReturn(participantUser);

        User result = userService.findByUsername("participant");

        assertNotNull(result);
        assertEquals(participantUser, result);
        assertEquals(1, result.userId());
        assertEquals("participant", result.username());
        assertEquals("ROLE_PARTICIPANT", result.role());
        assertTrue(result.enabled());
        verify(userRepository, times(1)).findByUsername("participant");
    }

    @Test
    void shouldReturnManagerUser() {
        User managerUser = new User(2, "manager", "manager@eventhub.com", "manager", "ROLE_EVENT_MANAGER", true);
        when(userRepository.findByUsername("manager")).thenReturn(managerUser);

        User result = userService.findByUsername("manager");

        assertNotNull(result);
        assertEquals(managerUser, result);
        assertEquals(2, result.userId());
        assertEquals("manager", result.username());
        assertEquals("ROLE_EVENT_MANAGER", result.role());
        assertTrue(result.enabled());
        verify(userRepository, times(1)).findByUsername("manager");
    }

    @Test
    void shouldReturnAdminUser() {
        User adminUser = new User(3, "admin", "admin@eventhub.com", "admin", "ROLE_ADMIN", true);
        when(userRepository.findByUsername("admin")).thenReturn(adminUser);

        User result = userService.findByUsername("admin");

        assertNotNull(result);
        assertEquals(adminUser, result);
        assertEquals(3, result.userId());
        assertEquals("admin", result.username());
        assertEquals("ROLE_ADMIN", result.role());
        assertTrue(result.enabled());
        verify(userRepository, times(1)).findByUsername("admin");
    }

    @Test
    void shouldReturnNullWhenUserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(null);

        User result = userService.findByUsername("nonexistent");

        assertNull(result);
        verify(userRepository, times(1)).findByUsername("nonexistent");
    }

    @Test
    void shouldReturnNullWhenEmptyUsername() {
        when(userRepository.findByUsername("")).thenReturn(null);

        User result = userService.findByUsername("");

        assertNull(result);
        verify(userRepository, times(1)).findByUsername("");
    }

    @Test
    void shouldReturnNullWhenNullUsername() {
        when(userRepository.findByUsername(null)).thenReturn(null);

        User result = userService.findByUsername(null);

        assertNull(result);
        verify(userRepository, times(1)).findByUsername(null);
    }

    @Test
    void shouldReturnUsersFromRepository() {
        List<User> mockUsers =  List.of(
                new User(1, "alice", "alice@eventhub.com", "pw1", "ROLE_ADMIN", true),
                new User(2,"bob", "bob@eventhub.com", "pw2", "ROLE_PARTICIPANT", true)
        );
        when(userRepository.listAllUsers()).thenReturn(mockUsers);

        List<User> result = userService.listAllUsers();

        assertThat(result).isEqualTo(mockUsers);
        verify(userRepository).listAllUsers();
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryReturnsEmpty() {
        when(userRepository.listAllUsers()).thenReturn(List.of());

        List<User> result = userService.listAllUsers();

        assertThat(result).isEmpty();
        verify(userRepository).listAllUsers();
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldCallRepositoryWithSortParameters() {
        List<User> mockUsers = List.of(new User(1, "alice", "alice@eventhub.com", "pw1", "ROLE_ADMIN", true));
        when(userRepository.listAllUsersSorted("username", "ASC")).thenReturn(mockUsers);

        List<User> result = userService.listAllUsersSorted("username", "ASC");

        assertThat(result).isEqualTo(mockUsers);
        verify(userRepository).listAllUsersSorted("username", "ASC");
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void shouldDefaultToUsernameAscendingWhenInputsInvalid() {
        List<User> mockUsers = List.of(new User(1, "admin", "admin@eventhub.com", "pw", "ROLE_ADMIN", true));
        when(userRepository.listAllUsersSorted("username", "ASC")).thenReturn(mockUsers);

        // Null and empty strings to simulate missing parameters
        List<User> result1 = userService.listAllUsersSorted(null, null);
        List<User> result2 = userService.listAllUsersSorted("", "");

        assertThat(result1).isEqualTo(mockUsers);
        assertThat(result2).isEqualTo(mockUsers);

        // verify that fallback values were used
        verify(userRepository, times(2)).listAllUsersSorted("username", "ASC");
        verifyNoMoreInteractions(userRepository);
    }

    // Tests for updateUserEnabled method

    @Test
    void shouldDisableUser() {
        int userId = 1;
        // Simulate disabling user
        doNothing().when(userRepository).updateUserEnabled(userId, false);
        userService.updateUserEnabled(userId, false);
        verify(userRepository, times(1)).updateUserEnabled(userId, false);
    }

    @Test
    void shouldEnableUser() {
        int userId = 2;
        // Simulate enabling user
        doNothing().when(userRepository).updateUserEnabled(userId, true);
        userService.updateUserEnabled(userId, true);
        verify(userRepository, times(1)).updateUserEnabled(userId, true);
    }
}
