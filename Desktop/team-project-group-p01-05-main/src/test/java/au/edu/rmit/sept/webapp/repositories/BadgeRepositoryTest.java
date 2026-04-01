package au.edu.rmit.sept.webapp.repositories;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import javax.sql.DataSource;

import au.edu.rmit.sept.webapp.models.Badge;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class BadgeRepositoryTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Flyway flyway;

    private BadgeRepository repo;

    @BeforeEach
    void setUp() {
        flyway.clean();
        createTestTables();
        repo = new BadgeRepositoryImpl(dataSource);
    }

    @AfterEach
    void tearDown() {
        flyway.clean();
    }

    private void createTestTables() {
        try (Connection conn = dataSource.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("""
                CREATE TABLE IF NOT EXISTS badges (
                    badge_id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    photo VARCHAR(255),
                    description VARCHAR(255) NOT NULL
                )
                """)) {
                ps.executeUpdate();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test tables", e);
        }
    }

    private void insertTestBadges() throws Exception {
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     "INSERT INTO badges (badge_id, name, photo, description) VALUES (?, ?, ?, ?)")) {

            stmt.setInt(1, 1);
            stmt.setString(2, "RSVP Starter");
            stmt.setString(3, "/static/images/badges/rsvp_starter.png");
            stmt.setString(4, "5 events RSVP'd");
            stmt.executeUpdate();

            stmt.setInt(1, 2);
            stmt.setString(2, "First Timer");
            stmt.setString(3, "/static/images/badges/first_timer.png");
            stmt.setString(4, "1 event attended");
            stmt.executeUpdate();

            stmt.setInt(1, 3);
            stmt.setString(2, "Regular Attendee");
            stmt.setString(3, "/static/images/badges/regular_attendee.png");
            stmt.setString(4, "5 events attended");
            stmt.executeUpdate();
        }
    }

    @Test
    void shouldFindAllBadges() throws Exception {
        insertTestBadges();

        List<Badge> badges = repo.findAll();

        assertNotNull(badges);
        assertEquals(3, badges.size());
        assertEquals("RSVP Starter", badges.get(0).name());
        assertEquals("First Timer", badges.get(1).name());
        assertEquals("Regular Attendee", badges.get(2).name());
    }

    @Test
    void shouldReturnEmptyListWhenNoBadges() throws Exception {
        List<Badge> badges = repo.findAll();

        assertNotNull(badges);
        assertTrue(badges.isEmpty());
    }

    @Test
    void shouldFindBadgeByName() throws Exception {
        insertTestBadges();

        Badge badge = repo.findByName("RSVP Starter");

        assertNotNull(badge);
        assertEquals(1, badge.badgeId());
        assertEquals("RSVP Starter", badge.name());
        assertEquals("/static/images/badges/rsvp_starter.png", badge.photo());
        assertEquals("5 events RSVP'd", badge.description());
    }

    @Test
    void shouldReturnNullWhenBadgeNameNotFound() throws Exception {
        insertTestBadges();

        Badge badge = repo.findByName("Nonexistent Badge");

        assertNull(badge);
    }

    @Test
    void shouldFindBadgeById() throws Exception {
        insertTestBadges();

        Badge badge = repo.findById(2);

        assertNotNull(badge);
        assertEquals(2, badge.badgeId());
        assertEquals("First Timer", badge.name());
        assertEquals("/static/images/badges/first_timer.png", badge.photo());
        assertEquals("1 event attended", badge.description());
    }

    @Test
    void shouldReturnNullWhenBadgeIdNotFound() throws Exception {
        insertTestBadges();

        Badge badge = repo.findById(999);

        assertNull(badge);
    }

    @Test
    void shouldVerifyPhotoPath() throws Exception {
        insertTestBadges();

        Badge badge = repo.findById(3);

        assertNotNull(badge);
        assertEquals("/static/images/badges/regular_attendee.png", badge.photo());
    }
}
