# OneMoreRep

Strength training diary for Android — log sets with weight and reps, rest with a timer, review past workouts and see progress per exercise. Works offline.

Kotlin · Jetpack Compose · Room · Retrofit · Hilt · WorkManager. Exercise catalog from the [wger](https://wger.de) REST API.

Authors: Krasnov Ilhan, Eraliev Shergazy — Android Development course, demo 14 December 2026.

## Screenshots

Real screenshots from the app (Android emulator, Pixel 10 Pro XL, API 37).

| Workouts | Workout details | Set form + rest timer |
|---|---|---|
| <img src="docs/screenshots/workouts.png" width="240" alt="Workout history with an active workout"> | <img src="docs/screenshots/workout-detail.png" width="240" alt="Sets of a workout grouped by exercise"> | <img src="docs/screenshots/set-form.png" width="240" alt="Set form with the rest timer running"> |

| Exercise catalog | Exercise details + progress chart | Settings (dark theme) |
|---|---|---|
| <img src="docs/screenshots/exercises.png" width="240" alt="Exercise catalog from the wger API"> | <img src="docs/screenshots/exercise-detail.png" width="240" alt="Exercise details with a progress chart"> | <img src="docs/screenshots/settings-dark.png" width="240" alt="Settings screen in dark theme"> |

## Features

- **Workouts tab:** history (newest first), "Start workout" / "Continue workout". Only one workout can be in progress.
- **Workout details:** sets grouped by exercise; tap a set to edit it, the bin icon deletes it. "Add exercise" opens a searchable picker; "Finish workout" closes the workout (saved sets stay editable).
- **Set form:** weight (kg) and reps with validation, prefilled with the previous set of the exercise; rest timer (1:00 / 1:30 / 2:00) that survives screen rotation.
- **Exercises tab:** catalog downloaded from wger and cached in Room, images with placeholder and error image, loading / error + retry / empty states.
- **Exercise details:** image and its author, muscles, expandable description (animated), progress chart (max weight per workout) with a text summary that TalkBack reads.
- **Settings tab:** theme (system / light / dark) saved in DataStore; daily workout reminder (WorkManager + notification, asks for the Android 13+ permission) and a "test reminder in 10 s" button.

## Architecture

```
Screen (Compose) → ViewModel (StateFlow<UiState>) → Repository → Room | Retrofit | DataStore
```

- **Room is the single source of truth.** Screens only read Room `Flow`s; the API only writes (upserts) into Room. So the app works offline after the first catalog download, and lists update by themselves after a set is saved.
- One ViewModel and one `UiState` per screen. A `XxxRoute` composable collects the state, a stateless `XxxScreen(state, callbacks)` draws it (previewable and UI-testable).
- Repositories are interfaces with one `Impl`, bound with Hilt, so tests can use fakes.

| Package | Content |
|---|---|
| `core/theme` | Material 3 light and dark color schemes |
| `core/navigation` | NavHost, 3 bottom tabs with their own back stacks |
| `core/notifications` | WorkManager worker, scheduler, notification channel and permission check |
| `data/local` | Room entities and DAOs (`exercises`, `workouts`, `workout_sets`) |
| `data/remote` | Retrofit `WgerApi`, DTOs, DTO → entity mapper |
| `data/repository` | `ExerciseRepository`, `WorkoutRepository`, `SettingsRepository` (DataStore) |
| `di` | Hilt modules: database, network, DataStore, repositories |
| `features/*` | Screens and ViewModels: workouts, exercises, settings |

## Course requirements

| Requirement | Where |
|---|---|
| List, detail, form | Workout list → workout details → set form (`features/workouts`) |
| Lazy lists | `LazyColumn` in workouts, workout details, exercises, picker |
| Material 3 themes | `core/theme`, light/dark chosen in Settings |
| Animation | Expandable description with `animateContentSize` (`ExerciseDetailScreen`) |
| Accessibility | Content descriptions, headings, click labels, spoken error messages, chart summary text |
| Lifecycle | Set form input and rest timer live in the ViewModel and survive rotation |
| State management | ViewModel + `StateFlow`, `collectAsStateWithLifecycle` |
| Navigation | 3 tabs with saved back stacks, details opened by ID |
| Async UI | Catalog: loading / data / empty / error + retry |
| REST API & images | Retrofit + kotlinx.serialization (wger), Coil with placeholder and error image |
| Repository & DI | Repositories injected with Hilt |
| Local data | Room (3 tables, `Flow` queries), theme and reminder in DataStore |
| Background task | Daily reminder with WorkManager, `POST_NOTIFICATIONS` on Android 13+ |

## Tests

- **Unit tests** (`app/src/test`, 39 tests): set validation, rest timer math, max weight per workout and chart summary, reminder delay, HTML → text, repositories with fake DAOs/API (saving sets, cache kept when the API fails), catalog ViewModel (error + retry).
- **UI tests** (`app/src/androidTest`, 9 tests): catalog states + retry, set form validation error, saved set shown in workout details, finished workout hides "Add".
- **End-to-end test** (`WorkoutEndToEndTest`): the whole app with Hilt, an in-memory database and a fake API — download the catalog, start a workout, pick an exercise, save a set, see it in the workout, finish the workout.

```bash
./gradlew testDebugUnitTest          # unit tests
./gradlew connectedDebugAndroidTest  # UI + e2e tests (needs an emulator or phone)
```

Note: `connectedDebugAndroidTest` reinstalls the app, so the app's data on that device is deleted.

## Build and run

Requirements: Android Studio with JDK 17+, Android SDK 37.1 (compileSdk), a device or emulator with Android 8.0+ (minSdk 26).

```bash
./gradlew assembleDebug   # build the APK
./gradlew installDebug    # install on a connected phone/emulator
./gradlew lint            # Android lint
```

On Windows outside Android Studio, set `JAVA_HOME` to Android Studio's JDK first, e.g. `export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"` in Git Bash.

Exercise data and images come from [wger](https://wger.de) under their open licenses; the image author is shown in the app.
