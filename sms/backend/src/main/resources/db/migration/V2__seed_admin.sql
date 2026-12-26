-- V2: No-op migration.
-- Initial admin seeding is handled at application startup by com.sms.service.AdminBootstrap
-- using ADMIN_BOOTSTRAP_USERNAME and ADMIN_BOOTSTRAP_PASSWORD from the environment,
-- so no admin password or hash is ever hardcoded in SQL migrations.
SELECT 1;
