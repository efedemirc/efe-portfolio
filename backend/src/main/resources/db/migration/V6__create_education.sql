CREATE TABLE education (
    id          BIGSERIAL PRIMARY KEY,
    degree      VARCHAR(150) NOT NULL,
    institution VARCHAR(150) NOT NULL,
    location    VARCHAR(120),
    start_date  DATE         NOT NULL,
    end_date    DATE,                     -- NULL = still studying
    CONSTRAINT chk_education_dates CHECK (end_date IS NULL OR end_date >= start_date)
);

INSERT INTO education (degree, institution, location, start_date, end_date)
VALUES ('B.Sc. Software Engineering', 'University of Europe for Applied Sciences (UE)', 'Potsdam, Germany',
        DATE '2023-09-01', DATE '2026-09-30');
