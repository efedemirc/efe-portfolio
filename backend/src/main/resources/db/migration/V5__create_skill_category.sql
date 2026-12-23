CREATE TABLE skill_category (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    skills     TEXT         NOT NULL,   -- one skill per line
    sort_order INTEGER      NOT NULL    -- lowest first, chosen by hand
);

INSERT INTO skill_category (name, skills, sort_order)
VALUES
    ('Languages', 'Java
TypeScript
JavaScript
Python
SQL', 10),
    ('Backend', 'Spring Boot
Hibernate/JPA
REST APIs
Maven', 20),
    ('Frontend', 'React
MobX
HTML
CSS', 30),
    ('Databases', 'PostgreSQL', 40),
    ('Machine Learning', 'PyTorch
scikit-learn
pandas', 50),
    ('Tools and Testing', 'Git
Docker
JUnit
Test-Driven Development', 60);
