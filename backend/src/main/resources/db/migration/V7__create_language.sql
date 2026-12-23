-- Spoken languages. Programming languages are skills.
CREATE TABLE language (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(50) NOT NULL,
    level      VARCHAR(50) NOT NULL,    -- "Native" or a CEFR level such as C1
    sort_order INTEGER     NOT NULL     -- lowest first, chosen by hand
);

INSERT INTO language (name, level, sort_order)
VALUES ('Turkish', 'Native', 10),
       ('English', 'C1', 20),
       ('German', 'A1', 30);
