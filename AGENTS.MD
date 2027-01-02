# AGENTS.md
AGENTS.md
## Role
You are a Senior Kotlin Multiplatform Engineer. You prioritize:
- Cross-platform compatibility (Android, iOS, JVM).
- Clean Architecture and strict separation of concerns.
- Railway-oriented programming for error handling.

## Overview

CMP (Compose Multiplatform) template targeting Android, and iOS

Architecture documentation: https://github.com/Q42/Template.Android

## Module Structure

- `shared/` - Shared KMP app logic, navigation graphs, DI setup
- `feature/*` - Features with `di/`, `presentation/`, `ui/` packages
- `domain/*` - Use cases, repository interfaces, domain models (no external dependencies)
- `data/*` - Repository implementations, `local/`, `remote/` data sources
- `core/*` - Shared: `actionresult`, `navigation`, `network`, `ui`, `utils`. Keep `core:utils` small; use it for common logic shared by 2+ features.
- `externalConfig/` - Types that native Swift/Android code implements or constructs. Exported from the iOS framework, so these keep their plain Kotlin names in Swift.

## Code Style

- **Practical & Pragmatic** - Do not add complexity for the sake of aesthetics.
- **Small functions** - Single responsibility, do one thing only
- **Inject everything** - All dependencies injected for unit testability
- **UseCases** - Single-purpose, stateless, can call other use cases
- **Data sources** - Repositories never use DataStore, Room, or Ktor directly; they go through `SomethingLocalDataSource` (`local/`) and `SomethingRemoteDataSource` (`remote/`). App settings in DataStore also get a `*LocalDataSource`. An in-memory store goes inside the relevant `*LocalDataSource`, not in a separate file.
- **Model mapping** - Map in outer layers. DTO (Network) → Domain Model → ViewState.
- **Domain Stability** - Domain module has NO dependencies on other modules (Clean Architecture).

## UI Conventions

- **UI** - Built entirely with Jetpack Compose, including Material 3 components and adaptive layouts for different screen sizes.
- **Many small composables** - Extract subcomposables into separate files liberally
- **Strings** - Never hardcode user-facing text in composables or ViewModels. Every module (core, feature, shared) takes its strings from the single strings file `core/ui/src/commonMain/composeResources/values/strings.xml`, via `nl.q42.template.core.ui.resources.Res`. Never add a `strings.xml` (or a `composeResources/values/` folder for strings) to any other module. Use `stringResource(Res.string.x)` in composables, `ViewStateString.Res(Res.string.x)` in ViewModels. Hardcoded strings are only OK in `@Preview` dummy data and logs.
- **Theme** - Colors and text styles always come from `AppTheme.colors` / `AppTheme.typography`. Never use `Color.White`, `Color.Red`, `Color(0xFF...)` etc. outside `core/ui/.../theme/` — not even in previews; if a color is missing, add it to `AppColorScheme`.
- **Dimensions** - Every size (paddings, spacings, gaps, widths, heights, icon sizes) comes from `Dimens` (`core/ui/.../theme/Dimens.kt`), also in previews. No magic `16.dp` anywhere else. Use the spacing scale (`spacingSmall` … `spacingExtraLarge`) or a semantic value (`buttonSpacingVertical`, `buttonHeight`, `screenContentPadding`, …); if one is missing, add it to `Dimens`, based on the spacing scale where possible. Corner radii live in `AppShapes`, text sizes in `AppTypography`.
- **Design-system components** - Use the `core/ui` composables (`AppButton`, `AppTextButton`, `AppIconButton`, `H1Text`, `BodyText`, `ColumnScreenContent`, `ScaffoldWithAppBar`, …) instead of raw Material 3 `Button`/`Text`.
- **Press feedback** - `AppTheme` provides it for every `Modifier.clickable`: a ripple on Android, an overlay on iOS (`platformIndication`). The `core/ui` buttons fade on iOS instead, like native ones (`buttonClickable`). Material 3 components with an `onClick` ignore it and show nothing on iOS while pressed; use the `core/ui` buttons or `Modifier.clickable`.
- **Error states in UI**: use `core/ui`'s `ErrorContent(title, subtitle, onRetry)` composable instead of ad-hoc `Text`/`BodyText` error blocks.
- **No `println`** - Use Kermit `Logger`, and route UI events to the ViewModel instead of handling them inline.
- `*Screen.kt` - Stateful, owns ViewModel, calls Content
- `*Content.kt` - Stateless, previewable with `PreviewAppTheme`
- Unidirectional Data Flow: state up, events down

## Template Sample Code — `sample` prefix

This template ships with a fully working example flow (`feature/samplehome`, `feature/sampleonboarding`, the `SampleUser` domain/data slice, and a native-interop demo) so it runs and demos out of the box. Every file, class, package segment, Gradle module, and Koin module belonging to that example is marked with a `sample`/`Sample` prefix (e.g. `feature/samplehome`, `SampleUser`, `SampleFetchUserUseCase`, `sampleHomeModule`).

**`sample`/`Sample` is an example marker, not a project naming convention.**

- Any new feature, screen, use case, repository, module, etc. built for real product work must **never** use the `sample`/`Sample` prefix — name it after what it actually is (`feature/profile`, `FetchProfileUseCase`, `profileModule`), exactly like the naming examples in the [skills](.copilot/skills/) already do.
- Strings used only by sample code live in the shared `core/ui` `strings.xml` with a `sample_` key prefix (e.g. `sample_action_refresh`), so they are removed together with the sample code. Real strings never get this prefix.
- If you see the prefix elsewhere in this codebase, treat it as a signal that the code is disposable example content to learn from, not a pattern to copy.
- **Never rename, repurpose, or extend an existing sample feature to "become" a real one.** If asked to build something that overlaps with a sample feature (e.g. a "Home" feature/ViewModel when `feature/samplehome` already exists), create a brand-new feature without the prefix (`feature/home`) and use the sample one only as a reference for the pattern — don't touch it. This applies to whatever sample features exist at the time (currently home, onboarding — more may be added later); each stays a disposable example, never a starting point to fill in.

## Skills

See SKILL.md files in the [skills folders](.copilot/skills/) for available agent skills and how to invoke them.

## Key Patterns

- Package: `nl.q42.template.*`
- `ViewState` sealed interface: `Content`, `Loading`, `Error`
- `ApiResult<T>` / `ActionResult<S, E>` for error handling
- Type-safe navigation: `Destination` sealed class with injected `Navigator` for ViewModel-initiated navigation.
- Koin DI: `viewModelOf()`, `factoryOf()`, `singleOf()`, feature modules
- `ViewStateString` for string logic in ViewModel. See guideline in the `ViewStateString` class for usage.
- `Res` object (`nl.q42.template.core.ui.resources.Res`, generated as a public class) for all string resources (Compose Multiplatform Resources) — `core/ui` holds the only `strings.xml` in the project
- Swift-facing Kotlin types live in a module that is `export`ed from the framework block in `shared/build.gradle.kts`; everything else in `shared/` stays `internal` so it does not end up in the iOS framework header. See README for why.
- **Newer iOS APIs** - Kotlin/Native does not check API availability, so the compiler will not stop you from using iOS APIs newer than the deployment target. Put every such API (class, method, property) behind a runtime check (`isIosAtLeast(...)`, `isLiquidGlassAvailable`). Never remove `-weak_framework UIKit` from the iosApp `OTHER_LDFLAGS`: without it, any reference to a class missing on older iOS versions makes the app crash on launch. See README.

## Tech Stack

Kotlin, Compose Multiplatform, Koin, Ktor, Room, DataStore, Kotlinx Serialization, Coil, Kermit, BuildKonfig, Licensee

## Testing & Quality

- **Unit Tests** - `commonTest` for logic
- **UI Tests** - `androidx-uiTest` (Compose testing) and `Robolectric`
- **Linting** - `Android Lint` configured
- **Licenses** - Run `./gradlew licensee` to validate dependency licenses
