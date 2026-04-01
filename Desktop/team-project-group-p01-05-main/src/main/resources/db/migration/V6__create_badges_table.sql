CREATE TABLE badges (
    badge_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    photo VARCHAR(255),
    description VARCHAR(255) NOT NULL
);

CREATE TABLE user_badges (
  user_badge_id INT PRIMARY KEY AUTO_INCREMENT,
  user_id INT NOT NULL,
  badge_id INT NOT NULL,
  earned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_user_badges_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
  CONSTRAINT fk_user_badges_badge FOREIGN KEY (badge_id) REFERENCES badges(badge_id) ON DELETE CASCADE,
  CONSTRAINT uq_user_badge UNIQUE (user_id, badge_id)
);

CREATE INDEX idx_user_badges_user ON user_badges(user_id);
CREATE INDEX idx_user_badges_badge ON user_badges(badge_id);

INSERT INTO badges (name, photo, description) VALUES
('RSVP Starter', '/images/badges/rsvp_starter.png', '5 events RSVP''d'),
('First Timer', '/images/badges/first_timer.png', '1 event attended'),
('Regular Attendee', '/images/badges/regular_attendee.png', '5 events attended'),
('Super Attendee', '/images/badges/super_attendee.png', '10 events attended'),
('New Member', '/images/badges/new_member.png', '1 month user'),
('Loyal Member', '/images/badges/loyal_member.png', '6 month user'),
('Veteran Member', '/images/badges/veteran_member.png', '1 year user');

