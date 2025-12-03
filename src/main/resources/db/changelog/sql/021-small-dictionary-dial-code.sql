-- liquibase formatted sql
-- changeset cut_avaiable_country_codes:1
DELETE FROM dictionary_dial_code;

INSERT INTO dictionary_dial_code (dial_code, name, code) VALUES
('48', 'Poland', 'PL'),
('41', 'Switzerland', 'CH'),
('33', 'France', 'FR'),
('49', 'Germany', 'DE'),
('39', 'Italy', 'IT'),
('1', 'USA', 'US'),
('1', 'Canada', 'CA'),
('380', 'Ukraine', 'UA'),
('63', 'Philippines', 'PH'),
('65', 'Singapore', 'SG'),
('968', 'Oman', 'OM'),
('92', 'Pakistan', 'PK'),
('44', 'United Kingdom', 'GB'),
('971', 'United Arab Emirates', 'AE'),
('974', 'Qatar', 'QA'),
('62', 'Indonesia', 'ID');

DELETE FROM pricing
WHERE calling_code NOT IN (SELECT dial_code FROM dictionary_dial_code);