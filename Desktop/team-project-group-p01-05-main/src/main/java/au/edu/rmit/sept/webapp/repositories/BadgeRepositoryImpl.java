package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Badge;
import au.edu.rmit.sept.webapp.models.UserBadge;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class BadgeRepositoryImpl implements BadgeRepository {

    private final DataSource dataSource;

    @Autowired
    public BadgeRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Badge> findAll() {
        List<Badge> badges = new ArrayList<>();
        String sql = "SELECT * FROM badges";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                badges.add(mapRowToBadge(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching badges", e);
        }
        return badges;
    }

    @Override
    public Badge findByName(String name) {
        String sql = "SELECT * FROM badges WHERE name = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBadge(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching badge by name", e);
        }
        return null;
    }

    @Override
    public Badge findById(int badgeId) {
        String sql = "SELECT * FROM badges WHERE badge_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, badgeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBadge(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching badge by id", e);
        }
        return null;
    }

    @Override
    public List<UserBadge> getUserBadges(int userId) {
        List<UserBadge> userBadges = new ArrayList<>();
        String sql = "SELECT * FROM user_badges WHERE user_id = ? ORDER BY earned_at DESC";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    userBadges.add(mapRowToUserBadge(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching user badges", e);
        }
        return userBadges;
    }

    @Override
    public List<Badge> getBadgesForUser(int userId) {
        List<Badge> badges = new ArrayList<>();
        String sql = """
            SELECT b.*, ub.earned_at 
            FROM badges b 
            INNER JOIN user_badges ub ON b.badge_id = ub.badge_id 
            WHERE ub.user_id = ? 
            ORDER BY ub.earned_at DESC
            """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    badges.add(mapRowToBadge(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching badges for user", e);
        }
        return badges;
    }

    private Badge mapRowToBadge(ResultSet rs) throws SQLException {
        return new Badge(
                rs.getInt("badge_id"),
                rs.getString("name"),
                rs.getString("photo"),
                rs.getString("description")
        );
    }

    private UserBadge mapRowToUserBadge(ResultSet rs) throws SQLException {
        return new UserBadge(
                rs.getInt("user_badge_id"),
                rs.getInt("user_id"),
                rs.getInt("badge_id"),
                rs.getTimestamp("earned_at").toLocalDateTime()
        );
    }

}
