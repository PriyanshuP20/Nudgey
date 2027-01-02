-- Retire the admin config CMS. Remote config is a single JSON blob stored in
-- content_payloads (kind = 'config') and served by GET /v1/content/config.
DROP TABLE IF EXISTS config_drafts;
DROP TABLE IF EXISTS config_versions;
DROP TABLE IF EXISTS flag_registry;
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS admin_roles;
