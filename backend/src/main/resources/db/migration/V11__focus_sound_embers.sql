ALTER TABLE user_preferences
    DROP CONSTRAINT user_preferences_focus_sound_check;

ALTER TABLE user_preferences
    ADD CONSTRAINT user_preferences_focus_sound_check
        CHECK (focus_sound IN ('FOREST','RAIN','OCEAN','EMBERS','MUSIC','TICK_TOCK','WHITE_NOISE','VIBRATION','NONE'));
