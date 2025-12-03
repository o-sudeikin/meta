-- liquibase formatted sql

-- changeset antonsabliev:033-1 stripComments:true
-- comment: add pin field to meta_phone_number

ALTER TABLE meta_phone_number ADD COLUMN pin varchar(10);