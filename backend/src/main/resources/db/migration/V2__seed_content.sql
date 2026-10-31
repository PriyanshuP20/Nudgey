-- Server-driven content, revision 1. Payloads are English-first; the client
-- falls back to bundled copy for locales the server does not yet ship.

INSERT INTO content_revisions (kind, revision) VALUES
    ('activities', 1),
    ('missions', 1),
    ('quotes', 1),
    ('reminder_templates', 1),
    ('config', 1)
ON CONFLICT (kind) DO NOTHING;

INSERT INTO content_payloads (kind, revision, locales, payload) VALUES
('activities', 1, ARRAY['en'], $activities$[
  {
    "id": "go-for-a-walk",
    "category": "MOVE",
    "durationMinutes": 5,
    "energy": "LOW",
    "bestTime": "ANY_TIME",
    "popularity": 100,
    "addedOrder": 10,
    "copy": {"en": {
      "title": "Go for a walk",
      "shortDescription": "Fresh air, a clearer mind, and a quick energy boost.",
      "whyItHelps": "A short walk can reduce stress, improve focus, boost your mood, and give you a fresh perspective.",
      "steps": [
        {"title": "Put on comfortable shoes", "body": "Step outside and get ready."},
        {"title": "Find a safe and pleasant route", "body": "Your neighborhood, a park, or just around the block."},
        {"title": "Walk at a relaxed pace", "body": "No rush; notice the air, sounds, and sights."}
      ],
      "tips": ["Try leaving your phone behind.", "Look around and notice small details.", "Continue for longer if it feels good."]
    }},
    "art": {"ref": "activity_walk"}
  },
  {
    "id": "listen-to-music",
    "category": "CREATE",
    "durationMinutes": 10,
    "energy": "LOW",
    "bestTime": "ANY_TIME",
    "popularity": 94,
    "addedOrder": 9,
    "copy": {"en": {
      "title": "Listen to music",
      "shortDescription": "Reset your mood with your favorites.",
      "whyItHelps": "Music can shift your energy, soften a hard moment, and help you feel more present.",
      "steps": [
        {"title": "Pick a mood", "body": "Choose something that matches how you want to feel."},
        {"title": "Close the other tabs", "body": "Give the music your full attention."}
      ],
      "tips": ["Try an album instead of a shuffle.", "Notice one instrument at a time."]
    }},
    "art": {"ref": "activity_sapling_dim"}
  },
  {
    "id": "stretch",
    "category": "UNWIND",
    "durationMinutes": 5,
    "energy": "LOW",
    "bestTime": "ANY_TIME",
    "popularity": 90,
    "addedOrder": 8,
    "copy": {"en": {
      "title": "Stretch",
      "shortDescription": "Loosen up and feel better.",
      "whyItHelps": "Gentle movement releases tension and helps you reconnect with your body.",
      "steps": [
        {"title": "Put your phone aside", "body": "Give your attention a quiet place to rest."},
        {"title": "Take a slow breath", "body": "Inhale gently, then let the exhale be longer."},
        {"title": "Soften your shoulders", "body": "Move only as far as feels comfortable."}
      ],
      "tips": ["Never bounce into a stretch.", "Stop if anything hurts."]
    }},
    "art": {"ref": "activity_stones"}
  },
  {
    "id": "journal",
    "category": "CREATE",
    "durationMinutes": 10,
    "energy": "LOW",
    "bestTime": "EVENING",
    "popularity": 86,
    "addedOrder": 7,
    "copy": {"en": {
      "title": "Journal",
      "shortDescription": "Clear your mind in a few minutes.",
      "whyItHelps": "Writing things down can make a busy mind feel lighter and more organized.",
      "steps": [
        {"title": "Set the scene", "body": "Gather a notebook or open a blank page."},
        {"title": "Write without judging", "body": "Let the first version be messy."},
        {"title": "Stop while it feels good", "body": "Leave a little energy for next time."}
      ],
      "tips": ["Done is better than perfect.", "Keep the first attempt small."]
    }},
    "art": {"ref": "activity_leaves"}
  },
  {
    "id": "read-a-book",
    "category": "LEARN",
    "durationMinutes": 15,
    "energy": "MEDIUM",
    "bestTime": "ANY_TIME",
    "popularity": 82,
    "addedOrder": 6,
    "copy": {"en": {
      "title": "Read a book",
      "shortDescription": "Step into a different world.",
      "whyItHelps": "A few pages can slow racing thoughts and give your attention a calm place to land.",
      "steps": [
        {"title": "Choose something easy to return to", "body": "A chapter, an essay, or a few pages is enough."},
        {"title": "Settle in", "body": "Put the phone out of reach and read slowly."}
      ],
      "tips": ["Stop at a natural pause.", "Keep a marker for next time."]
    }},
    "art": {"ref": "activity_sapling_bright"}
  },
  {
    "id": "cook-something-simple",
    "category": "CREATE",
    "durationMinutes": 15,
    "energy": "MEDIUM",
    "bestTime": "EVENING",
    "popularity": 78,
    "addedOrder": 5,
    "copy": {"en": {
      "title": "Cook something simple",
      "shortDescription": "Nourish yourself with a quick, healthy meal.",
      "whyItHelps": "Cooking with attention is a small act of care that engages your senses.",
      "steps": [
        {"title": "Pick one simple recipe", "body": "Fewer steps means more presence."},
        {"title": "Notice the senses", "body": "Smell, texture, sound, and color are part of the pause."}
      ],
      "tips": ["Clean as you go.", "Eat without a screen."]
    }},
    "art": {"ref": "activity_sapling_glow"}
  },
  {
    "id": "tidy-your-space",
    "category": "MOVE",
    "durationMinutes": 10,
    "energy": "MEDIUM",
    "bestTime": "MORNING",
    "popularity": 74,
    "addedOrder": 4,
    "copy": {"en": {
      "title": "Tidy your space",
      "shortDescription": "A cleaner space, a calmer mind.",
      "whyItHelps": "A small reset in your surroundings can make the rest of the day feel lighter.",
      "steps": [
        {"title": "Choose one small zone", "body": "A desk, a shelf, or one corner is enough."},
        {"title": "Make one pass", "body": "Put away, wipe down, and stop when the timer ends."}
      ],
      "tips": ["Don't reorganize the whole room.", "Leave the rest for another pause."]
    }},
    "art": {"ref": "activity_forest"}
  },
  {
    "id": "do-something-creative",
    "category": "CREATE",
    "durationMinutes": 15,
    "energy": "MEDIUM",
    "bestTime": "ANY_TIME",
    "popularity": 70,
    "addedOrder": 3,
    "copy": {"en": {
      "title": "Do a creative activity",
      "shortDescription": "Draw, doodle, or try something new.",
      "whyItHelps": "Making something without a goal gives your mind room to play.",
      "steps": [
        {"title": "Set the scene", "body": "Gather one simple tool and give yourself a little space."},
        {"title": "Make without judging", "body": "Let the first version be messy. This is time for you."},
        {"title": "Stop while it feels good", "body": "Leave a little energy for next time."}
      ],
      "tips": ["Done is better than perfect.", "Keep the first attempt small."]
    }},
    "art": {"ref": "activity_sapling"}
  },
  {
    "id": "call-someone",
    "category": "CONNECT",
    "durationMinutes": 10,
    "energy": "LOW",
    "bestTime": "EVENING",
    "popularity": 66,
    "addedOrder": 2,
    "copy": {"en": {
      "title": "Call someone you miss",
      "shortDescription": "A little warmth, both ways.",
      "whyItHelps": "A real conversation can turn a lonely moment into a felt connection.",
      "steps": [
        {"title": "Pick one person", "body": "Someone you have been meaning to reach."},
        {"title": "Send a simple hello", "body": "A call or voice note is enough."}
      ],
      "tips": ["You don't need a reason.", "Keep it short if that feels easier."]
    }},
    "art": {"ref": "activity_leaves"}
  },
  {
    "id": "longer-walk",
    "category": "MOVE",
    "durationMinutes": 30,
    "energy": "MEDIUM",
    "bestTime": "MORNING",
    "popularity": 62,
    "addedOrder": 1,
    "copy": {"en": {
      "title": "Take a longer walk",
      "shortDescription": "More time outside, more room to breathe.",
      "whyItHelps": "A longer walk gives your thoughts space to settle while your body keeps moving.",
      "steps": [
        {"title": "Choose a route with a little variety", "body": "A park, a waterfront, or a new street."},
        {"title": "Start easy", "body": "Warm up for the first few minutes."},
        {"title": "Turn back when you are halfway", "body": "Keep enough energy for the return."}
      ],
      "tips": ["Bring water.", "Leave the phone on silent."]
    }},
    "art": {"ref": "activity_walk"}
  }
]$activities$::jsonb)
ON CONFLICT (kind, revision) DO NOTHING;

INSERT INTO content_payloads (kind, revision, locales, payload) VALUES
('missions', 1, ARRAY['en'], $missions$[
  {"id":"focus_25","period":"DAILY","target":1,"rewardXp":50,"manual":false,"sortKey":1,
   "copy":{"en":{"title":"Focus for 25 minutes","description":"Complete a 25-minute focus session today."}}},
  {"id":"short_break","period":"DAILY","target":1,"rewardXp":20,"manual":true,"sortKey":2,
   "copy":{"en":{"title":"Take a short break","description":"Step away and reset for a few minutes."}}},
  {"id":"social_free","period":"DAILY","target":1,"rewardXp":30,"manual":true,"sortKey":3,
   "copy":{"en":{"title":"Connect with someone","description":"Reach out to someone you care about."}}},
  {"id":"weekly_sessions","period":"WEEKLY","target":5,"rewardXp":150,"manual":false,"sortKey":4,
   "copy":{"en":{"title":"Complete 5 focus sessions","description":"Finish five focus sessions this week."}}},
  {"id":"weekly_streak","period":"WEEKLY","target":3,"rewardXp":100,"manual":false,"sortKey":5,
   "copy":{"en":{"title":"Keep a 3-day streak","description":"Focus on three consecutive days."}}},
  {"id":"weekly_focus_time","period":"WEEKLY","target":120,"rewardXp":120,"manual":false,"sortKey":6,
   "copy":{"en":{"title":"Focus for 120 minutes","description":"Accumulate two hours of focus this week."}}},
  {"id":"seven_day_challenge","period":"SPECIAL","target":7,"rewardXp":500,"manual":false,"sortKey":7,
   "copy":{"en":{"title":"7-day challenge","description":"Build your best streak of seven days."}}}
]$missions$::jsonb)
ON CONFLICT (kind, revision) DO NOTHING;

INSERT INTO content_payloads (kind, revision, locales, payload) VALUES
('quotes', 1, ARRAY['en'], $quotes$[
  {"id":"quote-stillness","copy":{"en":"Almost everything will work again if you unplug it for a few minutes, including you."},"author":"Anne Lamott","tone":"CALM","weight":10},
  {"id":"quote-small-steps","copy":{"en":"Small steps are still steps. Keep going."},"tone":"ENCOURAGING","weight":8},
  {"id":"quote-breathe","copy":{"en":"You do not have to finish everything today."},"tone":"CALM","weight":7},
  {"id":"quote-return","copy":{"en":"The pause is part of the work."},"tone":"FOCUSED","weight":6},
  {"id":"quote-enough","copy":{"en":"You are allowed to do less and still be enough."},"tone":"GENTLE","weight":5}
]$quotes$::jsonb)
ON CONFLICT (kind, revision) DO NOTHING;

INSERT INTO content_payloads (kind, revision, locales, payload) VALUES
('reminder_templates', 1, ARRAY['en'], $templates$[
  {"id":"reminder-morning","copy":{"en":{"title":"A gentle start","body":"Pick one small focus for the morning."}},"scheduling":{"kind":"fixed","windowStartHour":8,"windowEndHour":10}},
  {"id":"reminder-afternoon","copy":{"en":{"title":"Reset your attention","body":"A short pause can change the rest of the afternoon."}},"scheduling":{"kind":"interval","spacingHours":3}},
  {"id":"reminder-evening","copy":{"en":{"title":"Close the day softly","body":"Notice what went well, then let the day end."}},"scheduling":{"kind":"fixed","windowStartHour":20,"windowEndHour":22}}
]$templates$::jsonb)
ON CONFLICT (kind, revision) DO NOTHING;

INSERT INTO content_payloads (kind, revision, locales, payload) VALUES
('config', 1, ARRAY['en'], $config$
{
  "flags": {"backend.enable": true, "sync.enable": true, "content.serverDriven": true},
  "killSwitches": {},
  "thresholds": {"syncBatchOps": 100, "syncBatchBytes": 524288},
  "latestAppVersion": "1.0.0",
  "updatePolicy": {
    "android": {
      "minSupportedVersion": "1.0.0",
      "softPromptVersion": "1.0.0",
      "latestVersion": "1.0.0",
      "storeUrl": "https://play.google.com/store/apps/details?id=com.littlebridge.nudgey",
      "releaseNotes": []
    },
    "ios": {
      "minSupportedVersion": "1.0.0",
      "softPromptVersion": "1.0.0",
      "latestVersion": "1.0.0",
      "storeUrl": "https://apps.apple.com/",
      "releaseNotes": []
    }
  }
}
$config$::jsonb)
ON CONFLICT (kind, revision) DO NOTHING;

INSERT INTO mission_definitions (id, period, target, reward_xp, manual, sort_key, revision)
VALUES
    ('focus_25', 'DAILY', 1, 50, false, 1, 1),
    ('short_break', 'DAILY', 1, 20, true, 2, 1),
    ('social_free', 'DAILY', 1, 30, true, 3, 1),
    ('weekly_sessions', 'WEEKLY', 5, 150, false, 4, 1),
    ('weekly_streak', 'WEEKLY', 3, 100, false, 5, 1),
    ('weekly_focus_time', 'WEEKLY', 120, 120, false, 6, 1),
    ('seven_day_challenge', 'SPECIAL', 7, 500, false, 7, 1)
ON CONFLICT (id) DO NOTHING;
