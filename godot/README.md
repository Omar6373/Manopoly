# Hala Manoply — Godot 4

Developed by **ASHURIAN STUDIO**.

This directory contains the Godot 4 Android project foundation.

## Current foundation
- Godot 4 project configuration.
- Arabic RTL entry screen.
- Login and registration entry points (authentication integration pending).
- Continue as Guest flow.
- Persistent local guest session using Godot ConfigFile.
- Stable guest player ID stored on the device.
- Guest logout and session restoration.

## Guest account behavior
Guest mode currently creates a device-local guest identity. It is not yet a cloud account and does not synchronize progress between devices. Account linking and backend authentication must be implemented before production release.

## Open in Godot
Open `godot/project.godot` with Godot 4.x.

## Next implementation stages
1. Integrate the official HM logo asset into the Godot project.
2. Implement the home screen and navigation.
3. Connect authentication and guest-account upgrade to the backend.
4. Implement social rooms, profiles, store, progression, memberships, and games.
5. Configure Android export and run device tests.
