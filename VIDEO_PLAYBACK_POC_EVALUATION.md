# CMP Video Playback POC — Evaluation (Nucleus vs mediaMP)

## Outcome
The PoC is confirmed working for both libraries (Nucleus and mediaMP) with the same functional scope:
- streaming/local source selection
- play/pause/restart
- seek bar + manual seeking
- pause on app background (`OnLifecycleStop`)
- autoplay-next behavior over the two sample streams

## API evaluation (deeper comparison)

| Area | Nucleus (`dev.nucleusframework:nucleus.media-player:3.0.4`) | mediaMP (`org.openani.mediamp:mediamp-all:0.5.3`) |
|---|---|---|
| Compose integration | Very compact: `rememberVideoPlayerState()` + `VideoPlayerSurface(playerState=...)`. | Also simple: `rememberMediampPlayer()` + `MediampPlayerSurface(mediampPlayer=...)`. |
| Source loading | `openUri(uri)` and `openUri(uri, initializeplayerState = InitialPlayerState.PLAY)`. | `playUri(uri)` and `playUri(uri, playWhenReady = ..., startPositionMillis = ...)`. |
| Play/pause API | Imperative methods (`play()`, `pause()`, `restart()`) and `isPlaying`. | State-driven toggle (`togglePlayWhenReady()`), explicit `pause()`, and re-open with `playUri(...)` for restart. |
| State model for UI | Convenience fields directly on player state (`sliderPos`, `positionText`, `durationText`). Fast to wire, low ceremony. | Reactive flows (`state`, `currentPositionMillis`, `mediaProperties`) collected in Compose. More explicit and extensible. |
| Seek API | Two-phase slider API: `seekStart(value)` + `seekFinished()`. | Explicit seek by time: `seekTo(positionMillis)`; caller owns slider/time conversion. |
| Event model | Callback property (`onPlaybackEnded`) set/unset. | Event stream (`events`) with typed events (`PlaybackEvent.MediaEnded`) and coroutine collection. |
| Playlist/queue behavior | Manual chaining via `onPlaybackEnded { openUri(next) }`; straightforward for small queues. | Manual chaining via event collection + `playUri(next)`; integrates naturally with flow/event architecture. |
| Lifecycle integration | Works with `OnLifecycleStop { pause() }`. | Works with `OnLifecycleStop { pause() }`. |
| API ergonomics in this codebase | Lowest code volume for basic playback UI. | More code, but clearer ownership of playback state/events and easier to reason about in ViewModel-style flows. |
| Fit for custom UX evolution | Great for quick screen-level playback. | Better for richer behavior (analytics hooks, queue logic, explicit state transitions) due to flow/event-first API. |

## Practical observations from the PoC code
- **Nucleus strengths:** faster “first playable” path and built-in convenience state for scrub/time labels.
- **Nucleus tradeoff:** callback-based end-of-media handling is simple, but less composable than a typed event stream when behavior grows.
- **mediaMP strengths:** explicit state/event/time API maps well to unidirectional data flow and larger playback logic.
- **mediaMP tradeoff:** slightly more plumbing in Compose (collect flows + seek math) for equivalent baseline UI.

## Recommendation
Both are viable. If the target app expects richer playback behavior (queue rules, instrumentation, explicit state-driven UI), **mediaMP is the stronger API fit**. If the priority is fastest implementation with minimal boilerplate for straightforward playback screens, **Nucleus remains an excellent choice**.

## Compatibility note
Nucleus 3.0.4 requires Compose 1.13 and Android compile SDK 37.1+; this project uses Compose 1.13.0 and compile SDK 37.2, which is compatible.
