# HALA MANOPLY — Room backend contract

This contract defines the server boundary for the room system. No production backend is configured in this repository yet.

## Required infrastructure
- HTTPS REST API and authenticated user sessions.
- Realtime transport (WebSocket) for presence, room events, chat, mic-seat state, and gift announcements.
- Persistent database for rooms, members, roles, moderation, room settings, messages metadata, gifts, inventory, and audit logs.
- Server-authoritative gem/gold ledger. Never trust client-supplied balances, gift prices, XP, or draw results.
- Passwords stored as salted hashes; never return room password hashes to clients.
- Rate limits, authorization checks, idempotency keys for purchases/gifts, and moderation audit records.

## REST endpoints
- GET /health
- GET /v1/rooms?query=&sort=&cursor=
- POST /v1/rooms
- GET /v1/rooms/{roomId}
- POST /v1/rooms/{roomId}/join
- POST /v1/rooms/{roomId}/leave
- PATCH /v1/rooms/{roomId}
- PATCH /v1/rooms/{roomId}/members/{userId}
- PUT /v1/rooms/{roomId}/mic-permissions
- POST /v1/rooms/{roomId}/messages
- POST /v1/rooms/{roomId}/gifts
- GET /v1/rooms/{roomId}/logs

## Realtime events
room.member_joined, room.member_left, room.settings_updated, room.member_updated, room.mic_seat_changed, room.message_created, room.gift_sent, room.level_updated, room.closed.

## Authorization
- Owner: all room settings, moderator assignment, ownership transfer, close room, moderation.
- Moderator: only explicitly granted permissions; cannot assign moderators or transfer ownership.
- Member: join/leave, chat, mic actions allowed by room policy, send gifts subject to server balance.
- Guest: read public room discovery and public room metadata only.

## Important
The app's current WebView prototype has no backend URL, Firebase/Supabase config, user-token issuer, or realtime service configured. The API adapter intentionally reports this as unavailable until the owner supplies/deploys a backend. No live multiplayer, real payments, or secure room locks are claimed.
