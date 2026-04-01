// src/test/java/au/edu/rmit/sept/webapp/repositories/RsvpRepositoryTest.java
package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Rsvp;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class RsvpRepositoryTest {

    @Autowired private DataSource dataSource;
    @Autowired private Flyway flyway;

    private RsvpRepository repo;

    @BeforeEach
    void setUp() throws Exception {
        flyway.migrate();
        repo = new RsvpRepositoryImpl(dataSource);
    }

    @AfterEach
    void tearDown() {
        flyway.clean();
    }

    // Helpers

    private void ensureCategoryExists(int categoryId) throws Exception {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM CATEGORIES WHERE category_id = ?")) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    // Category doesn't exist, create it
                    try (PreparedStatement insertPs = c.prepareStatement(
                            "INSERT INTO CATEGORIES (category_id, name) VALUES (?, ?)")) {
                        insertPs.setInt(1, categoryId);
                        insertPs.setString(2, "Test Category " + categoryId);
                        insertPs.executeUpdate();
                    }
                }
            }
        }
    }

    private void ensureEventExists(int eventId) throws Exception {
        // Ensure category exists first
        ensureCategoryExists(1);
        
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "MERGE INTO EVENTS (event_id, title, description, date_time, end_date_time, " +
                             "location, category_id, user_id, tags, capacity, rsvp_count) KEY(event_id) VALUES " +
                             "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            LocalDateTime now = LocalDateTime.now();
            ps.setInt(1, eventId);
            ps.setString(2, "Test Event " + eventId);
            ps.setString(3, "Repo test seed");
            ps.setTimestamp(4, Timestamp.valueOf(now.plusDays(1)));
            ps.setTimestamp(5, Timestamp.valueOf(now.plusDays(1).plusHours(2)));
            ps.setString(6, "Test Location");
            ps.setInt(7, 1);
            ps.setInt(8, 5); // user_id
            ps.setString(9, "test,seed");
            ps.setInt(10, 50);
            ps.setInt(11, 0);
            ps.executeUpdate();
        }
    }

    private int getEventRsvpCount(int eventId) throws Exception {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT rsvp_count FROM EVENTS WHERE event_id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
                throw new IllegalStateException("Event " + eventId + " not found");
            }
        }
    }

     // Helper methods for user RSVP count testing
    
    private void ensureUserExists(int userId) throws Exception {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM USERS WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    // User doesn't exist, create it
                    try (PreparedStatement insertPs = c.prepareStatement(
                            "INSERT INTO USERS (user_id, username, password, role, enabled, rsvp_count, checkin_count) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                        insertPs.setInt(1, userId);
                        insertPs.setString(2, "testuser" + userId);
                        insertPs.setString(3, "password");
                        insertPs.setString(4, "ROLE_PARTICIPANT");
                        insertPs.setBoolean(5, true);
                        insertPs.setInt(6, 0);
                        insertPs.setInt(7, 0);
                        insertPs.executeUpdate();
                    }
                }
            }
        }
    }

    private record UserCounts(int rsvpCount, int checkinCount) {}

    private UserCounts getUserCounts(int userId) throws Exception {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT rsvp_count, checkin_count FROM USERS WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserCounts(rs.getInt("rsvp_count"), rs.getInt("checkin_count"));
                }
                throw new IllegalStateException("User " + userId + " not found");
            }
        }
    }

    // Tests

    @Test
    void addRsvp_insertsRow_andIncrementsCount_forGoing() throws Exception {
        int eventId = 101;
        ensureEventExists(eventId);
        assertThat(getEventRsvpCount(eventId)).isZero();

        repo.addRsvp(1, eventId, "GOING");

        assertThat(repo.countByEventAndStatus(eventId, "going")).isEqualTo(1);
        assertThat(getEventRsvpCount(eventId)).isEqualTo(1);
    }

    @Test
    void addRsvp_insertsRow_andDoesNotIncrement_forMaybeOrNotGoing() throws Exception {
        int eventId = 102;
        ensureEventExists(eventId);
        assertThat(getEventRsvpCount(eventId)).isZero();

        repo.addRsvp(1, eventId, "maybe");
        repo.addRsvp(2, eventId, "NOT_GOING");

        assertThat(repo.countByEventAndStatus(eventId, "maybe")).isEqualTo(1);
        assertThat(repo.countByEventAndStatus(eventId, "not_going")).isEqualTo(1);

        assertThat(getEventRsvpCount(eventId)).isZero();
    }

    @Test
    void addRsvp_rejectsInvalidStatus() throws Exception {
        int eventId = 103;
        ensureEventExists(eventId);

        assertThatThrownBy(() -> repo.addRsvp(1, eventId, "INVALID"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid RSVP status");

        assertThat(repo.countByEventAndStatus(eventId, "going")).isZero();
        assertThat(getEventRsvpCount(eventId)).isZero();
    }

    // Tests for incrementing user RSVP count

    @Test
    void shouldIncrementUserRsvpCountWhenSuccessfulRsvp() throws Exception {
        int eventId = 601;
        int userId = 1;
        
        ensureEventExists(eventId);
        ensureUserExists(userId);
        
        // Verify initial user RSVP count is 0
        assertThat(getUserCounts(userId).rsvpCount()).isZero();
        
        // Make successful RSVP
        repo.addRsvp(userId, eventId, "going");
        
        // Verify user's RSVP count is incremented
        assertThat(getUserCounts(userId).rsvpCount()).isEqualTo(1);
    }

    @Test
    void shouldNotIncrementUserRsvpCountWhenRsvpFails() throws Exception {
        int eventId = 605;
        int userId = 3;
        
        ensureEventExists(eventId);
        ensureUserExists(userId);
        
        // Verify initial user RSVP count is 0
        assertThat(getUserCounts(userId).rsvpCount()).isZero();
        
        // Make initial successful RSVP
        repo.addRsvp(userId, eventId, "going");
        assertThat(getUserCounts(userId).rsvpCount()).isEqualTo(1);
        
        // Try to make duplicate RSVP (should fail)
        try {
            repo.addRsvp(userId, eventId, "maybe");
        } catch (Exception e) {
        }
        
        // Verify user's RSVP count remains the same after failed RSVP
        assertThat(getUserCounts(userId).rsvpCount()).isEqualTo(1);
    }

    @Test
    void countByEventAndStatus_countsAreIsolatedPerEvent() throws Exception {
        int e1 = 201, e2 = 202;
        ensureEventExists(e1);
        ensureEventExists(e2);

        repo.addRsvp(1, e1, "going");
        repo.addRsvp(2, e2, "not_going");
        repo.addRsvp(3, e2, "not_going");

        assertThat(repo.countByEventAndStatus(e1, "going")).isEqualTo(1);
        assertThat(repo.countByEventAndStatus(e1, "not_going")).isZero();

        assertThat(repo.countByEventAndStatus(e2, "not_going")).isEqualTo(2);
        assertThat(repo.countByEventAndStatus(e2, "going")).isZero();
    }

    @Test
    void findByEvent_returnsAllRowsWithIds() throws Exception {
        int eventId = 303;
        ensureEventExists(eventId);

        repo.addRsvp(1, eventId, "going");
        repo.addRsvp(2, eventId, "not_going");
        repo.addRsvp(3, eventId, "maybe");

        List<Rsvp> rows = repo.findByEvent(eventId);
        assertThat(rows).hasSize(3);
        assertThat(rows).allSatisfy(r -> {
            assertThat(r.rsvpId()).isPositive();
            assertThat(r.eventId()).isEqualTo(eventId);
            assertThat(List.of("going", "not_going", "maybe")).contains(r.status());
        });
    }

    @Test
    void existsByUserIdAndEventId_returnsTrueForExistingRsvp() throws Exception {
        int eventId = 404;
        ensureEventExists(eventId);

        repo.addRsvp(1, eventId, "going");

        assertThat(repo.existsByUserIdAndEventId(1, eventId)).isTrue();
        assertThat(repo.existsByUserIdAndEventId(2, eventId)).isFalse();
    }


    // Tests for updateCheckInStatus

    @Test
    void shouldUpdateCheckInStatusToTrue() throws Exception {
        int eventId = 501;
        int userId = 1;
        ensureCategoryExists(1);
        
        // Create ongoing event
    try (Connection c = dataSource.getConnection();
         PreparedStatement ps = c.prepareStatement(
             "MERGE INTO EVENTS (event_id, title, description, date_time, end_date_time, " +
                 "location, category_id, user_id, tags, capacity, rsvp_count) KEY(event_id) VALUES " +
                 "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
        LocalDateTime now = LocalDateTime.now();
        ps.setInt(1, eventId);
        ps.setString(2, "Ongoing Event");
        ps.setString(3, "Test ongoing event");
        ps.setTimestamp(4, Timestamp.valueOf(now.minusHours(1))); // Started 1 hour ago
        ps.setTimestamp(5, Timestamp.valueOf(now.plusHours(1)));  // Ends in 1 hour
        ps.setString(6, "Test Location");
        ps.setInt(7, 1);
        ps.setInt(8, userId); // user_id
        ps.setString(9, "test");
        ps.setInt(10, 50);
        ps.setInt(11, 0);
        ps.executeUpdate();
    }
        
        repo.addRsvp(userId, eventId, "going");
        
        // Update check in
        repo.updateCheckInStatus(userId, eventId, true);
        
        List<Rsvp> rsvps = repo.findByEvent(eventId);
        assertThat(rsvps).hasSize(1);
        assertThat(rsvps.get(0).checkedIn()).isTrue();
    }

    @Test
    void shouldNotUpdateCheckInForNonExistentRsvp() throws Exception {
        int eventId = 503;
        int userId = 999; 
        
        ensureEventExists(eventId);
        
        repo.updateCheckInStatus(userId, eventId, true);
        
        // Verify no RSVPs exist for this event (since we didn't add any)
        assertThat(repo.findByEvent(eventId)).isEmpty();
    }

    @Test
    void shouldIncrementUserCheckinCountWhenSuccessfulCheckIn() throws Exception {
        int eventId = 502;
        int userId = 1;
        ensureCategoryExists(1);
        ensureUserExists(userId);
        
        // Create ongoing event
    try (Connection c = dataSource.getConnection();
         PreparedStatement ps = c.prepareStatement(
             "MERGE INTO EVENTS (event_id, title, description, date_time, end_date_time, " +
                 "location, category_id, user_id, tags, capacity, rsvp_count) KEY(event_id) VALUES " +
                 "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
        LocalDateTime now = LocalDateTime.now();
        ps.setInt(1, eventId);
        ps.setString(2, "Ongoing Event");
        ps.setString(3, "Test ongoing event");
        ps.setTimestamp(4, Timestamp.valueOf(now.minusHours(1))); // Started 1 hour ago
        ps.setTimestamp(5, Timestamp.valueOf(now.plusHours(1)));  // Ends in 1 hour
        ps.setString(6, "Test Location");
        ps.setInt(7, 1);
        ps.setInt(8, userId); // user_id
        ps.setString(9, "test");
        ps.setInt(10, 50);
        ps.setInt(11, 0);
        ps.executeUpdate();
    }
        
        // Verify initial user checkin count is 0
        assertThat(getUserCounts(userId).checkinCount()).isZero();
        
        // Add RSVP first
        repo.addRsvp(userId, eventId, "going");
        
        // Successful check-in
        repo.updateCheckInStatus(userId, eventId, true);
        
        // Verify user's checkin count is incremented
        assertThat(getUserCounts(userId).checkinCount()).isEqualTo(1);
    }

}
