-- liquibase formatted sql
-- changeset phone_number_foreign_key_account:1

ALTER TABLE meta_phone_number
    ADD CONSTRAINT fk_meta_phone_number_account
        FOREIGN KEY (account_id) REFERENCES meta_account(id)
            ON DELETE CASCADE;