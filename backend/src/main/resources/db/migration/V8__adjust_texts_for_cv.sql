-- The texts are printed in the CV too, where "the site you are looking at" makes no sense
UPDATE project
SET description = REPLACE(description, 'The site you are looking at.', 'My personal portfolio website.')
WHERE title = 'Portfolio Website';

-- Not to be confused with the spoken languages
UPDATE skill_category
SET name = 'Programming Languages'
WHERE name = 'Languages';
