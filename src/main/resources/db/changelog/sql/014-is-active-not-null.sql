-- liquibase formatted sql
-- changeset existed phone numbers :1
UPDATE meta_phone_number
    SET is_active = TRUE;

-- changeset alter phone number :2
ALTER TABLE meta_phone_number
    MODIFY COLUMN is_active BOOLEAN NOT NULL DEFAULT FALSE;