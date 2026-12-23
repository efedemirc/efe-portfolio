-- The site shows projects in a timeline. The year is enough, projects have no exact dates.
ALTER TABLE project ADD COLUMN year INTEGER;

UPDATE project SET year = 2026 WHERE title IN ('Dysarthria Detection from Speech', 'Portfolio Website');
UPDATE project SET year = 2025 WHERE title = 'Fake News Detection: What Is the Model Really Learning?';

ALTER TABLE project ALTER COLUMN year SET NOT NULL;
