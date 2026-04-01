package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.User;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final DataSource dataSource;

    public UserRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public User findByUsername(String username) {
        String sql = "SELECT * FROM USERS WHERE username = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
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
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by username: " + username, e);
        }

        return null;
    }

    @Override
    public User findById(int userId) {
        String sql = "SELECT user_id, username, email, password, role, enabled FROM USERS WHERE user_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getString("role"),
                            rs.getBoolean("enabled")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by ID: " + userId, e);
        }

        return null;
    }

    @Override
    public int getUserIdByUsername(String username) {
        String sql = "SELECT user_id FROM USERS WHERE username = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                } else {
                    throw new IllegalArgumentException("User not found: " + username);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getting user ID for username: " + username, e);
        }
    }

    @Override
    public List<User> listAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, username, email, password, role, enabled FROM USERS";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getBoolean("enabled")
                );
                users.add(user);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving users", e);
        }

        return users;
    }

    @Override
    public List<User> listAllUsersSorted(String sortBy, String order) {
        List<User> users = new ArrayList<>();

        // Validate sortBy and order to prevent SQL injection
        String sortColumn;
        if ("username".equalsIgnoreCase(sortBy)) {
            sortColumn = "username";
        } else if ("role".equalsIgnoreCase(sortBy)) {
            sortColumn = "role";
        } else {
            sortColumn = "username"; // default sort column
        }

        String sortOrder = order.equalsIgnoreCase("DESC") ? "DESC" : "ASC";

        String sql = "SELECT user_id, username, email, password, role, enabled FROM USERS ORDER BY " + sortColumn + " " + sortOrder;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getBoolean("enabled")
                );
                users.add(user);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving sorted users", e);
        }

        return users;
    }

    @Override
    public void updateUserEnabled(int userId, boolean enabled) {
        String sql = "UPDATE USERS SET enabled = ? WHERE user_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, enabled);
            ps.setInt(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error updating user enabled status: " + userId, e);
        }
    }
}
