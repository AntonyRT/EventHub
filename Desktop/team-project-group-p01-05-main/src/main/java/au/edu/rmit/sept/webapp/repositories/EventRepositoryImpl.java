package au.edu.rmit.sept.webapp.repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;

import javax.sql.DataSource;

import org.springframework.jdbc.datasource.init.UncategorizedScriptException;
import org.springframework.stereotype.Repository;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.Event.DeletedEvent;

@Repository
public class EventRepositoryImpl implements EventRepository {

    private final DataSource dataSource;
    
    private static final String SQL_DELETED_INSERT = """
    INSERT INTO deleted_events (event_id, organizer_username, deleted_by, deleted_at, deletion_reason)
    VALUES (?, ?, ?, ?, ?)
    """;
    
    private static final String SQL_DELETED_LIST = """
    SELECT id, event_id, organizer_username, deleted_by, deleted_at, deletion_reason
    FROM deleted_events
    ORDER BY deleted_at DESC
    """;
    
    private static final String SQL_DELETED_FIND_BY_ID = """
    SELECT id, event_id, organizer_username, deleted_by, deleted_at, deletion_reason
    FROM deleted_events
    WHERE id = ?
    """;
    
    private static final String SQL_DELETED_INSERT_FROM_JOIN = """
    INSERT INTO deleted_events (event_id, organizer_username, deleted_by, deleted_at, deletion_reason)
    SELECT e.event_id, u.username, ?, ?, ?
    FROM events e
    JOIN users u ON u.user_id = e.user_id
    WHERE e.event_id = ?
    """;
    
    public EventRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void createEvent(Event event) {
        String sql = "INSERT INTO EVENTS (title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, event.title());
            stmt.setString(2, event.description());
            stmt.setTimestamp(3, java.sql.Timestamp.valueOf(event.dateTime()));
            stmt.setTimestamp(4, event.endDateTime() != null ? java.sql.Timestamp.valueOf(event.endDateTime()) : null);
            stmt.setString(5, event.location());
            stmt.setInt(6, event.categoryId());
            stmt.setInt(7, event.userId());
            stmt.setString(8, event.tags() != null ? String.join(",", event.tags()) : null);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error creating event", e);
        }
    }

    @Override
    public void updateEvent(Event event) {
        String sql = "UPDATE EVENTS SET title = ?, description = ?, date_time = ?, end_date_time = ?, location = ?, category_id = ?, tags = ? WHERE event_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, event.title());
            stmt.setString(2, event.description());
            stmt.setTimestamp(3, java.sql.Timestamp.valueOf(event.dateTime()));
            stmt.setTimestamp(4, event.endDateTime() != null ? java.sql.Timestamp.valueOf(event.endDateTime()) : null);
            stmt.setString(5, event.location());
            stmt.setInt(6, event.categoryId());
            stmt.setString(7, event.tags() != null ? String.join(",", event.tags()) : null);
            stmt.setInt(8, event.eventId());

            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated == 0) {
                throw new UncategorizedScriptException("No event found with ID " + event.eventId() + " to update", null);
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error updating event with ID " + event.eventId(), e);
        }
    }

    @Override
    public void deleteEvent(int eventId) {
        String sql = "DELETE FROM EVENTS WHERE event_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);

            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted == 0) {
                throw new UncategorizedScriptException(
                        "No event found with ID " + eventId + " to delete", null
                );
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error deleting event with ID " + eventId, e);
        }
    }

    @Override
    public Event findById(int eventId) {
        String sql = "SELECT * FROM EVENTS WHERE event_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEvent(rs);
                }
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error retrieving event by ID: " + eventId, e);
        }

        return null; // Event not found
    }

    @Override
    public int getCapacity(int eventId) {
        String sql = "SELECT capacity FROM EVENTS WHERE event_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("capacity");
                }
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error retrieving capacity for event ID: " + eventId, e);
        }

        throw new UncategorizedScriptException("Event with ID " + eventId + " not found");
    }

    @Override
    public int getRsvpCount(int eventId) {
        String sql = "SELECT rsvp_count FROM EVENTS WHERE event_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("rsvp_count");
                }
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error retrieving RSVP count for event ID: " + eventId, e);
        }

        throw new UncategorizedScriptException("Event with ID " + eventId + " not found");
    }



    @Override
    public LocalDateTime getRsvpDeadline(int eventId) {
        String sql = "SELECT rsvp_deadline FROM EVENTS WHERE event_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    java.sql.Timestamp timestamp = rs.getTimestamp("rsvp_deadline");
                    return timestamp != null ? timestamp.toLocalDateTime() : null;
                }
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error retrieving RSVP deadline for event ID: " + eventId, e);
        }

        throw new UncategorizedScriptException("Event with ID " + eventId + " not found");
    }

    private Event mapResultSetToEvent(ResultSet rs) throws SQLException {
        return new Event(
            rs.getInt("event_id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getTimestamp("date_time").toLocalDateTime(),
            rs.getTimestamp("end_date_time") != null ? rs.getTimestamp("end_date_time").toLocalDateTime() : null,
            rs.getString("location"),
            rs.getInt("category_id"),
            rs.getInt("user_id"),
            rs.getString("tags") != null ?
            new HashSet<>(List.of(rs.getString("tags").split(","))) : new HashSet<>(),
            rs.getInt("capacity"),
            rs.getInt("rsvp_count"),
            rs.getInt("attendance")
        );
    }

    @Override
    public List<Event> listAllEvents() {
        String sql = "SELECT * FROM EVENTS ORDER BY date_time ASC";
        List<Event> events = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                events.add(mapResultSetToEvent(rs));
            }
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error listing all events", e);
        }
        return events;
    }

    @Override
    public List<Event> listAllEventsWithSortingAndPagination(String sortBy, String sortOrder, int page, int pageSize) {
        String validSortBy = validateSortColumn(sortBy);
        String validSortOrder = "ASC".equalsIgnoreCase(sortOrder) ? "ASC" : "DESC";

        int offset = (page - 1) * pageSize;

        String sql = "SELECT * FROM EVENTS ORDER BY " + validSortBy + " " + validSortOrder + " LIMIT ? OFFSET ?";
        List<Event> events = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pageSize);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(mapResultSetToEvent(rs));
                }
            }
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error listing all events with sorting and pagination", e);
        }
        return events;
    }

    private String validateSortColumn(String sortBy) {
        switch (sortBy.toLowerCase()) {
            case "title":
                return "title";
            case "date_time":
            case "startat":
                return "date_time";
            case "end_date_time":
            case "endat":
                return "end_date_time";
            case "location":
                return "location";
            case "category":
                return "category";
            default:
                return "date_time";
        }
    }

    @Override
    public List<Event> getUpcomingEvents(String keyword, Integer categoryId, String startDate, String endDate) {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryId != null && categoryId > 0;
        boolean hasStartDate = startDate != null && !startDate.trim().isEmpty();
        boolean hasEndDate = endDate != null && !endDate.trim().isEmpty();

        StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM EVENTS WHERE 1=1");
        List<Object> parameters = new ArrayList<>();

        if (hasKeyword && keyword != null) {
            sqlBuilder.append(" AND (LOWER(title) LIKE LOWER(?) OR LOWER(description) LIKE LOWER(?) OR LOWER(location) LIKE LOWER(?))");
            String likeKeyword = "%" + keyword.trim() + "%";
            parameters.add(likeKeyword);
            parameters.add(likeKeyword);
            parameters.add(likeKeyword);
        }

        if (hasCategory) {
            sqlBuilder.append(" AND category_id = ?");
            parameters.add(categoryId);
        }

        if (hasStartDate) {
            sqlBuilder.append(" AND date_time >= ?");
            parameters.add(startDate.trim() + " 00:00:00");
        }

        if (hasEndDate) {
            sqlBuilder.append(" AND date_time <= ?");
            parameters.add(endDate.trim() + " 23:59:59");
        }
        
        // Default filter for upcoming events or ongoing events and order by date
        sqlBuilder.append(" AND (date_time >= CURRENT_TIMESTAMP OR end_date_time >= CURRENT_TIMESTAMP) ORDER BY date_time ASC");
        
        List<Event> filteredEvents = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                ps.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filteredEvents.add(mapResultSetToEvent(rs));
                }
            }
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error filtering events", e);
        }

        return filteredEvents;
    }

    @Override
    public int getEventAttendance(int eventId) {
        String sql = "SELECT attendance FROM EVENTS WHERE event_id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, eventId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("attendance");
                } else {
                    throw new UncategorizedScriptException("Event with ID " + eventId + " not found", new SQLException("Event not found"));
                }
            }
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error retrieving attendance for event " + eventId, e);
        }
    }


    @Override
    public void saveDeletedEvent(Event.DeletedEvent de) {
        try (Connection conn = dataSource.getConnection()) {
            if (de.organizerUsername() == null || de.organizerUsername().isBlank()) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_DELETED_INSERT_FROM_JOIN)) {
                    ps.setString(1, de.deletedBy());
                    ps.setTimestamp(2, java.sql.Timestamp.valueOf(de.deletedAt()));
                    ps.setString(3, de.deletionReason());
                    ps.setInt(4, de.eventId());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(SQL_DELETED_INSERT)) {
                    ps.setInt(1, de.eventId());
                    ps.setString(2, de.organizerUsername());
                    ps.setString(3, de.deletedBy());
                    ps.setTimestamp(4, java.sql.Timestamp.valueOf(de.deletedAt()));
                    ps.setString(5, de.deletionReason());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new org.springframework.jdbc.datasource.init.UncategorizedScriptException(
                "Error saving deleted event record", e);
        }
    }


    @Override
    public java.util.List<Event.DeletedEvent> listDeletedEvents() {
        java.util.List<Event.DeletedEvent> out = new java.util.ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETED_LIST);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new Event.DeletedEvent(
                    rs.getInt("id"),
                    rs.getInt("event_id"),
                    rs.getString("organizer_username"),
                    rs.getString("deleted_by"),
                    rs.getTimestamp("deleted_at").toLocalDateTime(),
                    rs.getString("deletion_reason")
                ));
         }
        } catch (SQLException e) {
            throw new org.springframework.jdbc.datasource.init.UncategorizedScriptException("Error listing deleted events", e);
        }
     return out;
    }

    @Override
    public Event.DeletedEvent findDeletedEventById(int id) {
        try (Connection conn = dataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_DELETED_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Event.DeletedEvent(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getString("organizer_username"),
                        rs.getString("deleted_by"),
                        rs.getTimestamp("deleted_at").toLocalDateTime(),
                        rs.getString("deletion_reason")
                    );
             }
                return null;
            }
        } catch (SQLException e) {
            throw new org.springframework.jdbc.datasource.init.UncategorizedScriptException("Error finding deleted event by id " + id, e);
        }
    }

}
