-- Demo data. Idempotent (ON CONFLICT DO NOTHING): running it twice does not duplicate rows.
-- Manually:  psql -U postgres -d university_clubs -f src/main/resources/data.sql

INSERT INTO clubs (name, description, category, max_members) VALUES
    ('Robotics Club',      'Build robots and compete in national contests', 'TECHNOLOGY', 30),
    ('Debate Society',     'Weekly debates in English and Kazakh',          'ACADEMIC',   25),
    ('Football Team',      'University football team, training 3x a week',  'SPORTS',     22),
    ('Photography Club',   'Photo walks, workshops and exhibitions',        'ARTS',       15),
    ('Chess Club',         'Small chess circle - only 3 boards available',  'ACADEMIC',    3)
ON CONFLICT DO NOTHING;

INSERT INTO students (first_name, last_name, email, student_number, faculty, year_of_study) VALUES
    ('Aruzhan',  'Seitkali',   'aruzhan.seitkali@uni.edu',  '220101', 'Computer Science', 2),
    ('Daniyar',  'Bekov',      'daniyar.bekov@uni.edu',     '220102', 'Computer Science', 3),
    ('Aigerim',  'Nurlanova',  'aigerim.nurlanova@uni.edu', '220103', 'Law',              1),
    ('Timur',    'Akhmetov',   'timur.akhmetov@uni.edu',    '220104', 'Economics',        4),
    ('Madina',   'Omarova',    'madina.omarova@uni.edu',    '220105', 'Law',              2),
    ('Yerlan',   'Zhumabayev', 'yerlan.zhumabayev@uni.edu', '220106', 'Engineering',      3),
    ('Kamila',   'Sadykova',   'kamila.sadykova@uni.edu',   '220107', 'Economics',        1),
    ('Nursultan','Tokayev',    'nursultan.tokayev@uni.edu', '220108', 'Design',           2)
ON CONFLICT DO NOTHING;

INSERT INTO memberships (student_id, club_id, role, status, joined_at)
SELECT s.id, c.id, v.role, 'ACTIVE', v.joined_at::timestamp
FROM (VALUES
    ('aruzhan.seitkali@uni.edu',  'Robotics Club',    'PRESIDENT', '2026-09-05 10:00'),
    ('daniyar.bekov@uni.edu',     'Robotics Club',    'ORGANIZER', '2026-09-06 11:00'),
    ('aigerim.nurlanova@uni.edu', 'Robotics Club',    'MEMBER',    '2026-09-10 12:00'),
    ('timur.akhmetov@uni.edu',    'Robotics Club',    'MEMBER',    '2026-09-12 09:30'),
    ('daniyar.bekov@uni.edu',     'Debate Society',   'PRESIDENT', '2026-09-03 14:00'),
    ('madina.omarova@uni.edu',    'Debate Society',   'MEMBER',    '2026-09-15 15:00'),
    ('yerlan.zhumabayev@uni.edu', 'Football Team',    'PRESIDENT', '2026-09-01 08:00'),
    ('aruzhan.seitkali@uni.edu',  'Football Team',    'MEMBER',    '2026-09-20 18:00'),
    ('kamila.sadykova@uni.edu',   'Football Team',    'MEMBER',    '2026-09-21 18:00'),
    ('nursultan.tokayev@uni.edu', 'Photography Club', 'MEMBER',    '2026-10-01 16:00'),
    ('aigerim.nurlanova@uni.edu', 'Chess Club',       'PRESIDENT', '2026-09-02 13:00'),
    ('timur.akhmetov@uni.edu',    'Chess Club',       'MEMBER',    '2026-09-04 13:00'),
    ('madina.omarova@uni.edu',    'Chess Club',       'MEMBER',    '2026-09-08 13:00')
) AS v(email, club_name, role, joined_at), students s, clubs c
WHERE s.email = v.email AND c.name = v.club_name
ON CONFLICT DO NOTHING;

INSERT INTO events (club_id, title, description, location, starts_at, ends_at, capacity)
SELECT c.id, v.title, v.description, v.location, v.starts_at::timestamp, v.ends_at::timestamp, v.capacity
FROM (VALUES
    ('Robotics Club',    'Line-follower workshop', 'Hands-on Arduino session',  'Lab 305',        '2026-12-12 15:00', '2026-12-12 18:00', 20),
    ('Robotics Club',    'Spring robot contest',   'Internal qualification',    'Main hall',      '2027-03-14 10:00', '2027-03-14 17:00', NULL),
    ('Debate Society',   'Winter open debate',     'Topic announced on site',   'Room 101',       '2026-12-18 17:00', '2026-12-18 19:00', 60),
    ('Football Team',    'Friendly match vs KBTU', NULL,                        'Central stadium','2027-01-25 12:00', '2027-01-25 14:00', NULL),
    ('Photography Club', 'Night city photo walk',  'Bring a tripod',            'Republic Square','2026-12-20 19:00', '2026-12-20 22:00', 15)
) AS v(club_name, title, description, location, starts_at, ends_at, capacity), clubs c
WHERE c.name = v.club_name
ON CONFLICT DO NOTHING;
