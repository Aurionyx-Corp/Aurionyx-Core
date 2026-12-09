# Security boundaries

## Media handoff

- Only explicit intents targeted at `com.aurionyx.laplayer` are generated.
- Only provider-issued `content://` URIs are accepted.
- The helper adds read permission only; it does not grant write or persistable access.
- Receiving code checks the action, URI scheme, provider MIME type, readability, title length, and non-negative position.
- A sender helper does not replace validation in LAPlayer's actual Activity receiver.

## Playback control

Core v0.1 does not expose legacy exported service start-command actions. LDock should use a connected MediaSession for transport controls. If no session is connected, it should preserve the last confirmed state and show an unavailable/reconnect path rather than pretending a command succeeded.

## Broadcasts

Exported broadcasts and caller-controlled `source` extras are not authentication. They must not authorize actions, mutate trusted playback state, or decide whether an automatic resume is permitted.

## URI providers

Each app owns its own FileProvider authority. Core must never construct another app's provider URI or assume URI grants persist.

## Release readiness

A successful compile is not proof of runtime compatibility. Before publishing:
1. Run unit and Android instrumentation tests.
2. Verify consumer apps can resolve the same pinned Core version.
3. Test real URI handoff and MediaSession behavior on supported devices.
4. Review exported components, package visibility, and permission behavior.
5. Keep release signing keys outside source control and chat.
