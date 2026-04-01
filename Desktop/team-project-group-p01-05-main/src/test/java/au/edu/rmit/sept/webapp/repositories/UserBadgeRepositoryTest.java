package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.models.UserBadge;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class UserBadgeRepositoryTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Flyway flyway;

    private UserBadgeRepository repo;

    @BeforeEach
    void setUp() {
        flyway.migrate();
        repo = new UserBadgeRepositoryImpl(dataSource);
    }

    @AfterEach
    void tearDown() {
        flyway.clean();
    }

    @Test
    void shouldSaveUserBadge() {
        UserBadge userBadge = new UserBadge(0, 1, 1, LocalDateTime.now());

        repo.save(userBadge);

        UserBadge result = repo.getUserBadge(1, 1);
        assertNotNull(result);
        assertEquals(1, result.userId());
        assertEquals(1, result.badgeId());
        assertNotNull(result.earnedAt());
    }

    @Test
    void shouldGetUserBadgeByUserIdAndBadgeId() {
        UserBadge userBadge = new UserBadge(0, 1, 1, LocalDateTime.now());
        repo.save(userBadge);

        UserBadge result = repo.getUserBadge(1, 1);

        assertNotNull(result);
        assertEquals(1, result.userId());
        assertEquals(1, result.badgeId());
    }

    @Test
    void shouldReturnNullWhenUserBadgeNotFound() {
        UserBadge result = repo.getUserBadge(999, 999);

        assertNull(result);
    }

    @Test
    void shouldCheckIfUserEarnedBadge() {
        UserBadge userBadge = new UserBadge(0, 1, 1, LocalDateTime.now());
        repo.save(userBadge);

        boolean earned = repo.hasUserEarnedBadge(1, 1);

        assertTrue(earned);
    }

    @Test
    void shouldReturnFalseWhenUserHasNotEarnedBadge() {
        boolean earned = repo.hasUserEarnedBadge(999, 999);

        assertFalse(earned);
    }

    @Test
    void shouldGetUserByUserBadgeId() {
        UserBadge userBadge = new UserBadge(0, 1, 1, LocalDateTime.now());
        repo.save(userBadge);

        UserBadge saved = repo.getUserBadge(1, 1);

        User user = repo.getUserByUserBadgeId(saved.userBadgeId());

        assertNotNull(user);
        assertEquals(1, user.userId());
        assertNotNull(user.username());
    }

    @Test
    void shouldReturnNullWhenGettingUserForInvalidUserBadgeId() {
        User user = repo.getUserByUserBadgeId(999);

        assertNull(user);
    }

    @Test
    void shouldGetBadgeByUserBadgeId() {
        UserBadge userBadge = new UserBadge(0, 1, 1, LocalDateTime.now());
        repo.save(userBadge);

        UserBadge saved = repo.getUserBadge(1, 1);

        Badge badge = repo.getBadgeByUserBadgeId(saved.userBadgeId());

        assertNotNull(badge);
        assertEquals(1, badge.badgeId());
        assertNotNull(badge.name());
    }

    @Test
    void shouldReturnNullWhenGettingBadgeForInvalidUserBadgeId() {
        Badge badge = repo.getBadgeByUserBadgeId(999);

        assertNull(badge);
    }

    @Test
    void shouldReturnNullWhenNoUserBadgesExist() throws Exception {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM user_badges");
        }

        UserBadge result = repo.getUserBadge(1, 1);

        assertNull(result);
    }

    @Test
    void shouldSaveMultipleUserBadges() {
        UserBadge userBadge1 = new UserBadge(0, 1, 1, LocalDateTime.now());
        UserBadge userBadge2 = new UserBadge(0, 1, 2, LocalDateTime.now());

        repo.save(userBadge1);
        repo.save(userBadge2);

        assertTrue(repo.hasUserEarnedBadge(1, 1));
        assertTrue(repo.hasUserEarnedBadge(1, 2));
    }
};