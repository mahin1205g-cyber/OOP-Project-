-- Keep all account rows and their ADMIN roles; remove only the obsolete privilege flag.
DROP INDEX IF EXISTS uq_app_users_single_super_admin;
ALTER TABLE app_users DROP CONSTRAINT IF EXISTS ck_super_admin_is_admin;
ALTER TABLE app_users DROP COLUMN IF EXISTS is_super_admin;
