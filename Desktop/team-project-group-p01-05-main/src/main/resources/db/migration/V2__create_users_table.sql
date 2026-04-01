CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(50) NOT NULL,
    enabled BOOLEAN NOT NULL,
    rsvp_count INT DEFAULT 0,
    checkin_count INT DEFAULT 0,
    date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO users (username, email, password, role, enabled) VALUES
('participant', 'participant@eventhub.com', 'participant', 'ROLE_PARTICIPANT', true),
('participant2', 'participant2@eventhub.com', 'participant2', 'ROLE_PARTICIPANT', true),
('participant3', 'participant3@eventhub.com', 'participant3', 'ROLE_PARTICIPANT', true),
('manager', 'manager@eventhub.com', 'manager', 'ROLE_EVENT_MANAGER', true),
('manager2', 'manager2@eventhub.com', 'manager2', 'ROLE_EVENT_MANAGER', true),
('manager3', 'manager3@eventhub.com', 'manager3', 'ROLE_EVENT_MANAGER', true),
('admin', 'admin@eventhub.com', 'admin', 'ROLE_ADMIN', true);