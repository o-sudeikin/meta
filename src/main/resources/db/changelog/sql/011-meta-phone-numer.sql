-- liquibase formatted sql
-- changeset add name and phone_number to meta_phone_number:1
ALTER TABLE meta_phone_number
    ADD COLUMN phone_number VARCHAR(255),
    ADD COLUMN name VARCHAR(255);

UPDATE meta_phone_number
    SET phone_number = 'FAKE';

UPDATE meta_phone_number
    SET name = 'FAKE';

ALTER TABLE meta_phone_number
    MODIFY COLUMN phone_number VARCHAR(255) NOT NULL,
    MODIFY COLUMN name VARCHAR(255) NOT NULL;






