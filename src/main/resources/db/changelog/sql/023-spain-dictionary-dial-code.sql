-- liquibase formatted sql
-- changeset add spain to the list:1
INSERT INTO dictionary_dial_code (dial_code, name, code) VALUES
('34', 'Spain', 'ES');
