#!/usr/bin/env bash
#
# Bootstrap and recover admin access without an existing administrator.
#
# The API can only grant or revoke roles for callers who are already admins.
# This script writes the same `admin_roles` row (and audit entry) directly, so
# it is the recovery path for a locked-out or first-time install.
#
# Requirements:
#   - DATABASE_URL (postgres://, postgresql://, or jdbc:postgresql://)
#   - psql on PATH (or set PSQL=/path/to/psql)
#
# Usage:
#   scripts/grant_admin.sh <firebase-uid>            # grant / re-grant
#   scripts/grant_admin.sh --revoke <firebase-uid>   # revoke with tombstone
#   scripts/grant_admin.sh --list                    # show managed roles
#
# Optional:
#   NUDGEY_BOOTSTRAP_ACTOR  audit actor uid (default: bootstrap)
#   PGPASSWORD              database password when the URL omits it
#
set -euo pipefail

usage() {
    sed -n '2,24p' "$0" | sed 's/^# \{0,1\}//'
    exit "${1:-0}"
}

MODE="grant"
UID_ARG=""

while (($# > 0)); do
    case "$1" in
        --grant)
            MODE="grant"
            ;;
        --revoke)
            MODE="revoke"
            ;;
        --list)
            MODE="list"
            ;;
        -h|--help)
            usage 0
            ;;
        -*)
            echo "Unknown option: $1" >&2
            usage 1
            ;;
        *)
            if [[ -n "$UID_ARG" ]]; then
                echo "Only one uid may be provided" >&2
                usage 1
            fi
            UID_ARG="$1"
            ;;
    esac
    shift
done

: "${DATABASE_URL:?DATABASE_URL is required}"
DB_URL="${DATABASE_URL#jdbc:}"
PSQL="${PSQL:-psql}"
ACTOR="${NUDGEY_BOOTSTRAP_ACTOR:-bootstrap}"

command -v "$PSQL" >/dev/null 2>&1 || {
    echo "psql was not found. Install the PostgreSQL client or set PSQL." >&2
    exit 1
}

if [[ "$MODE" == "list" ]]; then
    "$PSQL" "$DB_URL" -v ON_ERROR_STOP=1 -c \
        "SELECT uid, role, granted_by, granted_at, revoked_at FROM admin_roles ORDER BY granted_at DESC;"
    exit 0
fi

if [[ -z "$UID_ARG" ]]; then
    echo "A Firebase uid is required." >&2
    usage 1
fi

if [[ "$MODE" == "grant" ]]; then
    ACTION="admin.role.grant"
    REVOKED_AT="NULL"
    ON_CONFLICT="role = 'admin', granted_by = EXCLUDED.granted_by, granted_at = now(), revoked_at = NULL"
    VERB="Granted"
else
    ACTION="admin.role.revoke"
    REVOKED_AT="now()"
    ON_CONFLICT="revoked_at = now()"
    VERB="Revoked"
fi

"$PSQL" "$DB_URL" -v ON_ERROR_STOP=1 -v uid="$UID_ARG" -v actor="$ACTOR" <<SQL
BEGIN;

WITH before AS (
    SELECT jsonb_build_object(
        'uid', a.uid,
        'role', a.role,
        'grantedBy', a.granted_by,
        'grantedAt', a.granted_at,
        'revokedAt', a.revoked_at
    ) AS row
    FROM admin_roles a
    WHERE a.uid = :'uid'
), upserted AS (
    INSERT INTO admin_roles (uid, role, granted_by, granted_at, revoked_at)
    VALUES (:'uid', 'admin', :'actor', now(), $REVOKED_AT)
    ON CONFLICT (uid) DO UPDATE
        SET $ON_CONFLICT
    RETURNING jsonb_build_object(
        'uid', admin_roles.uid,
        'role', admin_roles.role,
        'grantedBy', admin_roles.granted_by,
        'grantedAt', admin_roles.granted_at,
        'revokedAt', admin_roles.revoked_at
    ) AS row
)
INSERT INTO audit_log (id, actor_uid, action, entity, entity_id, before, after)
SELECT gen_random_uuid(), :'actor', '$ACTION', 'admin_role', :'uid', b.row, u.row
FROM upserted u
LEFT JOIN before b ON TRUE;

COMMIT;
SQL

echo "$VERB admin role for uid: $UID_ARG (actor: $ACTOR)"
