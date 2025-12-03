-- liquibase formatted sql

-- changeset antonsabliev:032-1 stripComments:true
-- comment: add status field to meta_account

ALTER TABLE meta_account ADD COLUMN status ENUM('ACTIVE', 'INACTIVE', 'IN_PROGRESS');