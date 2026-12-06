CREATE TABLE trainers (
    id UUID PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    experience_years INTEGER NOT NULL
        CHECK (experience_years >= 0)
);

CREATE TABLE visitors (
    id UUID PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    training_level VARCHAR(20) NOT NULL,

    CONSTRAINT chk_visitors_training_level
        CHECK (training_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED'))
);

CREATE TABLE workout_types (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT NOT NULL
);

CREATE TABLE training_sessions (
    id UUID PRIMARY KEY,
    trainer_id UUID NOT NULL,
    workout_type_id UUID NOT NULL,
    starts_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    ends_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    required_level VARCHAR(20) NOT NULL,
    capacity INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL,

    CONSTRAINT fk_training_sessions_trainer
        FOREIGN KEY (trainer_id) REFERENCES trainers(id),

    CONSTRAINT fk_training_sessions_workout_type
        FOREIGN KEY (workout_type_id) REFERENCES workout_types(id),

    CONSTRAINT chk_training_sessions_time
        CHECK (ends_at > starts_at),

    CONSTRAINT chk_training_sessions_capacity
        CHECK (capacity > 0),

    CONSTRAINT chk_training_sessions_required_level
        CHECK (required_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),

    CONSTRAINT chk_training_sessions_status
        CHECK (status IN ('PLANNED', 'COMPLETED', 'CANCELLED'))
);

CREATE TABLE enrollments (
    id UUID PRIMARY KEY,
    visitor_id UUID NOT NULL,
    training_session_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,

    CONSTRAINT fk_enrollments_visitor
        FOREIGN KEY (visitor_id) REFERENCES visitors(id),

    CONSTRAINT fk_enrollments_training_session
        FOREIGN KEY (training_session_id) REFERENCES training_sessions(id),

    CONSTRAINT chk_enrollments_status
        CHECK (status IN ('BOOKED', 'CANCELLED', 'ATTENDED', 'MISSED'))
);