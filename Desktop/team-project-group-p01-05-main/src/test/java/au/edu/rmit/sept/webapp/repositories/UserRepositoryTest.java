package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.User;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class UserRepositoryTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Flyway flyway;

    private UserRepository repo;

    @BeforeEach
    void setUp() {
        flyway.clean();
        flyway.migrate();
        repo = new UserRepositoryImpl(dataSource);
    }

    @AfterEach
    void tearDown() {
        flyway.clean();
    }

    @Test
    void shouldFindUserByUsername() {
        User user = repo.findByUsername("participant");

        assertNotNull(user, "User should be found");
        assertEquals(1, user.userId());
        assertEquals("participant", user.username());
        assertEquals("participant", user.password());
        assertEquals("ROLE_PARTICIPANT", user.role());
        assertTrue(user.enabled());
    }

    @Test
    void shouldFindManagerUserByUsername() {
        User user = repo.findByUsername("manager");

        assertNotNull(user, "Manager user should be found");
        assertEquals(4, user.userId());
        assertEquals("manager", user.username());
        assertEquals("manager", user.password());
        assertEquals("ROLE_EVENT_MANAGER", user.role());
        assertTrue(user.enabled());
    }

    @Test
    void shouldFindAdminUserByUsername() {
        User user = repo.findByUsername("admin");

        assertNotNull(user, "Admin user should be found");
        assertEquals(7, user.userId());
        assertEquals("admin", user.username());
        assertEquals("admin", user.password());
        assertEquals("ROLE_ADMIN", user.role());
        assertTrue(user.enabled());
    }

    @Test
    void shouldReturnNullForNonExistentUser() {
        User user = repo.findByUsername("nonexistent");

        assertNull(user, "Non-existent user should return null");
    }

    @Test
    void shouldReturnNullForEmptyUsername() {
        User user = repo.findByUsername("");

        assertNull(user, "Empty username should return null");
    }

    @Test
    void shouldGetUserIdByUsername() {
        int userId = repo.getUserIdByUsername("participant");

        assertEquals(1, userId, "Should return correct user ID for participant");
    }

    @Test
    void shouldGetManagerUserIdByUsername() {
        int userId = repo.getUserIdByUsername("manager");

        assertEquals(4, userId, "Should return correct user ID for manager");
    }

    @Test
    void shouldGetAdminUserIdByUsername() {
        int userId = repo.getUserIdByUsername("admin");

        assertEquals(7, userId, "Should return correct user ID for admin");
    }

    @Test
    void shouldThrowExceptionForNonExistentUsernameWhenGettingId() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> repo.getUserIdByUsername("nonexistent"),
            "Should throw IllegalArgumentException for non-existent user"
        );

        assertEquals("User not found: nonexistent", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionForEmptyUsernameWhenGettingId() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> repo.getUserIdByUsername(""),
            "Should throw IllegalArgumentException for empty username"
        );

        assertEquals("User not found: ", exception.getMessage());
    }


    @Test
    void shouldGetCustomUserIdByUsername() throws SQLException {
        insertTestUser("customuser", "customuser@eventhub.com","custompass", "ROLE_CUSTOM", true, 100);

        int userId = repo.getUserIdByUsername("customuser");

        assertEquals(8, userId, "Should return correct user ID for custom user");
    }

    private void insertTestUser(String username, String email, String password, String role, boolean enabled, int userId) throws SQLException {
        String sql = "INSERT INTO USERS (username, email, password, role, enabled) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.setBoolean(5, enabled);
            
            ps.executeUpdate();
        }
    }
    // To clear all users before inserting
    private void resetTable() throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM EVENTS")) {
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM USERS")) {
                ps2.executeUpdate();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to reset tables", e);
        }
    }

    // To insert users for testing
    private void insertUser(String username, String email, String password, String role, boolean enabled) throws Exception {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO USERS (username, email, password, role, enabled) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.setBoolean(5, enabled);
            ps.executeUpdate();
        }
    }

    // To test display of all users
    @Test
    void shouldListAllUsers() throws Exception {
        resetTable();
        insertUser("alice", "alice@eventhub.com", "alice1","ROLE_ADMIN", true);

        List<User> users = repo.listAllUsers();

        assertNotNull(users);
        assertFalse(users.isEmpty());
        assertEquals("alice", users.get(0).username());
        assertEquals("ROLE_ADMIN", users.get(0).role());
        assertTrue(users.get(0).enabled());
    }

    // To sort by column headers
    @Test
    void shouldSortUsersByUsernameAsc() throws Exception {
        resetTable();
        insertUser("charlie","charlie@eventhub.com", "charlie1","ROLE_PARTICIPANT", true);
        insertUser("bob","bob@eventhub.com", "bob1","ROLE_PARTICIPANT", true);
        insertUser("alice","alice@eventhub.com", "alice1","ROLE_EVENT_MANAGER", true);

        List<User> users = repo.listAllUsersSorted("username", "ASC");

        assertNotNull(users);
        assertEquals(3, users.size());
        assertEquals("alice", users.get(0).username());
        assertEquals("bob", users.get(1).username());
        assertEquals("charlie", users.get(2).username());
    }

    @Test
    void shouldSortUsersByRoleDesc() throws Exception {
        resetTable();
        insertUser("alice","alice@eventhub.com", "alice1","ROLE_EVENT_MANAGER", true);
        insertUser("bob", "bob@eventhub.com","bob1","ROLE_PARTICIPANT", true);
        insertUser("charlie", "charlie@eventhub.com","charlie1","ROLE_ADMIN", true);

        List<User> users = repo.listAllUsersSorted("role", "DESC");

        assertNotNull(users);
        assertEquals(3, users.size());
        // "ROLE_PARTICIPANT" > "ROLE_EVENT_MANAGER" > "ROLE_ADMIN"
        assertEquals("bob", users.get(0).username());
        assertEquals("alice", users.get(1).username());
        assertEquals("charlie", users.get(2).username());
    }

    // To handle empty user table
    @Test
    void shouldReturnEmptyListWhenNoUsersExist() throws Exception {
        resetTable();

        List<User> users = repo.listAllUsers();

        assertNotNull(users);
        assertTrue(users.isEmpty());
    }

    // Tests for updateUserEnabled (disable/enable user)

    @Test
    void shouldDisableUser() throws Exception {
        resetTable();
        insertUser("bob", "bob@eventhub.com", "bob1", "ROLE_PARTICIPANT", true);
        int userId = repo.getUserIdByUsername("bob");

        // Disable user
        repo.updateUserEnabled(userId, false);
        User user = repo.findById(userId);
        assertNotNull(user);
        assertFalse(user.enabled(), "User should be disabled");
    }

    @Test
    void shouldEnableUser() throws Exception {
        resetTable();
        insertUser("alice", "alice@eventhub.com", "alice1", "ROLE_ADMIN", false);
        int userId = repo.getUserIdByUsername("alice");

        // Enable user
        repo.updateUserEnabled(userId, true);
        User user = repo.findById(userId);
        assertNotNull(user);
        assertTrue(user.enabled(), "User should be enabled");
    }

    @Test
    void shouldRenableUser() throws Exception {
        resetTable();
        insertUser("alice", "alice@eventhub.com", "alice1", "ROLE_ADMIN", true);
        int userId = repo.getUserIdByUsername("alice");

        User user = repo.findById(userId);
        assertNotNull(user);

        // Disable user
        repo.updateUserEnabled(userId, false);
        assertFalse(!user.enabled(), "User should be disabled");

        // Re-enable user
        repo.updateUserEnabled(userId, true);
        assertTrue(user.enabled(), "User should be re-enabled");
    }
}
