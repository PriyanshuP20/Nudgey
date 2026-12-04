-- Expose the App Limits flags in the remote-config admin dashboard.
-- The app defaults both flags locally (APP_GATE off, APP_GATE_HARD on); adding
-- registry entries lets operators toggle and target them without an APK change.

INSERT INTO flag_registry (key, kind, type, description, platform, introduced_in)
VALUES
    (
        'feature.app_gate',
        'flag',
        'BOOL',
        'Mindful app limits and app gate',
        'android',
        '1.1.0'
    ),
    (
        'feature.app_gate.hard',
        'flag',
        'BOOL',
        'Allow PREVENT-hard app limits',
        'android',
        '1.1.0'
    )
ON CONFLICT (key) DO NOTHING;
