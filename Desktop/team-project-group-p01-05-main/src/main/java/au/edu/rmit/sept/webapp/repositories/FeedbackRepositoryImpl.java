package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Feedback;
import org.springframework.jdbc.datasource.init.UncategorizedScriptException;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class FeedbackRepositoryImpl implements FeedbackRepository {

    private final DataSource dataSource;

    public FeedbackRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void addFeedback(int userId, int eventId, int rating, String comments) {
        String sql = "INSERT INTO feedback (user_id, event_id, rating, comments) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, eventId);
            stmt.setInt(3, rating);
            stmt.setString(4, comments);
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error adding feedback for event " + eventId, e);
        }
    }

    @Override
    public List<Feedback> findByEvent(int eventId) {
        String sql = "SELECT id, event_id, user_id, rating, comments, created_at FROM feedback WHERE event_id = ? ORDER BY created_at DESC";
        List<Feedback> feedbacks = new ArrayList<>();
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, eventId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    feedbacks.add(new Feedback(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getInt("user_id"),
                        rs.getInt("rating"),
                        rs.getString("comments"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error finding feedback for event " + eventId, e);
        }
        
        return feedbacks;
    }

    @Override
    public Feedback findByUserAndEvent(int userId, int eventId) {
        String sql = "SELECT id, event_id, user_id, rating, comments, created_at FROM feedback WHERE user_id = ? AND event_id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, eventId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Feedback(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getInt("user_id"),
                        rs.getInt("rating"),
                        rs.getString("comments"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                    );
                }
            }
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error finding feedback for user " + userId + " and event " + eventId, e);
        }
        
        return null;
    }

    @Override
    public boolean hasUserSubmittedFeedback(int userId, int eventId) {
        String sql = "SELECT COUNT(*) FROM feedback WHERE user_id = ? AND event_id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, eventId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error checking feedback for user " + userId + " and event " + eventId, e);
        }
        
        return false;
    }
}
