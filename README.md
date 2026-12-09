# Aurionyx-Core

**The shared Android foundation developed by Aurionyx Corporation for its app ecosystem.**

Aurionyx-Core is a small, local-first Android library for stable app identities, versioned inter-app contracts, safe media handoff, and capability discovery.

## v0.1 status

Early implementation scaffold. The API is provisional until consumer integration and device tests pass.

### Included
- Canonical package IDs and the existing LAPlayer `ACTION_PLAY_AT` contract.
- A validated media handoff parser and least-privilege intent builder.
- Basic package/action capability discovery.
- Unit tests for contract constants and validation rules.

### Not included
No accounts, cloud sync, shared database, Firebase, background service, UI framework, or silent app installation.

## Module

- `:core-contract` — Android/Kotlin contract helpers (minSdk 24).

## Build

With JDK 17 and Android SDK installed:

```bash
gradle :core-contract:testDebugUnitTest
gradle :core-contract:assembleDebug
gradle :core-contract:publishReleasePublicationToMavenLocal
```

## Candidate distribution: JitPack

The intended first distribution route is JitPack, so the public library can be consumed without paid infrastructure or publishing credentials. This is **not released yet**: the first version must be tagged and successfully built by JitPack before any app uses it.

For consumers, add JitPack to `dependencyResolutionManagement.repositories` in the root `settings.gradle.kts`:

```kotlin
maven {
    url = uri("https://jitpack.io")
    content {
        includeGroup("com.github.Aurionyx-Corp.Aurionyx-Core")
    }
}
```

Then add this pinned dependency to the Android app module:

```kotlin
implementation("com.github.Aurionyx-Corp.Aurionyx-Core:core-contract:0.1.0")
```

The dependency coordinate is a candidate until the matching `0.1.0` Git tag is built and resolved successfully on JitPack. Do not use a moving branch snapshot in production apps.

## Compatibility and security

- App package IDs are stable identities and must not change casually.
- Cross-app commands are explicit and package-targeted.
- Media handoff accepts readable audio `content://` URIs only.
- URI access is read-only and temporary.
- Broadcast extras are never treated as sender authentication.
- MediaSession transport controls remain the preferred playback-control path; legacy exported service commands are not part of this public API.

## Release policy

Do not add Core to production apps as a remote dependency until CI passes, the pinned JitPack artifact is verified, and at least two consumer builds succeed.

See [CHANGELOG.md](CHANGELOG.md) and [docs/SECURITY.md](docs/SECURITY.md).

---

**Maintained by Aurionyx Corporation.**
