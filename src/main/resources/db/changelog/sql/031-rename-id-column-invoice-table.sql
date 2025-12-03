-- liquibase formatted sql

-- changeset o.sudeikin:031-1 stripComments:true
-- comment: rename id column for invoice table;
alter table invoices
    change id `invoice_number` varchar(255) not null;