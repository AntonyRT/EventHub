CREATE TABLE events (
    event_id      INT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    description   VARCHAR(255),
    date_time     TIMESTAMP    NOT NULL,
    end_date_time TIMESTAMP    NOT NULL,
    location      VARCHAR(255) NOT NULL,
    category_id   INT          NOT NULL,
    user_id       INT          NOT NULL,
    tags          VARCHAR(1024),
    capacity      INT DEFAULT 50,
    rsvp_count    INT DEFAULT 0,
    attendance    INT DEFAULT 0,

    FOREIGN KEY (category_id) REFERENCES categories (category_id),
    FOREIGN KEY (user_id) REFERENCES users (user_id)
);

INSERT INTO EVENTS(title, description, date_time, end_date_time, location, category_id, user_id, tags)
VALUES ('Engineering Expo 2025',
        'A showcase of innovative engineering projects and technologies.',
        '2025-11-15 10:00:00',
        '2025-11-15 17:00:00',
        'Storey Hall, RMIT University',
        1,
        4,
        'engineering, expo, technology, innovation');

INSERT INTO EVENTS(title, description, date_time, end_date_time, location, category_id, user_id, tags)
VALUES ('Creative Arts Festival',
        'An exhibition of visual arts, design, and performance by School of Art students.',
        '2025-09-05 12:00:00',
        '2025-09-05 17:00:00',
        'RMIT Gallery',
        2,
        5,
        'exhibition, art, design');

INSERT INTO EVENTS(title, description, date_time, end_date_time, location, category_id, user_id, tags)
VALUES ('Business Networking Night',
        'Connect with industry leaders and alumni from the School of Business and Management.',
        '2025-11-25 17:00:00',
        '2025-11-25 20:00:00',
        'Garden Building, RMIT University',
        3,
        6,
        'business, networking, alumni, career');

INSERT INTO EVENTS(title, description, date_time, end_date_time, location, category_id, user_id, tags)
VALUES ('Health Innovation Seminar',
        'Talks and panels on mental health, public health, and medical tech innovations.',
        '2025-11-02 09:00:00',
        '2025-11-02 15:00:00',
        'Lecture Theatre 1, RMIT Bundoora Campus',
        4,
        4,
        'health, seminar, innovation, public health');

INSERT INTO EVENTS(title, description, date_time, end_date_time, location, category_id, user_id, tags)
VALUES ('Web App Development Workshop',
        'A hands-on workshop on building modern web applications using popular frameworks.',
        '2025-09-20 14:00:00',
        '2025-09-20 18:00:00',
        'Megaflex 3, RMIT University',
        1,
        5,
        'web development, workshop, coding, technology'
    );

    -- Completed event (already finished)
INSERT INTO EVENTS(title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES
    (
        'Completed Event', 
        'Test feedback form with this event! An event that has finished.', 
        '2025-09-01 10:00:00', 
        '2025-09-01 12:00:00', 
        'Completed Hall', 
        1, 
        6,
        null
    );

-- Ongoing event (currently happening)
INSERT INTO EVENTS(title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES
    (
        'Ongoing Event', 
        'Test check-in functionality with this event! An event that is ongoing.', 
        '2025-10-10 09:00:00', 
        '2025-11-10 18:00:00', 
        'Ongoing Hall', 
        1, 
        6,
        null
    );


-- Future event 1
INSERT INTO events(title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES
    (
        'AI & Machine Learning Summit',
        'Explore the latest trends in artificial intelligence and machine learning applications.',
        '2025-12-05 13:00:00',
        '2025-12-05 16:00:00',
        'Innovation Hub, RMIT City Campus',
        1,
        6, 
        'AI, machine learning, technology, innovation'
    );

-- Future event 2
INSERT INTO events(title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES
    (
        'Student Leadership Conference',
        'Develop leadership skills and network with student leaders across disciplines.',
        '2025-11-18 09:00:00',
        '2025-11-18 15:00:00',
        'Building 80, RMIT University',
        2,
        7,
        'leadership, education, networking, career'
    );

-- Future event 3
INSERT INTO events(title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES
    (
        'Sustainability & Green Tech Expo',
        'Showcase of sustainable technologies and environmental innovation projects.',
        '2025-12-10 10:00:00',
        '2025-12-10 17:00:00',
        'Swanston Academic Building',
        1,
        5,
        'sustainability, green tech, environment, innovation'
    );

-- Future event 4
INSERT INTO events(title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES
    (
        'Career Fair 2025',
        'Meet potential employers and explore internship and graduate opportunities.',
        '2025-11-28 10:00:00',
        '2025-11-28 16:00:00',
        'Melbourne Convention Centre',
        3,
        4,
        'career, jobs, internships, recruitment, networking'
    );

-- Future event 5
INSERT INTO events(title, description, date_time, end_date_time, location, category_id, user_id, tags) VALUES
    (
        'Cybersecurity Awareness Workshop',
        'Learn about digital security, ethical hacking, and protecting your data online.',
        '2025-12-15 14:00:00',
        '2025-12-15 17:00:00',
        'Computer Lab 5, Building 14',
        1,
        6,
        'cybersecurity, workshop, technology, security'
    );

