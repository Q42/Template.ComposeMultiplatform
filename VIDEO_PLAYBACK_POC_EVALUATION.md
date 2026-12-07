# CMP Video Playback POC — Evaluation (Nucleus vs mediaMP)

## What was implemented
- Two new screens from the home screen:
  - **Nucleus video playback POC**
  - **mediaMP video playback POC**
- Both screens support:
  - Stream/local source toggle
  - Play / pause / restart
  - Seek bar show/hide
  - Auto-pause on app background (`OnLifecycleStop`)
  - Optional autoplay-next behavior with the two provided sample videos

## Playlist / queue support check

| Library | Result | Notes |
|---|---|---|
| Nucleus (`nucleus.media-player`) | Event-driven POC | Uses `onPlaybackEnded` and `openUri(nextUrl)`. End-to-end playlist behavior still needs device testing. |
| mediaMP (`mediamp-all`) | Event-driven POC | Uses `PlaybackEvent.MediaEnded` and `playUri(nextUrl)`. End-to-end playlist behavior still needs device testing. |

## API comparison (short)

### Nucleus
- **Pros:** concise Compose usage (`rememberVideoPlayerState` + `VideoPlayerSurface`), easy streaming/local loading.
- **Notes:** this POC currently uses `onPlaybackEnded` + `openUri(next)` for playlists.

### mediaMP
- **Pros:** clear, explicit state model (`PlayerState`) and event model (`PlaybackEvent`), predictable behavior.
- **Pros:** straightforward streaming/local usage with `playUri`, plus explicit lifecycle and seeking control.
- **Notes:** playlist behavior is manual (event-driven) in this POC.

## Validation and recommendation

Both screens streamed on an Android 11 emulator with Nucleus 3.0.4 and mediaMP 0.5.3. Nucleus requires Compose 1.13 and Android compile SDK 37.1 or later; the POC uses 37.2, not SDK 38.

Android 9, iOS playback, local files, background pause, and playlist transitions still need device testing. A library recommendation would be premature until those checks are complete.
