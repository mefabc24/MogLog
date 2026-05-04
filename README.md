# MogLog

MogLog is a Kotlin Android fitness app. The current app has a small Jetpack Compose screen for testing an AI fitness chatbot, plus the domain layer for user profiles, training profiles, exercise data, workout templates, and automatic workout-plan generation.

The project is still early-stage: much of the fitness logic exists, but the visible UI currently launches into a simple AI test screen rather than a full onboarding or workout-tracking interface.

## What The App Does Today

- Shows a Compose screen with a text input and submit button.
- Sends the user's message to an AI chat-completion endpoint.
- Restricts the AI assistant to short fitness-related answers through a system prompt.
- Defines Room database entities for users, training profiles, user preferences, and workout plans.
- Loads exercise definitions from `app/src/main/assets/exercises.json`.
- Filters exercises by muscle, muscle group, muscle region, equipment, difficulty, media availability, and effectiveness.
- Builds workout plans from predefined templates based on a user's training profile.
- Contains unit tests for exercise loading, workout template matching, and split selection.

## Tech Stack

- Kotlin
- Android Gradle Plugin
- Jetpack Compose
- Material 3
- Room
- Gson
- OkHttp
- JUnit
- KSP for Room code generation

Key Gradle files:

- `settings.gradle.kts` defines the `MogLog` root project and includes the `:app` module.
- `build.gradle.kts` defines shared plugin aliases.
- `app/build.gradle.kts` configures the Android app, Compose, Room, dependencies, and the `AI_API_KEY` build config field.
- `gradle/libs.versions.toml` centralizes dependency and plugin versions.

## Project Structure

```text
app/src/main/java/com/leet/moglog/
  MainActivity.kt
  common/
    enums/
  exercise/
  infrastructure/
    ai/
    database/
    json/
  onboarding/
  profile/
  ui/theme/
  user/
  workout/
    templates/
```

Important folders:

- `exercise/` contains the exercise model, muscle enums, difficulty enums, and filtering/query logic.
- `profile/` contains a user's training preferences, such as goal, fitness level, days per week, session length, style, location, focus, and equipment.
- `user/` contains the user's identity, preferences, active training profile link, and Room DAO/repository classes.
- `workout/` contains workout plans, individual workouts, workout exercises, plan templates, plan generation, persistence, and mapping code.
- `infrastructure/database/` contains the Room database and type converters.
- `infrastructure/json/` contains the asset JSON loader abstraction.
- `infrastructure/ai/` contains the OkHttp-based AI API client.
- `onboarding/` coordinates creating a user, creating a training profile, generating the first plan, and saving it.
- `ui/theme/` contains the Compose Material theme.

## App Entry Point

The app starts in `MainActivity`.

`MainActivity.onCreate()` enables edge-to-edge display and renders:

```kotlin
MogLogTheme {
    Scaffold {
        AiTestScreen(...)
    }
}
```

`AiTestScreen` is a simple Compose screen with:

- An `OutlinedTextField` for the user's message.
- A `Button` that sends the message.
- Text areas for the AI response and any error message.
- A coroutine that calls `AiService.sendMessage()` on `Dispatchers.IO`.

This means the UI currently proves that Compose and the AI service work, but it does not yet expose the full workout-plan system.

## Frontend Layout

The current frontend is intentionally small and is built with Jetpack Compose. There are no XML layout files for the main screen. Instead, the screen is described directly in Kotlin code inside `MainActivity.kt`.

The visible UI tree looks like this:

```text
MainActivity
  -> MogLogTheme
     -> Scaffold
        -> AiTestScreen
           -> Column
              -> OutlinedTextField
              -> Button
              -> Text: "Antwort:"
              -> Text: AI response or fallback text
              -> Text: error message, only when an error exists
```

`MainActivity` is responsible for starting the Compose UI. It calls `enableEdgeToEdge()` so the app can draw behind the system bars, then calls `setContent { ... }` to render the screen.

`MogLogTheme` wraps the app in the Material 3 theme from `ui/theme/`. This gives the UI access to the app's color scheme and typography. On Android 12 and newer, the theme can use dynamic system colors. On older Android versions, it falls back to the purple/pink light and dark color schemes defined in `Color.kt`.

`Scaffold` is the outer Material layout container. In this app it does not yet define a top bar, bottom bar, floating action button, drawer, or snackbar. Its main job right now is to provide correct inner padding, especially because edge-to-edge mode is enabled.

`AiTestScreen` is the actual screen content:

- The root layout is a `Column`.
- The column fills the available screen with `fillMaxSize()`.
- The content has `16.dp` padding on all sides.
- Child elements are separated with `Arrangement.spacedBy(12.dp)`.
- The text input and button both use `fillMaxWidth()`, so they stretch across the available content width.

The text field is an `OutlinedTextField` labeled `Nachricht`. It stores the user's input in `inputText`. It is disabled while a request is loading so the user cannot edit the message during submission.

The submit button starts the AI request. While the request is running, the button text changes from `Submit` to `Sende...`, and the button is disabled. If the input is blank, the screen shows the validation message `Bitte gib eine Nachricht ein.`

Below the button, the screen always shows `Antwort:` and then either:

- `Noch keine Antwort` when nothing has been returned yet.
- The response text from the AI service.

If an exception or validation error exists, the screen shows a separate error line. That error text uses `MaterialTheme.colorScheme.error`, so the color comes from the active Material theme.

Compose state is handled directly in the composable:

- `inputText`, `responseText`, and `errorText` use `rememberSaveable`, so they can survive simple activity recreation such as rotation.
- `isLoading` uses `remember`, so it only represents the current in-memory UI state.
- `rememberCoroutineScope` gives the button a coroutine scope for the API call.

The frontend currently has no navigation, no ViewModel, and no screen for onboarding, exercise browsing, or generated workout plans. Those backend/domain pieces exist, but they are not connected to the UI yet. A future layout would likely add screens such as:

- Onboarding/profile setup.
- Training preferences.
- Generated workout plan overview.
- Workout day detail.
- Exercise library.
- AI fitness chat or coaching screen.

## AI Chat Flow

The AI client lives in:

```text
app/src/main/java/com/leet/moglog/infrastructure/ai/AiService.kt
```

Flow:

1. `AiTestScreen` creates an `AiService`.
2. The user types a message and presses submit.
3. The app calls `AiService.sendMessage(inputText)`.
4. `AiService` builds a JSON request for `https://chat-ai.academiccloud.de/v1/chat/completions`.
5. The request uses the model `gemma-3-27b-it`.
6. The `Authorization` header uses `BuildConfig.AI_API_KEY`.
7. The response is parsed from `choices[0].message.content`.
8. The Compose screen displays the returned text.

The system prompt tells the model to behave as a concise fitness chatbot, answer in the same language as the user, and reject non-fitness questions.

## AI API Key

The API key is read from `local.properties`:

```properties
AI_API_KEY=your_key_here
```

`app/build.gradle.kts` reads that property and exposes it as:

```kotlin
BuildConfig.AI_API_KEY
```

`local.properties` is meant to stay local because it can contain secrets and machine-specific SDK paths. Do not commit real API keys.

## Exercise Data

Exercise data lives in:

```text
app/src/main/assets/exercises.json
```

There are currently 30 exercises in the asset file. Each exercise contains:

- `id`
- `name`
- `description`
- optional `imageUrl`
- optional `videoUrl`
- `muscleTarget`
- `difficulty`
- `equipment`

The main exercise model is:

```text
app/src/main/java/com/leet/moglog/exercise/Exercise.kt
```

`ExerciseRepository` loads the JSON lazily through the `JsonLoader` interface. In production, `JsonService` reads from Android assets with Gson. In tests, `TestJsonService` provides in-memory data.

## Exercise Filtering

`ExerciseFilterService` can filter exercises by:

- id text
- name text
- description text
- difficulty
- required equipment
- whether an image exists
- whether a video exists
- muscle region
- muscle group
- exact muscle
- effectiveness level

The filter combines all supplied criteria. If a criterion is omitted, it acts like "no restriction."

## Room Database

The Room database is defined in:

```text
app/src/main/java/com/leet/moglog/infrastructure/database/AppDatabase.kt
```

Entities:

- `TrainingProfile`
- `UserProfile`
- `UserPreferences`
- `WorkoutPlan`

DAOs:

- `TrainingProfileDao`
- `UserProfileDao`
- `UserPreferencesDao`
- `WorkoutPlanDao`

Converters:

- `EnumConverters`
- `ListConverters`
- `CommonConverters`

Those converters allow Room to store Kotlin types such as enums, UUIDs, dates, lists, workout objects, and day-of-week sets.

## User And Training Profile Model

`UserProfile` stores identity-level data:

- generated `userId`
- display name
- creation date
- age
- height
- gender
- active training profile id

`TrainingProfile` stores the workout preferences used to generate plans:

- user id
- profile name
- primary goal
- fitness level
- training days
- session duration
- training style
- training location
- training focus
- available equipment

`TrainingProfile.trainingFrequency` is derived from `trainingDays.size`.

## Workout Plan Generation

The main generator is:

```text
app/src/main/java/com/leet/moglog/workout/WorkoutPlanGenerator.kt
```

Generation flow:

1. Receive a `TrainingProfile`.
2. Calculate the best `WorkoutSplit`.
3. Ask `WorkoutTemplateRepository` for templates matching the profile and split.
4. Return the first matching template as a `WorkoutPlanDraft`.
5. If no template matches, return a placeholder custom plan with no workouts.

Supported split types:

- `FULL_BODY`
- `UPPER_LOWER`
- `TORSO_LIMB_SPLIT`
- `PUSH_PULL_LEGS`
- `ARMS_TORSO_LEGS`
- `BRO_SPLIT`

The split decision is rule-based. It considers training frequency, fitness level, goal, style, session duration, and training focus.

For example:

- 1 day generally becomes full body.
- 2 day strength tends toward upper/lower.
- Beginner or short-session profiles tend toward simpler splits.
- Hypertrophy, longer sessions, and upper/arm focus can choose torso/limbs or arms/torso/legs.
- Advanced high-frequency hypertrophy profiles can choose bro split.

## Workout Templates

Workout templates live in:

```text
app/src/main/java/com/leet/moglog/workout/templates/
```

Template providers:

- `FullBodyTemplates`
- `UpperLowerTemplates`
- `PushPullLegsTemplates`
- `BroSplitTemplates`
- `TorsoLimbsTemplates`
- `ArmsTorsoLegsTemplates`

`WorkoutTemplateRepository` collects all providers and filters templates by:

- days per week
- workout split
- supported training style
- supported primary goal
- supported fitness level
- supported location
- required equipment

Empty support sets mean "supports all" for that category.

## Onboarding Flow

`OnboardingService` is the high-level orchestration class.

Its intended flow is:

1. Create a `UserProfile`.
2. Create a `TrainingProfile`.
3. Set that training profile as the user's active profile.
4. Generate an initial workout plan draft.
5. Convert the draft to a persisted `WorkoutPlan`.
6. Save the workout plan through `WorkoutPlanRepository`.

This is the core path that will likely power the future onboarding UI.

## Tests

Unit tests live in:

```text
app/src/test/java/com/leet/moglog/
```

Current test focus:

- `ExerciseRepositoryTest` verifies JSON-backed exercise queries.
- `WorkoutTemplateRepositoryTest` verifies template matching rules.
- `WorkoutPlanGeneratorTest` verifies split decisions for several profile types.

Run unit tests with:

```powershell
.\gradlew.bat test
```

At the time this README was added, the test task does not complete because Room/KSP cannot persist `TrainingProfile.availableEquipment` yet. The failure occurs during `:app:kspDebugKotlin`, before the unit tests run. Fix the Room converter/property mapping for that field before relying on the test suite.

Run a debug build with:

```powershell
.\gradlew.bat assembleDebug
```

## How To Run Locally

1. Open the project folder in Android Studio:

   ```text
   E:\MogLogApp
   ```

2. Make sure `local.properties` contains the Android SDK path and, if you want AI chat to work, an `AI_API_KEY`.

3. Let Gradle sync.

4. Start an emulator or connect an Android device.

5. Run the `app` configuration.

## How The Main Pieces Fit Together

```text
Compose UI
  -> AiService
     -> external chat-completion API

OnboardingService
  -> UserProfileRepository
  -> TrainingProfileRepository
  -> WorkoutPlanGenerator
     -> WorkoutTemplateRepository
        -> template providers
  -> WorkoutPlanRepository
  -> Room DAOs

ExerciseRepository
  -> JsonLoader
     -> JsonService
        -> exercises.json
```

## Useful Starting Points For Learning

Read the project in this order:

1. `MainActivity.kt` to understand the current visible app.
2. `AiService.kt` to understand the network call.
3. `Exercise.kt`, `ExerciseRepository.kt`, and `ExerciseFilterService.kt` to understand exercise data.
4. `TrainingProfile.kt` and `TrainingProfilePredicates.kt` to understand user training inputs.
5. `WorkoutPlanGenerator.kt` to understand split selection.
6. `WorkoutTemplateRepository.kt` and the files in `workout/templates/` to understand template matching.
7. `OnboardingService.kt` to see how user creation, profile creation, and plan generation are meant to connect.
8. `AppDatabase.kt` and the DAO files to understand persistence.

## Current Limitations

- The visible app is an AI test screen, not the full fitness app experience yet.
- The Room database is defined, but there is no central database builder or dependency-injection setup in the current code.
- Room/KSP currently needs a fix for the `TrainingProfile.availableEquipment` mapping before the project can build cleanly.
- Workout generation falls back to an empty custom plan when no template matches.
- Exercise IDs in templates must match IDs in `exercises.json`; keeping those in sync is important.
- The AI service currently returns error strings directly instead of a typed success/error result.
- The API key is embedded into `BuildConfig`, which is convenient for development but should be reconsidered before production release.

## Common Next Steps

- Build the onboarding Compose screens.
- Create a database provider that instantiates `AppDatabase`.
- Wire repositories and services into the UI.
- Add screens for viewing the generated workout plan.
- Add validation to catch template exercise IDs that do not exist in `exercises.json`.
- Replace the AI test screen with a real chat or coaching feature.
- Expand tests around onboarding and persistence.
