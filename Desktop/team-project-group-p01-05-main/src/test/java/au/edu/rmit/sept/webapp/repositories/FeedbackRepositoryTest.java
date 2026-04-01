package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Feedback;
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
class FeedbackRepositoryTest {

    @Autowired private DataSource dataSource;
    @Autowired private Flyway flyway;

    private FeedbackRepository repo;

    @BeforeEach
    void setUp() throws Exception {
        flyway.migrate();
        repo = new FeedbackRepositoryImpl(dataSource);
    }

    @AfterEach
    void tearDown() {
        flyway.clean();
    }

    // Helpers

    private void ensureUserExists(int userId) throws Exception {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM USERS WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    // User doesn't exist, create it
                    try (PreparedStatement insertPs = c.prepareStatement(
                            "INSERT INTO USERS (username, email, password, role, enabled) VALUES (?, ?, ?, ?, ?)")) {
                        insertPs.setString(1, "testuser" + userId);
                        insertPs.setString(2,"test@eventhub.com");
                        insertPs.setString(3, "password");
                        insertPs.setString(4, "ROLE_PARTICIPANT");
                        insertPs.setBoolean(5, true);
                        insertPs.executeUpdate();
                    }
                }
            }
        }
    }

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
            ps.setString(3, "Feedback test seed");
            ps.setTimestamp(4, Timestamp.valueOf(now.plusDays(1)));
            ps.setTimestamp(5, Timestamp.valueOf(now.plusDays(1).plusHours(2)));
            ps.setString(6, "Test Location");
            ps.setInt(7, 1);
            ps.setInt(8, 5); // user_id
            ps.setString(9, "test,feedback");
            ps.setInt(10, 50);
            ps.setInt(11, 0);
            ps.executeUpdate();
        }
    }

    private int getFeedbackCount(int eventId) throws Exception {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM feedback WHERE event_id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
                return 0;
            }
        }
    }

    // Tests

    @Test
    void addFeedback_insertsRowWithValidData() throws Exception {
        int eventId = 101;
        int userId = 1;
        ensureEventExists(eventId);
        ensureUserExists(userId);
        assertThat(getFeedbackCount(eventId)).isZero();

        repo.addFeedback(userId, eventId, 5, "Great event!");

        assertThat(getFeedbackCount(eventId)).isEqualTo(1);
    }

    @Test
    void addFeedback_insertsRowWithNullComments() throws Exception {
        int eventId = 102;
        int userId = 2;
        ensureEventExists(eventId);
        ensureUserExists(userId);

        repo.addFeedback(userId, eventId, 3, null);

        assertThat(getFeedbackCount(eventId)).isEqualTo(1);
    }

    @Test
    void addFeedback_insertsRowWithEmptyComments() throws Exception {
        int eventId = 103;
        int userId = 3;
        ensureEventExists(eventId);
        ensureUserExists(userId);

        repo.addFeedback(userId, eventId, 4, "");

        assertThat(getFeedbackCount(eventId)).isEqualTo(1);
    }

    @Test
    void addFeedback_throwsExceptionForInvalidRating() throws Exception {
        int eventId = 104;
        int userId = 4;
        ensureEventExists(eventId);
        ensureUserExists(userId);

        // This should be handled by database constraint, but let's test the service layer will handle it
        assertThatThrownBy(() -> repo.addFeedback(userId, eventId, 0, "Invalid rating"))
                .isInstanceOf(Exception.class);

        assertThat(getFeedbackCount(eventId)).isZero();
    }

    @Test
    void addFeedback_throwsExceptionForRatingTooHigh() throws Exception {
        int eventId = 105;
        int userId = 5;
        ensureEventExists(eventId);
        ensureUserExists(userId);

        assertThatThrownBy(() -> repo.addFeedback(userId, eventId, 6, "Rating too high"))
                .isInstanceOf(Exception.class);

        assertThat(getFeedbackCount(eventId)).isZero();
    }

    @Test
    void findByEvent_returnsAllFeedbackForEvent() throws Exception {
        int eventId = 201;
        int userId1 = 1, userId2 = 2;
        ensureEventExists(eventId);
        ensureUserExists(userId1);
        ensureUserExists(userId2);

        repo.addFeedback(userId1, eventId, 5, "Excellent!");
        repo.addFeedback(userId2, eventId, 3, "Good event");

        List<Feedback> feedbacks = repo.findByEvent(eventId);
        assertThat(feedbacks).hasSize(2);
        assertThat(feedbacks).allSatisfy(f -> {
            assertThat(f.id()).isPositive();
            assertThat(f.eventId()).isEqualTo(eventId);
            assertThat(f.rating()).isBetween(1, 5);
            assertThat(f.createdAt()).isNotNull();
        });
    }

    @Test
    void findByEvent_returnsEmptyListWhenNoFeedback() throws Exception {
        int eventId = 202;
        ensureEventExists(eventId);

        List<Feedback> feedbacks = repo.findByEvent(eventId);
        assertThat(feedbacks).isEmpty();
    }

    @Test
    void findByUserAndEvent_returnsSpecificFeedback() throws Exception {
        int eventId = 301;
        int userId = 1;
        ensureEventExists(eventId);
        ensureUserExists(userId);

        repo.addFeedback(userId, eventId, 4, "Good event");

        Feedback feedback = repo.findByUserAndEvent(userId, eventId);
        assertThat(feedback).isNotNull();
        assertThat(feedback.userId()).isEqualTo(userId);
        assertThat(feedback.eventId()).isEqualTo(eventId);
        assertThat(feedback.rating()).isEqualTo(4);
        assertThat(feedback.comments()).isEqualTo("Good event");
    }

    @Test
    void findByUserAndEvent_returnsNullWhenNoFeedback() throws Exception {
        int eventId = 302;
        int userId = 1;
        ensureEventExists(eventId);
        ensureUserExists(userId);

        Feedback feedback = repo.findByUserAndEvent(userId, eventId);
        assertThat(feedback).isNull();
    }

    @Test
    void hasUserSubmittedFeedback_returnsTrueWhenFeedbackExists() throws Exception {
        int eventId = 401;
        int userId = 1;
        ensureEventExists(eventId);
        ensureUserExists(userId);

        repo.addFeedback(userId, eventId, 5, "Amazing!");

        assertThat(repo.hasUserSubmittedFeedback(userId, eventId)).isTrue();
    }

    @Test
    void hasUserSubmittedFeedback_returnsFalseWhenNoFeedback() throws Exception {
        int eventId = 402;
        int userId = 1;
        ensureEventExists(eventId);
        ensureUserExists(userId);

        assertThat(repo.hasUserSubmittedFeedback(userId, eventId)).isFalse();
    }

    @Test
    void hasUserSubmittedFeedback_returnsFalseForDifferentUser() throws Exception {
        int eventId = 403;
        int userId1 = 1, userId2 = 2;
        ensureEventExists(eventId);
        ensureUserExists(userId1);
        ensureUserExists(userId2);

        repo.addFeedback(userId1, eventId, 4, "Good");

        assertThat(repo.hasUserSubmittedFeedback(userId2, eventId)).isFalse();
    }

    @Test
    void feedbackIsolation_betweenDifferentEvents() throws Exception {
        int eventId1 = 501, eventId2 = 502;
        int userId = 1;
        ensureEventExists(eventId1);
        ensureEventExists(eventId2);
        ensureUserExists(userId);

        repo.addFeedback(userId, eventId1, 5, "Event 1 feedback");
        repo.addFeedback(userId, eventId2, 3, "Event 2 feedback");

        List<Feedback> feedback1 = repo.findByEvent(eventId1);
        List<Feedback> feedback2 = repo.findByEvent(eventId2);

        assertThat(feedback1).hasSize(1);
        assertThat(feedback2).hasSize(1);
        assertThat(feedback1.get(0).eventId()).isEqualTo(eventId1);
        assertThat(feedback2.get(0).eventId()).isEqualTo(eventId2);
    }
}
