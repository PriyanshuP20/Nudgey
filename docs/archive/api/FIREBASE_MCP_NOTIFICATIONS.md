> **ARCHIVED 2026-11-17.** This was a one-off Firebase MCP verification against an older device and
> dev environment. Current API status: [`../../api/CURRENT_API_STATUS.md`](../../api/CURRENT_API_STATUS.md).

# Firebase Test Notifications via MCP

Firebase Cloud Messaging can be exercised without the backend service account by
using the Firebase MCP `messaging_send_message` tool. This is a **testing path**;
the production backend still uses `FIREBASE_SERVICE_ACCOUNT_JSON`.

## Prerequisites

- The app is installed and has completed at least one sync.
- The app has registered its FCM token through `PATCH /v1/devices/{clientId}`.
- Notifications permission is granted:
  ```bash
  adb shell pm grant com.littlebridge.nudgey android.permission.POST_NOTIFICATIONS
  adb shell cmd appops set com.littlebridge.nudgey POST_NOTIFICATION allow
  ```

The current token is stored in the app's local `sync_state` table under the
`fcm_token` key.

## Send to a specific device

Use the MCP tool with `registration_token`:

```json
{
  "registration_token": "<device FCM token>",
  "title": "Nudgey test notification",
  "body": "Notifications are working via Firebase MCP."
}
```

## Send to a topic

The app subscribes to `announcements`, `reminders`, and `missions` during sync.
Use the MCP tool with `topic`:

```json
{
  "topic": "announcements",
  "title": "Nudgey topic test",
  "body": "Topic delivery to announcements is working."
}
```

## Verified results — 2026-10-31

Both paths were verified on the LG Wing (`192.168.1.16:5555`):

- Direct token message: notification posted with title
  `Nudgey test notification`.
- Topic message (`announcements`): notification posted with title
  `Nudgey topic test`.
- After adding the default channel metadata, the notification used the app's
  `sample_general` channel instead of FCM's fallback channel.

## Backend test route

`POST /v1/notifications/test` is also working now: `FIREBASE_SERVICE_ACCOUNT_JSON`
is configured on Render with the `nudgey-littlebridge` service-account key.
The route returns `202` with a `messageId` and delivers the push to the caller's
most recently seen device. The MCP path remains useful for sending one-off test
messages without going through the backend.
