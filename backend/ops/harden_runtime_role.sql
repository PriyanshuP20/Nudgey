-- Runtime database least-privilege setup for Nudgey.
-- Run as the database owner / migration operator (Supabase `postgres`), not as
-- the runtime role. Append-only migrations are applied separately by
-- `nudgey_migrator`; the runtime role must not be able to create/alter schema.
--
-- 1) Remove migration capability from the runtime role.
REVOKE CREATE ON SCHEMA public FROM nudgey_api;
REVOKE nudgey_migrator FROM nudgey_api;

-- 2) Content, announcements, mission definitions and Flyway history are
--    read-only for the runtime role. Config changes are applied as new content
--    revisions by a migration.
REVOKE ALL ON TABLE public.flyway_schema_history,
    public.content_revisions,
    public.content_payloads,
    public.announcements,
    public.mission_definitions
    FROM nudgey_api;
GRANT SELECT ON TABLE public.flyway_schema_history,
    public.content_revisions,
    public.content_payloads,
    public.announcements,
    public.mission_definitions
    TO nudgey_api;

-- 3) Migration owners must not auto-grant DML to the runtime role on future
--    tables; each migration that creates a runtime-writable table must grant
--    its privileges explicitly.
ALTER DEFAULT PRIVILEGES FOR ROLE nudgey_migrator IN SCHEMA public
    REVOKE ALL ON TABLES FROM nudgey_api;
ALTER DEFAULT PRIVILEGES FOR ROLE nudgey_migrator IN SCHEMA public
    REVOKE ALL ON SEQUENCES FROM nudgey_api;
ALTER DEFAULT PRIVILEGES FOR ROLE postgres IN SCHEMA public
    REVOKE ALL ON TABLES FROM nudgey_api;
ALTER DEFAULT PRIVILEGES FOR ROLE postgres IN SCHEMA public
    REVOKE ALL ON SEQUENCES FROM nudgey_api;

-- 4) Data API roles must have no application table access while RLS is off
--    (the public Data API is unused; keep this true if the project stays that way).
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM anon, authenticated;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM anon, authenticated;

-- Verification queries (expected: runtime CREATE=f, membership empty, content
-- and flyway_history only SELECT, anon/authenticated no rows):
-- SELECT rolname, has_schema_privilege(rolname, 'public', 'CREATE') AS create_public
--   FROM pg_roles WHERE rolname IN ('nudgey_api','nudgey_migrator','anon','authenticated');
-- SELECT r.rolname AS role, m.rolname AS member FROM pg_auth_members am
--   JOIN pg_roles r ON r.oid = am.roleid JOIN pg_roles m ON m.oid = am.member
--   WHERE m.rolname = 'nudgey_api';
-- SELECT table_name, string_agg(privilege_type, ',' ORDER BY privilege_type)
--   FROM information_schema.role_table_grants
--   WHERE table_schema = 'public' AND grantee = 'nudgey_api'
--   GROUP BY table_name ORDER BY table_name;
-- SELECT grantee, table_name, privilege_type FROM information_schema.role_table_grants
--   WHERE table_schema = 'public' AND grantee IN ('anon','authenticated');
