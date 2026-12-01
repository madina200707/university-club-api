-- University Club Management API - database schema (PostgreSQL)
-- Idempotent: safe to run many times. Executed automatically on application start,
-- or manually:  psql -U postgres -d university_clubs -f src/main/resources/schema.sql

CREATE TABLE IF NOT EXISTS clubs (
    id           BIGSERIAL     PRIMARY KEY,
    name         VARCHAR(100)  NOT NULL UNIQUE,
    description  VARCHAR(1000),
    category     VARCHAR(30)   NOT NULL
                 CHECK (category IN ('ACADEMIC', 'SPORTS', 'ARTS', 'TECHNOLOGY', 'VOLUNTEERING', 'OTHER')),
    max_members  INTEGER       NOT NULL CHECK (max_members BETWEEN 2 AND 500),
    created_at   TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS students (
    id              BIGSERIAL     PRIMARY KEY,
    first_name      VARCHAR(50)   NOT NULL,
    last_name       VARCHAR(50)   NOT NULL,
    email           VARCHAR(120)  NOT NULL UNIQUE,
    student_number  VARCHAR(10)   NOT NULL UNIQUE,
    faculty         VARCHAR(100)  NOT NULL,
    year_of_study   INTEGER       NOT NULL CHECK (year_of_study BETWEEN 1 AND 6),
    created_at      TIMESTAMP     NOT NULL DEFAULT NOW()
);

-- One student has many memberships, one club has many memberships (many-to-many through this table).
CREATE TABLE IF NOT EXISTS memberships (
    id          BIGSERIAL    PRIMARY KEY,
    student_id  BIGINT       NOT NULL REFERENCES students (id) ON DELETE CASCADE,
    club_id     BIGINT       NOT NULL REFERENCES clubs (id)    ON DELETE CASCADE,
    role        VARCHAR(20)  NOT NULL DEFAULT 'MEMBER'
                CHECK (role IN ('MEMBER', 'ORGANIZER', 'PRESIDENT')),
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
                CHECK (status IN ('ACTIVE', 'LEFT')),
    joined_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    left_at     TIMESTAMP,
    CHECK (status = 'ACTIVE' OR left_at IS NOT NULL)
);

-- Business rules repeated at database level as a last line of defence:
-- a student can have only ONE active membership in the same club ...
CREATE UNIQUE INDEX IF NOT EXISTS ux_memberships_active_student_club
    ON memberships (student_id, club_id) WHERE status = 'ACTIVE';
-- ... and a club can have only ONE active president.
CREATE UNIQUE INDEX IF NOT EXISTS ux_memberships_one_president
    ON memberships (club_id) WHERE role = 'PRESIDENT' AND status = 'ACTIVE';

-- One club has many events.
CREATE TABLE IF NOT EXISTS events (
    id           BIGSERIAL     PRIMARY KEY,
    club_id      BIGINT        NOT NULL REFERENCES clubs (id) ON DELETE CASCADE,
    title        VARCHAR(150)  NOT NULL,
    description  VARCHAR(2000),
    location     VARCHAR(150)  NOT NULL,
    starts_at    TIMESTAMP     NOT NULL,
    ends_at      TIMESTAMP     NOT NULL,
    capacity     INTEGER       CHECK (capacity IS NULL OR capacity > 0),
    created_at   TIMESTAMP     NOT NULL DEFAULT NOW(),
    CHECK (ends_at > starts_at),
    UNIQUE (club_id, title, starts_at)
);

CREATE INDEX IF NOT EXISTS ix_memberships_club   ON memberships (club_id);
CREATE INDEX IF NOT EXISTS ix_memberships_student ON memberships (student_id);
CREATE INDEX IF NOT EXISTS ix_events_club_start  ON events (club_id, starts_at);
