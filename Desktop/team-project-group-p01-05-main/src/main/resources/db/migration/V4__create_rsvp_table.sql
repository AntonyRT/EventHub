CREATE TABLE rsvp (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    event_id INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    checked_in BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_rsvp_event FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    CONSTRAINT fk_rsvp_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_rsvp_status CHECK (status IN ('going','not_going','maybe')),
    CONSTRAINT uq_user_event UNIQUE (user_id, event_id)
);

CREATE INDEX idx_rsvp_event ON rsvp(event_id);
CREATE INDEX idx_rsvp_event_status ON rsvp(event_id, status);

-- RSVP for participant user to completed event (user_id=1, event_id=6)
INSERT INTO rsvp(user_id, event_id, status, checked_in) VALUES (1, 6, 'going', TRUE);

-- RSVP for participant user to ongoing event (user_id=1, event_id=7)
INSERT INTO rsvp(user_id, event_id, status, checked_in) VALUES (1, 7, 'going', FALSE);
