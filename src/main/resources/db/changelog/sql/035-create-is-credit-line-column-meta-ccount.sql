-- liquibase formatted sql

-- changeset antonsabliev:035-1 stripComments:true
-- comment: add is credit line shared field

ALTER TABLE meta_account
    ADD COLUMN is_credit_line_shared TINYINT(1) DEFAULT 0 NULL;