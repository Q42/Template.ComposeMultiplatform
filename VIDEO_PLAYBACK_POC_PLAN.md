# CMP Video Playback POC Plan (Rijksmuseum Family Game)

## Goal
Build a simple, comparable POC in this template app to evaluate **Nucleus** and **mediaMP** for Compose Multiplatform video playback before choosing one library for the museum app migration.

The POC must demonstrate:
- iOS + modern Android playback behavior
- Android 9 (slow museum devices) viability
- Streaming and local-file playback flows
- API ergonomics and UI customization potential

## Scope and principles
- Keep architecture intentionally simple for evaluation.
- No extra build flavors in this template.
- Two separate screens, one per library, accessible from the home/start screen.
- Hardcoded sample stream URLs for quick validation.
- Local playback path can be entered/pasted manually for Android test runs.
- The Android local path defaults to `Documents/pip_loop.mp4` inside the app's external files directory. Copy the file there on each test device; it is not bundled with the app and is removed when the app is uninstalled.

## Test media (streaming)
- `https://rijksaccapps.blob.core.windows.net/apps/familygame/v1/media/pip/en_1_intro.mp4`
- `https://rijksaccapps.blob.core.windows.net/apps/familygame/v1/media/pip/en_2_tussenmoment.mp4`

## Step-by-step execution

### Step 1 — Navigation skeleton (empty screens)
**Deliverable**
- Add 2 new destinations and empty screens:
  - `NucleusVideoPocScreen`
  - `MediaMpVideoPocScreen`
- Add 2 entry buttons on home screen.

**Acceptance**
- App launches and both screens open from start screen.

---

### Step 2 — Add dependencies and keep build green
**Deliverable**
- Add Nucleus + mediaMP dependencies via version catalog (`libs.versions.toml`) and module Gradle files.
- Add any required platform-specific dependencies/config for Android/iOS builds.

**Acceptance**
- Project compiles after dependency integration (no playback yet).

---

### Step 3 — Implement player screen A (Nucleus)
**Deliverable**
- On `NucleusVideoPocScreen`, add:
  - Source selector: **Streaming** / **Local file**
  - Streaming video picker (URL 1 / URL 2)
  - Local path input (Android-oriented for museum device testing)
  - Playback controls: pause/resume/restart
  - Toggle: show/hide seek bar
- Ensure playback pauses when app backgrounds (home button / app goes inactive).

**Acceptance**
- Streaming works.
- Local file playback path works on Android.
- Lifecycle pause behavior works.

---

### Step 4 — Implement player screen B (mediaMP)
**Deliverable**
- Mirror Step 3 functionality on `MediaMpVideoPocScreen` with the same UX controls to keep comparison fair.

**Acceptance**
- Same behavior matrix as Step 3, using mediaMP.

---

### Step 5 — Playlist feasibility check (both libraries)
**Deliverable**
- Validate whether each library supports queueing/auto-play next video.
- Implement minimal proof (if supported) with the two provided URLs.
- If direct support is absent, document workaround complexity.

**Acceptance**
- Clear yes/no per library + implementation effort notes.

---

### Step 6 — Short technical evaluation
**Deliverable**
- Concise comparison based on:
  - Playback reliability/performance expectations across platforms (incl. Android 9 risk view)
  - Streaming + local integration simplicity
  - API clarity and dev ergonomics
  - UI customization flexibility
  - Playlist support maturity
- Recommendation of preferred library for your use case.

## Comparison checklist (used during implementation)
| Criterion | Nucleus | mediaMP |
|---|---|---|
| Android playback (phone) | ☑ | ☑ |
| Android 9 museum device (initial functional check) | ☑ | ☑ |
| iOS simulator streaming | ☑ | ☑ |
| Streaming integration (Android and iOS simulator) | ☑ | ☑ |
| Local file integration (Android) | ☑ | ☑ |
| Pause on background | ☐ | ☐ |
| Pause/Resume/Restart controls | ☐ | ☐ |
| Hide/show seek bar | ☐ | ☐ |
| Playlist/queue support | ☐ | ☐ |
| API clarity | ☐ | ☐ |
| UI customization headroom | ☐ | ☐ |

## Assumptions
- Template architecture should remain recognizable, but POC code can stay lightweight and direct.
- Local playback in this POC is validated through local path usage on Android; no extra offline content pipeline is built here.
- Final library choice will happen after this POC’s functional + API evaluation.

## Out of scope (for this POC)
- Production-grade abstraction over media engines.
- Advanced buffering/telemetry/analytics.
- DRM/protected streams.
- Full design-system polish.
