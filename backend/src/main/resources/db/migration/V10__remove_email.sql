-- The address is in every job application, so the public site and the CV download do not need it
UPDATE profile SET email = NULL WHERE id = 1;
