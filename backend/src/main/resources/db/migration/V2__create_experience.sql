CREATE TABLE experience (
    id          BIGSERIAL PRIMARY KEY,
    company     VARCHAR(150) NOT NULL,
    role        VARCHAR(150) NOT NULL,
    location    VARCHAR(120),
    start_date  DATE         NOT NULL,
    end_date    DATE,                     -- NULL = current position
    description TEXT         NOT NULL,    -- one bullet point per line
    CONSTRAINT chk_experience_dates CHECK (end_date IS NULL OR end_date >= start_date)
);

INSERT INTO experience (company, role, location, start_date, end_date, description)
VALUES
    (
        'Solutiance AG',
        'Working Student, Full Stack Development',
        'Potsdam, Germany',
        DATE '2026-04-01',
        DATE '2026-10-02',
        'Developed features for a facility management web app (React, TypeScript, MobX), including multi-select defect resolution and Excel export with Apache POI
Worked on PDF report generation (Java/Spring, Handlebars)
Contributed to an AI-assisted, test-driven development workflow in a small team: wrote the core prompt and reduced redundant generated tests'
    ),
    (
        'Solutiance AG',
        'AI Intern, Workflow Optimization',
        'Potsdam, Germany',
        DATE '2025-09-01',
        DATE '2026-02-28',
        'Workflow optimization and prompt engineering for internal processes'
    );
