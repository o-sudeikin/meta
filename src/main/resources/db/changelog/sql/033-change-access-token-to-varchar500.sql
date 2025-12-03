-- liquibase formatted sql

-- changeset antonsabliev:033-1 stripComments:true
-- comment: change access-token-filed to varchar 500

ALTER TABLE meta_account
    MODIFY access_token VARCHAR(500);