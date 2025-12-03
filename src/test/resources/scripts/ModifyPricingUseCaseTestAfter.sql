-- Disable foreign key checks temporarily to avoid constraint violations
SET FOREIGN_KEY_CHECKS = 0;

-- Delete in reverse dependency order or use TRUNCATE for faster cleanup
TRUNCATE TABLE pricing_tier;
TRUNCATE TABLE pricing_tier_has_range;
TRUNCATE TABLE pricing_tier_range;
TRUNCATE TABLE pricing;
TRUNCATE TABLE meta_target;
TRUNCATE TABLE meta_phone_number;
TRUNCATE TABLE meta_account;
TRUNCATE TABLE meta_tenant;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;