-- Session ids are opaque, client-generated identifiers. Older clients used a
-- timestamp/random-suffix format rather than UUIDs, so store them as text to
-- keep that history syncable and to accept future identifier formats.
ALTER TABLE focus_sessions
    ALTER COLUMN id TYPE TEXT USING id::text;

ALTER TABLE activity_sessions
    ALTER COLUMN id TYPE TEXT USING id::text;
