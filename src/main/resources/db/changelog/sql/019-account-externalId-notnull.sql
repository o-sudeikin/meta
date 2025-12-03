-- liquibase formatted sql
-- changeset account-externalId-not-null:1

UPDATE meta_account
SET external_id = (SELECT UUID())
WHERE external_id IS NULL;

ALTER TABLE meta_account
MODIFY external_id VARCHAR(255) NOT NULL;