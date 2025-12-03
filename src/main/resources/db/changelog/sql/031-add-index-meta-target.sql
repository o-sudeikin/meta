-- liquibase formatted sql

-- changeset v.prozapas:031-1 stripComments:true
-- comment: create index for meta_target.country_code
-- preconditions onFail:MARK_RAN
-- precondition-sql-check expectedResult:0 select count(*) from information_schema.statistics where table_name='meta_target' and index_name='idx_meta_target_country_code'
create index idx_meta_target_country_code on meta_target (country_code);