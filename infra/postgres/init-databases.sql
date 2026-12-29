-- Executed once by the official PostgreSQL image on an empty data volume.
-- Each domain service receives its own database. Do not share schemas between services.
CREATE DATABASE sprintpulse_auth OWNER sprintpulse;
CREATE DATABASE sprintpulse_project OWNER sprintpulse;
CREATE DATABASE sprintpulse_notification OWNER sprintpulse;
