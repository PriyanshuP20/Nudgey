# Nudgey API — Current Status

**Verified:** 2026-10-31 (UTC) against the live Render deployment  
**Base URL:** `https://nudgey.onrender.com`  
**Environment:** `dev` (returned by `GET /v1`)  
**API version:** `v1`  
**Authentication:** Firebase ID token in `Authorization: Bearer <idToken>`

Companion Postman files:

- [`nudgey.postman_collection.json`](./nudgey.postman_collection.json)
- [`nudgey.postman_environment.json`](./nudgey.postman_environment.json)

All IDs and request IDs below are from disposable test accounts. Bearer tokens and refresh tokens are redacted.

**Result:** 28 routes working and 1 restricted (`POST /internal/jobs/run`).

---

## Status at a glance

| Method | Path | Auth | Status | Notes |
|---|---|---|---|---|
| `GET` | `/v1` | No | ✅ Working | Service identity |
| `GET` | `/v1/healthz` | No | ✅ Working | Process health |
| `GET` | `/v1/readyz` | No | ✅ Working | Database + auth readiness |
| `GET` | `/v1/bootstrap` | No | ✅ Working | Content revisions + server time |
| `GET` | `/v1/content/activities` | No | ✅ Working | 10 activities |
| `GET` | `/v1/content/missions` | No | ✅ Working | 7 missions |
| `GET` | `/v1/content/quotes` | No | ✅ Working | 5 quotes |
| `GET` | `/v1/content/reminder-templates` | No | ✅ Working | 3 templates |
| `GET` | `/v1/content/config` | No | ✅ Working | Flags, thresholds, update policy |
| `GET` | `/v1/me` | Bearer | ✅ Working | Profile / guest state |
| `GET` | `/v1/me/preferences` | Bearer | ✅ Working | Preferences + row version |
| `POST` | `/v1/devices` | Bearer | ✅ Working | Idempotent device upsert |
| `PATCH` | `/v1/devices/{clientId}` | Bearer | ✅ Working | FCM token / topics |
| `POST` | `/v1/feedback` | Bearer | ✅ Working | Requires registered device |
| `POST` | `/v1/sync/push` | Bearer | ✅ Working | Idempotent by `operationId` |
| `GET` | `/v1/sync/pull` | Bearer | ✅ Working | Cursor-based feed + tombstones |
| `GET` | `/v1/sync/outbox-status` | Bearer | ✅ Working | Dev diagnostic only |
| `POST` | `/v1/missions/{missionId}/claim` | Bearer | ✅ Working | Idempotency-Key required |
| `GET` | `/v1/rewards/balance` | Bearer | ✅ Working | XP balance + version |
| `GET` | `/v1/progress` | Bearer | ✅ Working | Timezone-aware progress |
| `GET` | `/v1/notifications` | Bearer | ✅ Working | Announcements feed |
| `POST` | `/v1/notifications/{id}/read` | Bearer | ✅ Working | Server read timestamp |
| `POST` | `/v1/notifications/test` | Bearer | ✅ Working | Sends a test FCM push; returns 202 + messageId |
| `POST` | `/v1/me/export` | Bearer | ✅ Working | Durable export job |
| `GET` | `/v1/me/export/{jobId}` | Bearer | ✅ Working | Poll job status |
| `GET` | `/v1/me/export/{jobId}/download` | Bearer | ✅ Working | JSON export document |
| `DELETE` | `/v1/me` | Bearer | ✅ Working | Durable account deletion |
| `GET` | `/v1/me/deletion/{jobId}` | Bearer | ✅ Working | Deletion job status |
| `POST` | `/internal/jobs/run` | Internal token | ⚠️ Restricted | 401 without `INTERNAL_JOBS_TOKEN`; not exercised with the secret in this pass |

---

## 1. Authentication

The backend accepts Firebase ID tokens. The app's first-launch path is anonymous sign-in.

```bash
export BASE="https://nudgey.onrender.com"
export FIREBASE_WEB_API_KEY="<your Firebase Web API key>"

export TOKEN=$(curl -sS -X POST \
  "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$FIREBASE_WEB_API_KEY" \
  -H 'Content-Type: application/json' \
  -d '{"returnSecureToken":true}' \
  | python3 -c 'import json,sys; print(json.load(sys.stdin)["idToken"])')
```

Response (token fields redacted):

```json
{
  "idToken": "<redacted JWT>",
  "email": "",
  "refreshToken": "<redacted>",
  "expiresIn": "3600",
  "localId": "c6dAyg9Z..."
}
```

The Web API key is public client configuration. It is available in `app/google-services.json` (`client[].api_key[].current_key`) or the Render `FIREBASE_WEB_API_KEY` environment variable.

Email/password accounts use the same Identity Toolkit API with `accounts:signUp` or `accounts:signInWithPassword`. A verified email token returns `isGuest: false` from `GET /v1/me`.

### Missing or invalid token

```bash
curl -sS "$BASE/v1/me"
```

```json
{
  "type": "https://nudgey.app/errors/e-unauthenticated",
  "title": "Authentication required",
  "status": 401,
  "code": "E-UNAUTHENTICATED",
  "detail": "A Bearer token is required",
  "requestId": "2b0d4fc4-e5fb-491c-a44e-61e60f2b9c26"
}
```

```bash
curl -sS "$BASE/v1/me" -H "Authorization: Bearer invalid-token"
```

```json
{
  "type": "https://nudgey.app/errors/e-invalid-token",
  "title": "Authentication required",
  "status": 401,
  "code": "E-INVALID-TOKEN",
  "detail": "The bearer token is invalid or expired",
  "requestId": "8f20c83a-51ab-4af2-a707-c5a0f7bb10a0"
}
```

---

## 2. Public endpoints

### `GET /v1`

```bash
curl -sS "$BASE/v1"
```

```json
{
  "service": "nudgey-backend",
  "api": "v1",
  "appEnv": "dev"
}
```

### `GET /v1/healthz`

```bash
curl -sS "$BASE/v1/healthz"
```

```json
{
  "status": "ok",
  "app": "nudgey-backend",
  "appEnv": "dev",
  "dbState": "ok",
  "epochMs": 1793449026251
}
```

### `GET /v1/readyz`

```bash
curl -sS "$BASE/v1/readyz"
```

```json
{
  "status": "ready",
  "checks": {
    "database": "ok",
    "auth": "ok"
  }
}
```

Returns `503` with `"status":"degraded"` when the database or auth verifier is unavailable.

### `GET /v1/bootstrap`

```bash
curl -sS "$BASE/v1/bootstrap"
```

```json
{
  "data": {
    "revisions": {
      "activities": 1,
      "missions": 1,
      "quotes": 1,
      "reminderTemplates": 1,
      "config": 1
    },
    "serverTimeEpochMillis": 1793449027750
  },
  "meta": {
    "requestId": "2413f743-79e1-4500-b88f-192ec135d964"
  }
}
```

### `GET /v1/content/activities`

Optional query parameters: `category`, `energy`, `durationBand`. Supports `If-None-Match` with the returned `ETag` (`304` when unchanged).

```bash
curl -sS "$BASE/v1/content/activities"
```

Response (truncated — 10 items returned):

```json
{
  "data": {
    "revision": 1,
    "items": [
      {
        "id": "go-for-a-walk",
        "art": { "ref": "activity_walk" },
        "copy": {
          "en": {
            "title": "Go for a walk",
            "shortDescription": "...",
            "whyItHelps": "...",
            "steps": [
              {
                "title": "Put on comfortable shoes",
                "body": "Step outside and get ready."
              }
            ],
            "tips": [
              "Try leaving your phone behind."
            ]
          }
        },
        "energy": "LOW",
        "bestTime": "ANY_TIME",
        "category": "MOVE",
        "addedOrder": 10,
        "popularity": 100,
        "durationMinutes": 5
      }
    ]
  },
  "meta": {
    "requestId": "88c914bb-cf24-42b6-a972-4d2494dde96f",
    "revision": 1,
    "etag": "\"activities-1\""
  }
}
```

Item fields: `id`, `art`, `copy`, `energy`, `bestTime`, `category`, `addedOrder`, `popularity`, `durationMinutes`.

### `GET /v1/content/missions`

```bash
curl -sS "$BASE/v1/content/missions"
```

```json
{
  "data": {
    "revision": 1,
    "items": [
      {
        "id": "focus_25",
        "copy": {
          "en": {
            "title": "Focus for 25 minutes",
            "description": "Complete a 25-minute focus session today."
          }
        },
        "manual": false,
        "period": "DAILY",
        "target": 1,
        "sortKey": 1,
        "rewardXp": 50
      },
      {
        "id": "short_break",
        "copy": {
          "en": {
            "title": "Take a short break",
            "description": "Step away and reset for a few minutes."
          }
        },
        "manual": true,
        "period": "DAILY",
        "target": 1,
        "sortKey": 2,
        "rewardXp": 20
      }
    ]
  },
  "meta": {
    "requestId": "29eea4b6-fe5e-4a4e-ac9d-4a203ce6f7bd",
    "revision": 1,
    "etag": "\"missions-1\""
  }
}
```

Response contains 7 missions in total.

### `GET /v1/content/quotes`

```bash
curl -sS "$BASE/v1/content/quotes"
```

```json
{
  "data": {
    "revision": 1,
    "items": [
      {
        "id": "quote-stillness",
        "copy": {
          "en": "Almost everything will work again if you unplug it for a few minutes, including you."
        },
        "tone": "CALM",
        "author": "Anne Lamott",
        "weight": 10
      }
    ]
  },
  "meta": {
    "requestId": "ddee899f-a25d-410f-b098-b7b76a8c4005",
    "revision": 1,
    "etag": "\"quotes-1\""
  }
}
```

Response contains 5 quotes in total.

### `GET /v1/content/reminder-templates`

```bash
curl -sS "$BASE/v1/content/reminder-templates"
```

```json
{
  "data": {
    "revision": 1,
    "items": [
      {
        "id": "reminder-morning",
        "copy": {
          "en": {
            "body": "Pick one small focus for the morning.",
            "title": "A gentle start"
          }
        },
        "scheduling": {
          "kind": "fixed",
          "windowEndHour": 10,
          "windowStartHour": 8
        }
      },
      {
        "id": "reminder-afternoon",
        "copy": {
          "en": {
            "body": "A short pause can change the rest of the afternoon.",
            "title": "Reset your attention"
          }
        },
        "scheduling": {
          "kind": "interval",
          "spacingHours": 3
        }
      }
    ]
  },
  "meta": {
    "requestId": "5db0dcef-25f0-459f-923c-37c642595533",
    "revision": 1,
    "etag": "\"reminder-templates-1\""
  }
}
```

Response contains 3 templates in total.

### `GET /v1/content/config`

```bash
curl -sS "$BASE/v1/content/config"
```

```json
{
  "data": {
    "revision": 1,
    "flags": {
      "sync.enable": true,
      "backend.enable": true,
      "content.serverDriven": true
    },
    "thresholds": {
      "syncBatchOps": 100,
      "syncBatchBytes": 524288
    },
    "killSwitches": {},
    "updatePolicy": {
      "ios": {
        "storeUrl": "https://apps.apple.com/",
        "releaseNotes": [],
        "latestVersion": "1.0.0",
        "softPromptVersion": "1.0.0",
        "minSupportedVersion": "1.0.0"
      },
      "android": {
        "storeUrl": "https://play.google.com/store/apps/details?id=com.littlebridge.nudgey",
        "releaseNotes": [],
        "latestVersion": "1.0.0",
        "softPromptVersion": "1.0.0",
        "minSupportedVersion": "1.0.0"
      }
    },
    "latestAppVersion": "1.0.0"
  },
  "meta": {
    "requestId": "96769bd3-82d1-468f-a743-046ebc8e3e77"
  }
}
```

---

## 3. Account and devices

All requests in this section need:

```bash
-H "Authorization: Bearer $TOKEN"
```

### `GET /v1/me`

```bash
curl -sS "$BASE/v1/me" -H "Authorization: Bearer $TOKEN"
```

```json
{
  "data": {
    "userId": "dc7efd29-3aab-4c1e-95fb-af1a7d121218",
    "isGuest": true,
    "emailVerified": false,
    "createdAtEpochMillis": 1793449038833
  },
  "meta": {
    "requestId": "ec2c9ded-9f66-47f5-bab1-3fe488443fa1"
  }
}
```

An email/password account returns `"isGuest": false` plus `email`.

### `GET /v1/me/preferences`

```bash
curl -sS "$BASE/v1/me/preferences" -H "Authorization: Bearer $TOKEN"
```

```json
{
  "data": {
    "preferences": {
      "defaultDurationMinutes": 25,
      "keepMeInFocus": false,
      "shortBreakMinutes": 5,
      "longBreakIntervalSessions": 2,
      "autoStartBreak": true,
      "focusSound": "FOREST",
      "showMotivationalQuotes": true,
      "ambientAnimation": true,
      "screenStayAwake": true,
      "autoStartScheduledSession": false,
      "schedule": "OFF",
      "endSessionOnAppExit": false,
      "dailyGoalSessions": 4
    },
    "rowVersion": 1
  },
  "meta": {
    "requestId": "39fe90c6-3bc5-4aab-b2c0-cb7f9088bb13",
    "etag": "\"pref-1\""
  }
}
```

Preferences are updated through `POST /v1/sync/push` with `type: "PREFERENCES_UPDATED"`.

### `POST /v1/devices`

`clientId` must be a UUID and `appVersion` must be semver. Registration is idempotent by `(user, clientId)`.

```bash
curl -sS -X POST "$BASE/v1/devices" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{
    "clientId": "f1b96ef9-2a40-470e-903a-8e0faa3c54ad",
    "platform": "android",
    "appVersion": "1.0.0",
    "locale": "en-IN",
    "timezone": "Asia/Kolkata",
    "deviceModel": "LG Wing"
  }'
```

```json
{
  "data": {
    "clientId": "f1b96ef9-2a40-470e-903a-8e0faa3c54ad",
    "firstSeenAtEpochMillis": 1793449043619,
    "lastSeenAtEpochMillis": 1793449043619
  },
  "meta": {
    "requestId": "3090b78d-235b-4dde-94f7-7bf9dde210d2"
  }
}
```

Validation example (`appVersion` is not semver):

```json
{
  "type": "https://nudgey.app/errors/e-validation",
  "title": "Invalid request",
  "status": 400,
  "code": "E-VALIDATION",
  "detail": "appVersion must be semver",
  "requestId": "29b67efb-6225-4cb2-ae1b-40b0fde760c9"
}
```

### `PATCH /v1/devices/{clientId}`

At least one of `fcmToken` or `topics` is required. Allowed topics: `announcements`, `reminders`, `missions`.

```bash
curl -sS -X PATCH "$BASE/v1/devices/f1b96ef9-2a40-470e-903a-8e0faa3c54ad" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"topics":["announcements","reminders"]}'
```

```json
{
  "data": {
    "clientId": "f1b96ef9-2a40-470e-903a-8e0faa3c54ad",
    "fcmUpdatedAtEpochMillis": 1793449045523
  },
  "meta": {
    "requestId": "e1e7c40d-a1b5-46f1-9b31-3ab31c17fd65"
  }
}
```

### `POST /v1/feedback`

Requires a registered device. `Idempotency-Key` is required; replaying the same key returns the stored `feedbackId`.

```bash
curl -sS -X POST "$BASE/v1/feedback" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: $(python3 -c 'import uuid;print(uuid.uuid4())')" \
  -H 'Content-Type: application/json' \
  -d '{
    "message": "Automated API verification",
    "category": "OTHER",
    "consentDiagnostics": false
  }'
```

```json
{
  "data": {
    "feedbackId": "b9dcd1eb-b487-4836-b8d0-ca32a19419ff"
  },
  "meta": {
    "requestId": "12f5ce62-238e-46ae-8302-e45c494144cd"
  }
}
```

`category`: `BUG`, `IDEA`, or `OTHER`.

---

## 4. Sync

### `GET /v1/sync/pull`

```bash
curl -sS "$BASE/v1/sync/pull?limit=50&cursor=0" \
  -H "Authorization: Bearer $TOKEN"
```

Empty feed:

```json
{
  "data": {
    "results": [],
    "tombstones": []
  },
  "meta": {
    "requestId": "ecd7d4aa-0f46-427c-9bb3-3d2f3835c7b7",
    "nextCursor": "0",
    "appliedLimit": 50,
    "retentionFloorEpochMillis": 1793449049633,
    "schemaVersion": 1
  }
}
```

After a focus push:

```json
{
  "data": {
    "results": [
      {
        "type": "FOCUS_SESSION",
        "seq": 1,
        "session": {
          "timezone": "Asia/Kolkata",
          "sessionId": "f4b93a4c-b6e1-4998-ba5f-cad8b562ff60",
          "durationSeconds": 1500,
          "completedEpochDay": 20757,
          "startedAtEpochMillis": 1793447542142,
          "completedAtEpochMillis": 1793449042142
        }
      }
    ],
    "tombstones": []
  },
  "meta": {
    "requestId": "5f030c48-de9c-4fc9-bc17-74c6f140c10a",
    "nextCursor": "1",
    "appliedLimit": 50,
    "retentionFloorEpochMillis": 1793449050884,
    "schemaVersion": 1
  }
}
```

Pass `meta.nextCursor` as `cursor` for the next page. Feed types include `FOCUS_SESSION`, `ACTIVITY_SESSION`, `MISSION_CLAIM_RESULT`, `PREFERENCES`, and `PROFILE`. Tombstone kinds include `focus_session` and `activity_session`.

### `POST /v1/sync/push`

Focus session payload:

```bash
NOW=$(python3 -c 'import time;print(int(time.time()*1000))')
SESSION_ID=$(python3 -c 'import uuid;print(uuid.uuid4())')
OPERATION_ID=$(python3 -c 'import uuid;print(uuid.uuid4())')

curl -sS -X POST "$BASE/v1/sync/push" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d "{
    \"operations\": [{
      \"operationId\": \"$OPERATION_ID\",
      \"type\": \"FOCUS_SESSION_COMPLETED\",
      \"schemaVersion\": 1,
      \"occurredAtEpochMillis\": $NOW,
      \"payload\": {
        \"sessionId\": \"$SESSION_ID\",
        \"startedAtEpochMillis\": $((NOW - 1500000)),
        \"completedAtEpochMillis\": $NOW,
        \"timezone\": \"Asia/Kolkata\",
        \"durationSeconds\": 1500
      }
    }]
  }"
```

Applied response:

```json
{
  "data": {
    "results": [
      {
        "operationId": "aa44a893-a4bf-4233-b209-a36d09caa858",
        "status": "applied",
        "retryable": false
      }
    ]
  },
  "meta": {
    "requestId": "b53be038-c6dc-43a3-a0dd-01e2a3e5bb10"
  }
}
```

Replaying the same `operationId` is idempotent:

```json
{
  "data": {
    "results": [
      {
        "operationId": "183278a3-7d67-4eae-8fb4-701b422104f0",
        "status": "duplicate",
        "retryable": false
      }
    ]
  },
  "meta": {
    "requestId": "2f65f78e-b432-4c18-a4de-6c76c510eb10"
  }
}
```

Operation types accepted: `FOCUS_SESSION_COMPLETED`, `ACTIVITY_SESSION_COMPLETED`, `MISSION_CLAIM`, `PREFERENCES_UPDATED`, `PROFILE_UPDATED`, `TOMBSTONE`.

For bulk sync, keep batches at ~20 operations per request. The server applies operations serially; a 55-operation batch took ~58 seconds on the free Render instance and exceeded the mobile client's 30-second request timeout.

### `GET /v1/sync/outbox-status`

```bash
curl -sS "$BASE/v1/sync/outbox-status" -H "Authorization: Bearer $TOKEN"
```

```json
{
  "data": {
    "mode": "client-side",
    "userId": "dc7efd29-3aab-4c1e-95fb-af1a7d121218",
    "note": "The outbox is local to the device; this endpoint is a dev-only diagnostic."
  },
  "meta": {
    "requestId": "65b67446-274d-4ef6-a9b3-f9ecbeefd878"
  }
}
```

---

## 5. Missions, rewards, and progress

### `POST /v1/missions/{missionId}/claim`

`Idempotency-Key` is required. A 25-minute focus session on the same local day makes `focus_25` eligible.

```bash
curl -sS -X POST "$BASE/v1/missions/focus_25/claim" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: $(python3 -c 'import uuid;print(uuid.uuid4())')" \
  -H 'Content-Type: application/json' \
  -d "{
    \"occurredAtEpochMillis\": $(python3 -c 'import time;print(int(time.time()*1000))'),
    \"timezone\": \"Asia/Kolkata\"
  }"
```

```json
{
  "data": {
    "status": "claimed",
    "xpDelta": 50,
    "balance": 50,
    "missionId": "focus_25",
    "periodKey": "2026-10-31"
  },
  "meta": {
    "requestId": "f6031096-4d81-4b3e-ac03-e8858b5c9e93"
  }
}
```

Claims are idempotent by `Idempotency-Key` (a replay returns the stored response) and limited to 10 claims/hour. The balance does not increase twice for the same mission period.

### `GET /v1/rewards/balance`

```bash
curl -sS "$BASE/v1/rewards/balance" -H "Authorization: Bearer $TOKEN"
```

```json
{
  "data": {
    "xpBalance": 50,
    "balanceVersion": 1
  },
  "meta": {
    "requestId": "5796ab3c-fd0b-4cd8-be57-cb1a29132587"
  }
}
```

### `GET /v1/progress`

```bash
curl -sS "$BASE/v1/progress?timezone=Asia/Kolkata" \
  -H "Authorization: Bearer $TOKEN"
```

```json
{
  "data": {
    "timezone": "Asia/Kolkata",
    "epochDay": 20757,
    "weeklyPeriodKey": "2026-W44",
    "focus": {
      "sessionsToday": 1,
      "minutesToday": 25,
      "streakDays": 1
    },
    "activity": {
      "completedToday": 0,
      "streakDays": 0
    },
    "weekly": {
      "sessions": 1,
      "focusMinutes": 25
    },
    "missions": [
      {
        "missionId": "focus_25",
        "periodKey": "2026-10-31",
        "current": 1,
        "target": 1,
        "completed": true
      },
      {
        "missionId": "short_break",
        "periodKey": "2026-10-31",
        "current": 0,
        "target": 1,
        "completed": false
      },
      {
        "missionId": "social_free",
        "periodKey": "2026-10-31",
        "current": 0,
        "target": 1,
        "completed": false
      },
      {
        "missionId": "weekly_sessions",
        "periodKey": "2026-W44",
        "current": 1,
        "target": 5,
        "completed": false
      },
      {
        "missionId": "weekly_streak",
        "periodKey": "2026-W44",
        "current": 1,
        "target": 3,
        "completed": false
      },
      {
        "missionId": "weekly_focus_time",
        "periodKey": "2026-W44",
        "current": 25,
        "target": 120,
        "completed": false
      },
      {
        "missionId": "seven_day_challenge",
        "periodKey": "special",
        "current": 1,
        "target": 7,
        "completed": false
      }
    ]
  },
  "meta": {
    "requestId": "e3374f7e-27ee-4982-8e06-a6a06639cb6d"
  }
}
```

---

## 6. Notifications

### `GET /v1/notifications`

```bash
curl -sS "$BASE/v1/notifications?limit=50" \
  -H "Authorization: Bearer $TOKEN"
```

```json
{
  "data": {
    "items": [
      {
        "id": "00000000-0000-4000-8000-000000000002",
        "category": "UPDATE",
        "copy": {
          "en": {
            "body": "Focus sessions, breaks, and mindful activities now sync across your devices.",
            "title": "Welcome to Nudgey"
          }
        },
        "action": {
          "type": "activity_landing"
        },
        "publishedAtEpochMillis": 1793352767022
      },
      {
        "id": "00000000-0000-4000-8000-000000000001",
        "category": "TIP",
        "copy": {
          "en": {
            "body": "Even one minute away from the screen can reset your attention.",
            "title": "A small pause is enough"
          }
        },
        "action": {
          "type": "none"
        },
        "publishedAtEpochMillis": 1793266367022
      }
    ]
  },
  "meta": {
    "requestId": "0b6afd85-75a8-43c8-8a5b-c1ebb14e8348",
    "appliedLimit": 50
  }
}
```

`action.type`: `focus`, `progress`, `activity_landing`, `activity` (with `id`), or `none`.

### `POST /v1/notifications/{id}/read`

```bash
curl -sS -X POST "$BASE/v1/notifications/00000000-0000-4000-8000-000000000002/read" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{}'
```

```json
{
  "data": {
    "readAtEpochMillis": 1793449064120
  },
  "meta": {
    "requestId": "c903ef22-adfe-4306-a188-60234d738537"
  }
}
```

Server read state is for announcements only; the app's local notification feed keeps per-device read state.

### `POST /v1/notifications/test`

Sends a test push to the caller's most recently seen device. The device must have an FCM token registered via `PATCH /v1/devices/{clientId}`.

```bash
curl -sS -X POST "$BASE/v1/notifications/test" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{}'
```

```json
{
  "data": {
    "messageId": "projects/nudgey-littlebridge/messages/0:1793456527127819%4e0d35a04e0d35a0"
  },
  "meta": {
    "requestId": "04adabc0-b9fb-4032-9328-e1e2bb5b0726"
  }
}
```

Verified end-to-end on the LG Wing: the backend returned `202` and the device received the push on the app's `sample_general` notification channel. A user with no registered FCM token gets `400 E-VALIDATION` ("register a device with an FCM token first").

---

## 7. Account lifecycle

### `POST /v1/me/export`

`Idempotency-Key` is required. Returns `202` with a durable job.

```bash
curl -sS -X POST "$BASE/v1/me/export" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: $(python3 -c 'import uuid;print(uuid.uuid4())')" \
  -H 'Content-Type: application/json' \
  -d '{}'
```

```json
{
  "data": {
    "jobId": "9b0d8bec-1b22-4de9-83db-30c0e9bf51a1"
  },
  "meta": {
    "requestId": "e390cdca-b8ab-4004-ad98-8f04b3a5f9c6"
  }
}
```

### `GET /v1/me/export/{jobId}`

```bash
curl -sS "$BASE/v1/me/export/9b0d8bec-1b22-4de9-83db-30c0e9bf51a1" \
  -H "Authorization: Bearer $TOKEN"
```

```json
{
  "data": {
    "status": "done",
    "downloadUrl": "https://nudgey.onrender.com/v1/me/export/9b0d8bec-1b22-4de9-83db-30c0e9bf51a1/download",
    "expiresAtEpochMillis": 1793539881394
  },
  "meta": {
    "requestId": "570333ff-2197-49f6-8bf5-4167d1069bb6"
  }
}
```

Status values: `queued`, `done`, `failed`, `expired`. Jobs completed within a few seconds during this verification.

### `GET /v1/me/export/{jobId}/download`

```bash
curl -sS "$BASE/v1/me/export/9b0d8bec-1b22-4de9-83db-30c0e9bf51a1/download" \
  -H "Authorization: Bearer $TOKEN"
```

Response (truncated):

```json
{
  "exportedAtEpochMillis": 1793449071220,
  "profile": {
    "userId": "dc7efd29-3aab-4c1e-95fb-af1a7d121218",
    "isGuest": true,
    "displayName": null,
    "createdAtEpochMillis": 1793449038833
  },
  "preferences": {
    "defaultDurationMinutes": 25,
    "keepMeInFocus": false,
    "shortBreakMinutes": 5,
    "longBreakIntervalSessions": 2,
    "autoStartBreak": true,
    "focusSound": "FOREST",
    "showMotivationalQuotes": true,
    "ambientAnimation": true,
    "screenStayAwake": true,
    "autoStartScheduledSession": false,
    "schedule": "OFF",
    "endSessionOnAppExit": false,
    "dailyGoalSessions": 4
  },
  "devices": [
    {
      "clientId": "f1b96ef9-2a40-470e-903a-8e0faa3c54ad",
      "platform": "android",
      "appVersion": "1.0.0",
      "locale": "en-IN",
      "timezone": "Asia/Kolkata",
      "deviceModel": "LG Wing",
      "firstSeenAtEpochMillis": 1793449043619,
      "lastSeenAtEpochMillis": 1793449045523
    }
  ],
  "focusSessions": [
    {
      "sessionId": "f4b93a4c-b6e1-4998-ba5f-cad8b562ff60",
      "startedAtEpochMillis": 1793447542142,
      "completedAtEpochMillis": 1793449042142,
      "durationSeconds": 1500,
      "completedEpochDay": 20757
    }
  ],
  "activitySessions": [ ... ],
  "progress": { ... },
  "claims": [ ... ],
  "xpLedger": [ ... ],
  "feedback": [ ... ]
}
```

Response excerpt — `...` marks omitted content. The full document contains devices, focus/activity sessions, progress, claims, ledger, and feedback.

### `DELETE /v1/me`

**Destructive.** `Idempotency-Key` is required. Deletion is rate-limited to 2/day.

```bash
curl -sS -X DELETE "$BASE/v1/me" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: $(python3 -c 'import uuid;print(uuid.uuid4())')" \
  -H 'Content-Type: application/json' \
  -d '{"reason":"automated lifecycle test"}'
```

```json
{
  "data": {
    "jobId": "a83f993c-6c47-4287-a00a-74aba3b26a38"
  },
  "meta": {
    "requestId": "9e744116-ee96-4e6b-8d4d-fc809fd182d5"
  }
}
```

While the job is in a non-`done` state, other authed routes return `403 E-ACCOUNT-DELETION-PENDING`.

### `GET /v1/me/deletion/{jobId}`

```bash
curl -sS "$BASE/v1/me/deletion/a83f993c-6c47-4287-a00a-74aba3b26a38" \
  -H "Authorization: Bearer $TOKEN"
```

```json
{
  "data": {
    "status": "done",
    "requestedAtEpochMillis": 1793449084892,
    "completedAtEpochMillis": 1793449087065
  },
  "meta": {
    "requestId": "7be29785-f8d8-4c11-8e0a-c3757edad36f"
  }
}
```

Status values: `pending`, `purging_db`, `deleting_firebase`, `done`, `failed`.

After completion, every authed route except the deletion-status route returns:

```json
{
  "type": "https://nudgey.app/errors/e-account-gone",
  "title": "Account deleted",
  "status": 410,
  "code": "E-ACCOUNT-GONE",
  "detail": "This account has been deleted.",
  "requestId": "c26ca7b7-9c89-4275-9bbb-ad53326677b0"
}
```

---

## 8. Internal jobs — restricted

### `POST /internal/jobs/run`

Requires the Render `INTERNAL_JOBS_TOKEN` secret in an `Authorization: Bearer` header. This is not available to the mobile app.

Without the token:

```bash
curl -sS -X POST "$BASE/internal/jobs/run" \
  -H 'Content-Type: application/json' -d '{}'
```

```json
{
  "type": "https://nudgey.app/errors/e-unauthenticated",
  "title": "Authentication required",
  "status": 401,
  "code": "E-UNAUTHENTICATED",
  "detail": "Internal job token required",
  "requestId": "cc7a59d1-7237-40b8-9f99-048d9a5bc59f"
}
```

With the token it resumes durable export/deletion jobs and runs maintenance. The authorized path was verified during the backend bring-up but was not re-run in this pass because the secret is not stored in the repository.

---

## 9. Common error envelope

Errors use RFC 7807-style problem details:

```json
{
  "type": "https://nudgey.app/errors/<code>",
  "title": "Human-readable title",
  "status": 400,
  "code": "E-VALIDATION",
  "detail": "Specific message",
  "requestId": "<uuid>"
}
```

| HTTP | Code | Meaning |
|---|---|---|
| 400 | `E-VALIDATION` | Validation failed |
| 401 | `E-UNAUTHENTICATED` | Missing Bearer token |
| 401 | `E-INVALID-TOKEN` | Invalid/expired/revoked token |
| 403 | `E-FORBIDDEN` | Route not allowed (for example, test push outside dev) |
| 403 | `E-ACCOUNT-DELETION-PENDING` | Deletion job is still running |
| 404 | `E-NOT-FOUND` | Resource not owned by the caller or missing |
| 410 | `E-ACCOUNT-GONE` | Account permanently deleted |
| 429 | `E-RATE-LIMITED` | Class-based rate limit; honor `Retry-After` |
| 503 | `E-SERVER-UNAVAILABLE` | Database/auth/FCM dependency unavailable |

Rate limit responses include `X-RateLimit-Limit`, `X-RateLimit-Remaining`, and `X-RateLimit-Reset`.

---

## 10. Non-working APIs

No v1 API is currently non-functional.

`POST /v1/notifications/test` was unblocked by configuring `FIREBASE_SERVICE_ACCOUNT_JSON` on Render with the `nudgey-littlebridge` service-account key. `POST /internal/jobs/run` is working but restricted; it is not a mobile API.

---

## 11. Using the Postman collection

1. Import `nudgey.postman_collection.json` and `nudgey.postman_environment.json`.
2. Select the **Nudgey API v1 (local)** environment.
3. Set `firebaseWebApiKey` to the Firebase Web API key for `nudgey-littlebridge`.
4. Run **01 · Auth → Firebase anonymous sign-in**. The test script stores `idToken`.
5. Run **02 · Account & devices → Register device**. The test script stores `clientId`.
6. Run the sync, mission, notification, export, and deletion requests in order.

Notes:

- `POST /v1/sync/push` and `POST /v1/missions/.../claim` use millisecond timestamps generated in pre-request scripts.
- `GET /v1/sync/pull` stores `meta.nextCursor` in the `cursor` variable.
- `POST /v1/me/export` stores `exportJobId`; `DELETE /v1/me` stores `deletionJobId`.
- `DELETE /v1/me` is destructive. Use a disposable Firebase user.
- The collection is configured for the live `https://nudgey.onrender.com` backend. The free Render instance may cold-start for up to ~60 seconds after idle.

---

## 12. Android client integration status

The live API is now wired into the Android app as follows:

| Capability | Status | Details |
|---|---|---|
| Firebase anonymous + email auth | ✅ | Auth is restored at Application startup; guest sign-in is the first-launch path |
| Google sign-in | ✅ | Credential Manager → Firebase Google credential; verified on device |
| Device registration | ✅ | UUID client id + semver app version |
| FCM token registration | ✅ | `PATCH /v1/devices/{clientId}` with token and topics during sync |
| FCM receive | ✅ | `FirebaseMessagingService` handles token rotation, foreground and data messages |
| FCM delivery | ✅ | Direct-token and `announcements` topic messages verified via Firebase MCP |
| Push topic subscription | ✅ | `announcements`, `reminders`, `missions` |
| Foreground/background sync | ✅ | In-process coordinator + 15-minute WorkManager worker |
| Outbox persistence | ✅ | Survives process death; retries idempotently |
| Remote preferences | ✅ | Applied on pull unless a local preference change is pending |
| Feature kill switches | ✅ | `sync.enable` and `backend.enable` from `/v1/content/config` |
| Account-gone handling | ✅ | `410 E-ACCOUNT-GONE` clears local data, outbox and session |
| Server + device export | ✅ | Settings export composes both JSON documents |
| Account deletion UI | ✅ | Settings → Data & privacy → Delete account, with confirmation |
| Logout | ✅ | Settings → Account → Log out, confirmation, best-effort final sync, persisted signed-out state |
| Guest upgrade | ✅ | Settings → Sign in; new accounts link the anonymous UID and keep guest progress; existing accounts show a guest progress summary, then let the user bring guest progress or keep only account progress |
| Profile & avatar | ✅ | Firebase name/email; Google photo; custom on-device avatar from the photo picker; in-app name edit synced through `PROFILE_UPDATED` |
| Backend FCM test route | ✅ | `POST /v1/notifications/test` returns 202 and delivers a push using `FIREBASE_SERVICE_ACCOUNT_JSON` |
