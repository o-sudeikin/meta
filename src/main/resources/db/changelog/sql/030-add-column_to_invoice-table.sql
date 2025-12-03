-- liquibase formatted sql

-- changeset o.sudeikin:030-1 stripComments:true
-- comment: add new column to invoice table
alter table invoices add customer_id int null;