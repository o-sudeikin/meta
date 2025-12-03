-- liquibase formatted sql

-- changeset o.sudeikin:027-1 stripComments:true
-- comment: drop old pricing_tier_range index
alter table pricing_tier_range
drop key UK_pricing_tier_range_country;
