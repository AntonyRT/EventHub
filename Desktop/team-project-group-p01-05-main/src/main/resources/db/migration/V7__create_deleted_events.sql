-- V7__create_deleted_events.sql
CREATE TABLE deleted_events (
  id INT AUTO_INCREMENT PRIMARY KEY,
  event_id INT NOT NULL,
  organizer_username VARCHAR(100),
  deleted_by VARCHAR(100) NOT NULL,
  deletion_reason VARCHAR(500),
  deleted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_deleted_events_event_and_date ON deleted_events(event_id, deleted_at);
