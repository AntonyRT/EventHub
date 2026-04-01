package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.models.UserBadge;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.sql.*;
import java.time.LocalDateTime;

@Repository
public class UserBadgeRepositoryImpl implements UserBadgeRepository {

    private final DataSource dataSource;

    @Autowired
    public UserBadgeRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // get user badge for a user and badge
    @Override
    public UserBadge getUserBadge(int userId, int badgeId) {
        String sql = "SELECT * FROM user_badges WHERE user_id = ? AND badge_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, badgeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUserBadge(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching user badge", e);
        }
        return null;
    }

    // check if user has earned a badge
    @Override
    public boolean hasUserEarnedBadge(int userId, int badgeId) {
        return getUserBadge(userId, badgeId) != null;
    }

    // save a new user badge
    @Override
    public void save(UserBadge userBadge) {
        String sql = "INSERT INTO user_badges (user_id, badge_id, earned_at) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userBadge.userId());
            stmt.setInt(2, userBadge.badgeId());
            stmt.setTimestamp(3, Timestamp.valueOf(userBadge.earnedAt()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving user badge", e);
        }
    }

    // get user by user badge id
    @Override
    public User getUserByUserBadgeId(int userBadgeId) {
        String sql = "SELECT u.* FROM users u JOIN user_badges ub ON u.user_id = ub.user_id WHERE ub.user_badge_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userBadgeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching user", e);
        }
        return null;
    }

    // get badge by user badge id
    @Override
    public Badge getBadgeByUserBadgeId(int userBadgeId) {
        String sql = "SELECT b.* FROM badges b JOIN user_badges ub ON b.badge_id = ub.badge_id WHERE ub.user_badge_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userBadgeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBadge(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching badge", e);
        }
        return null;
    }

    // map result set to user badge
    private UserBadge mapRowToUserBadge(ResultSet rs) throws SQLException {
        return new UserBadge(
                rs.getInt("user_badge_id"),
                rs.getInt("user_id"),
                rs.getInt("badge_id"),
                rs.getTimestamp("earned_at").toLocalDateTime()
        );
    }

    // map result set to user
    private User mapRowToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("role"),
                rs.getBoolean("enabled"),
                rs.getInt("rsvp_count"),
                rs.getInt("checkin_count"),
                rs.getTimestamp("date_created").toLocalDateTime()
        );
    }

    // map result set to badge
    private Badge mapRowToBadge(ResultSet rs) throws SQLException {
        return new Badge(
                rs.getInt("badge_id"),
                rs.getString("name"),
                rs.getString("photo"),
                rs.getString("description")
        );
    }
}
