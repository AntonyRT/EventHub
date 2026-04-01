package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Rsvp;
import org.springframework.jdbc.datasource.init.UncategorizedScriptException;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class RsvpRepositoryImpl implements RsvpRepository {

    private final DataSource dataSource;

    public RsvpRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void addRsvp(int userId, int eventId, String status) {
        String normalized = status == null ? "" : status.trim().toLowerCase(java.util.Locale.ROOT);

        if (!normalized.equals("going") && !normalized.equals("not_going") && !normalized.equals("maybe")) {
            throw new IllegalArgumentException("Invalid RSVP status: " + status);
        }

        String checkSql = "SELECT status FROM RSVP WHERE user_id = ? AND event_id = ?";
        String insertSql = "INSERT INTO RSVP (user_id, event_id, status) VALUES (?, ?, ?)";
        String updateSql = "UPDATE RSVP SET status = ? WHERE user_id = ? AND event_id = ?";
        String incRsvpCountSql = "UPDATE EVENTS SET rsvp_count = rsvp_count + 1 WHERE event_id = ?";
        String decRsvpCountSql = "UPDATE EVENTS SET rsvp_count = rsvp_count - 1 WHERE event_id = ?";
        String incUserRsvpCountSql = "UPDATE USERS SET rsvp_count = rsvp_count + 1 WHERE user_id = ?";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Check if RSVP already exists
                String existingStatus = null;
                try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                    check.setInt(1, userId);
                    check.setInt(2, eventId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) {
                            existingStatus = rs.getString("status");
                        }
                    }
                }

                if (existingStatus == null) {
                    // Insert new RSVP
                    try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                        ins.setInt(1, userId);
                        ins.setInt(2, eventId);
                        ins.setString(3, normalized);
                        ins.executeUpdate();
                    }

                    // Increment user's RSVP count for any successful new RSVP
                    try (PreparedStatement incUserRsvp = conn.prepareStatement(incUserRsvpCountSql)) {
                        incUserRsvp.setInt(1, userId);
                        incUserRsvp.executeUpdate();
                    }

                    // Increment event count only for new "going" RSVPs
                    if ("going".equals(normalized)) {
                        try (PreparedStatement inc = conn.prepareStatement(incRsvpCountSql)) {
                            inc.setInt(1, eventId);
                            inc.executeUpdate();
                        }
                    }
                } else {
                    // Update existing RSVP
                    try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                        upd.setString(1, normalized);
                        upd.setInt(2, userId);
                        upd.setInt(3, eventId);
                        upd.executeUpdate();
                    }

                    // Update count based on status change
                    if ("going".equals(existingStatus) && !"going".equals(normalized)) {
                        // Decrement count when changing from "going" to something else
                        try (PreparedStatement dec = conn.prepareStatement(decRsvpCountSql)) {
                            dec.setInt(1, eventId);
                            dec.executeUpdate();
                        }
                    } else if (!"going".equals(existingStatus) && "going".equals(normalized)) {
                        // Increment count when changing to "going"
                        try (PreparedStatement inc = conn.prepareStatement(incRsvpCountSql)) {
                            inc.setInt(1, eventId);
                            inc.executeUpdate();
                        }
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error managing RSVP for event " + eventId, e);
        }
    }

    @Override
    public void updateRsvp(int userId, int eventId, String status) {
        String normalized = status == null ? "" : status.trim().toLowerCase(java.util.Locale.ROOT);

        if (!normalized.equals("going") && !normalized.equals("not_going") && !normalized.equals("maybe")) {
            throw new IllegalArgumentException("Invalid RSVP status: " + status);
        }

        String checkSql = "SELECT status FROM RSVP WHERE user_id = ? AND event_id = ?";
        String updateSql = "UPDATE RSVP SET status = ? WHERE user_id = ? AND event_id = ?";
        String incSql = "UPDATE EVENTS SET rsvp_count = rsvp_count + 1 WHERE event_id = ?";
        String decSql = "UPDATE EVENTS SET rsvp_count = rsvp_count - 1 WHERE event_id = ?";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Get existing RSVP status
                String existingStatus = null;
                try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                    check.setInt(1, userId);
                    check.setInt(2, eventId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) {
                            existingStatus = rs.getString("status");
                        }
                    }
                }

                if (existingStatus == null) {
                    throw new IllegalStateException("No RSVP found for user " + userId + " and event " + eventId);
                }

                // Update RSVP
                try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                    upd.setString(1, normalized);
                    upd.setInt(2, userId);
                    upd.setInt(3, eventId);
                    upd.executeUpdate();
                }

                // Update event count if necessary
                if ("going".equals(existingStatus) && !"going".equals(normalized)) {
                    // Decrement count when changing from "going" to something else
                    try (PreparedStatement dec = conn.prepareStatement(decSql)) {
                        dec.setInt(1, eventId);
                        dec.executeUpdate();
                    }
                } else if (!"going".equals(existingStatus) && "going".equals(normalized)) {
                    // Increment count when changing to "going"
                    try (PreparedStatement inc = conn.prepareStatement(incSql)) {
                        inc.setInt(1, eventId);
                        inc.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating RSVP", e);
        }
    }

    @Override
    public List<Rsvp> findByEvent(int eventId) {
        String sql = """
                SELECT r.id, r.user_id, r.event_id, r.status, r.created_at, u.username, r.checked_in
                FROM RSVP r 
                JOIN USERS u ON r.user_id = u.user_id 
                WHERE r.event_id = ?
                """;
        List<Rsvp> rsvps = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rsvps.add(new Rsvp(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getInt("event_id"),
                            rs.getString("status"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getString("username"),
                            rs.getBoolean("checked_in")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error retrieving RSVPs for event " + eventId, e);
        }

        return rsvps;
    }

    @Override
    public int countByEventAndStatus(int eventId, String status) {
        String sql = "SELECT COUNT(*) FROM RSVP WHERE event_id = ? AND status = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);
            stmt.setString(2, status);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error counting RSVPs for event " + eventId, e);
        }

        return 0;
    }

    @Override
    public Map<String, Integer> getRsvpSummaryForEvent(int eventId) {
        Map<String, Integer> summary = new HashMap<>();

        // Initialize all status counts to 0
        summary.put("going", 0);
        summary.put("maybe", 0);
        summary.put("not_going", 0);

        // Get counts for each status
        summary.put("going", countByEventAndStatus(eventId, "going"));
        summary.put("maybe", countByEventAndStatus(eventId, "maybe"));
        summary.put("not_going", countByEventAndStatus(eventId, "not_going"));

        return summary;
    }

    @Override
    public boolean existsByUserIdAndEventId(int userId, int eventId) {
        String sql = "SELECT COUNT(*) FROM RSVP WHERE user_id = ? AND event_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking RSVP existence", e);
        }
        return false;
    }

    @Override
    public String getCurrentRsvpStatus(int userId, int eventId) {
        String sql = "SELECT status FROM RSVP WHERE user_id = ? AND event_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getting RSVP status", e);
        }
        return null;
    }

    @Override
    public void updateCheckInStatus(int userId, int eventId, boolean checkedIn) {
        String updateRsvpSql = "UPDATE RSVP SET checked_in = ? WHERE user_id = ? AND event_id = ?";
        String incrementAttendanceSql = "UPDATE EVENTS SET attendance = attendance + 1 WHERE event_id = ?";
        String incUserCheckinSql = "UPDATE USERS SET checkin_count = checkin_count + 1 WHERE user_id = ?";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Update check-in status
                try (PreparedStatement updateRsvp = conn.prepareStatement(updateRsvpSql)) {
                    updateRsvp.setBoolean(1, checkedIn);
                    updateRsvp.setInt(2, userId);
                    updateRsvp.setInt(3, eventId);
                    updateRsvp.executeUpdate();
                }

                // Increment event attendance and user check-in count if checking in
                if (checkedIn) {
                    try (PreparedStatement incrementAttendance = conn.prepareStatement(incrementAttendanceSql)) {
                        incrementAttendance.setInt(1, eventId);
                        incrementAttendance.executeUpdate();
                    }

                    // Increment user's check-in count for successful check-in
                    try (PreparedStatement incUserCheckin = conn.prepareStatement(incUserCheckinSql)) {
                        incUserCheckin.setInt(1, userId);
                        incUserCheckin.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error updating check-in status for user " + userId + " and event " + eventId, e);
        }
    }

    @Override
    public List<Rsvp> getRsvpsByUserId(int userId) {
        String sql = """
                SELECT id, user_id, event_id, status, created_at, checked_in
                FROM RSVP
                WHERE user_id = ?
                """;

        List<Rsvp> rsvps = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rsvps.add(new Rsvp(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getInt("event_id"),
                            rs.getString("status"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            null, // username not needed for count
                            rs.getBoolean("checked_in")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error retrieving RSVPs for user " + userId, e);
        }

        return rsvps;
    }

}
