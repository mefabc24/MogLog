# MogLog

MogLog ist eine Kotlin-Android-App fuer Fitness- und Trainingsplanung. Der aktuelle oeffentliche Repo-Stand (`origin/main`, Commit `6221541`) enthaelt nicht mehr nur einen einfachen AI-Testscreen, sondern ein neues Jetpack-Compose-Frontend mit Bottom Navigation, animierten Prototype-Seiten und einem schwebenden AI-Coach-Chat.

Die App ist weiterhin ein frueher Prototyp: Trainingsprofile, Exercise-Daten, Workout-Templates, Plan-Generierung, Room-Entities und AI-Service existieren bereits, aber viele Domain-Funktionen sind noch nicht vollstaendig an echte UI-Flows wie Onboarding, Planansicht oder Workout-Tracking angeschlossen.

## Aktueller Funktionsumfang

- Startet in eine Compose-App-Shell mit fuenf Hauptbereichen: Dashboard, Train, Intel, Feed und Profile.
- Nutzt eine eigene Bottom Bar mit animiertem Auswahlzustand.
- Zeigt fuer jede Hauptseite eine Prototype-Seite mit Header, Kennzahlkarte, Detailkarte und Next-Button.
- Blendet einen Floating Action Button fuer den AI-Coach ein.
- Oeffnet den AI-Coach als Overlay mit Scrim, Chatverlauf, Eingabefeld und Send-Button.
- Sendet Chatnachrichten an einen Chat-Completion-Endpunkt und gibt den bisherigen Chatverlauf als Kontext mit.
- Laedt Exercise-Daten aus `app/src/main/assets/exercises.json`.
- Filtert Exercises nach Textfeldern, Schwierigkeit, Equipment, Medien, Muskelregion, Muskelgruppe, Muskel und Effektivitaet.
- Generiert Workout-Plan-Drafts aus Trainingsprofilen und passenden Workout-Templates.
- Persistenzmodell mit Room fuer User, Training Profiles, Preferences und Workout Plans.

## Tech Stack

- Kotlin
- Android Gradle Plugin
- Jetpack Compose
- Material 3
- Room
- Gson
- OkHttp
- JUnit
- KSP fuer Room Code Generation

Wichtige Gradle-Dateien:

- `settings.gradle.kts` definiert das Root-Projekt `MogLog` und bindet das `:app`-Modul ein.
- `build.gradle.kts` definiert gemeinsame Plugin-Aliase.
- `app/build.gradle.kts` konfiguriert Android, Compose, Room, Dependencies und `BuildConfig.AI_API_KEY`.
- `gradle/libs.versions.toml` verwaltet Dependency- und Plugin-Versionen zentral.

## Projektstruktur

```text
app/src/main/java/com/leet/moglog/
  MainActivity.kt
  common/
  exercise/
  infrastructure/
    ai/
    database/
    json/
  onboarding/
  profile/
  ui/
    chat/
    components/
    navigation/
    screens/
    theme/
  user/
  workout/
    templates/
```

Wichtige Bereiche:

- `ui/` enthaelt das aktuelle Compose-Frontend.
- `ui/navigation/` beschreibt die Hauptnavigation, Bottom Bar und Zielseiten.
- `ui/screens/` enthaelt die Prototype-Seiten fuer Dashboard, Train, Intel, Feed und Profile.
- `ui/chat/` enthaelt Chat-UI-Modelle, Floating Action Button und Chat-Overlay.
- `ui/components/` enthaelt Prototype-Karten, Farben und per Canvas gezeichnete Icons.
- `exercise/` enthaelt Exercise-Modell, Muskelhierarchie, Schwierigkeit und Filterlogik.
- `profile/` enthaelt Trainingspraeferenzen wie Ziel, Level, Trainingstage, Fokus, Ort und Equipment.
- `workout/` enthaelt Workout-Plans, Workouts, Templates, Split-Auswahl, Mapping und Persistenz.
- `infrastructure/ai/` enthaelt den OkHttp-basierten AI-Client.
- `infrastructure/database/` enthaelt Room-Datenbank und Type Converter.
- `onboarding/` orchestriert User-Erstellung, Training Profile, Plan-Generierung und Speichern.

## App Entry Point

Die App startet in `MainActivity`.

```kotlin
setContent {
    MogLogTheme {
        MainScreen()
    }
}
```

`MainActivity` aktiviert `enableEdgeToEdge()` und rendert danach nur noch die globale App-Shell `MainScreen()`. Der alte lokale AI-Testscreen ist im neuen Repo-Stand durch die strukturierte Compose-Oberflaeche ersetzt.

## Frontend Layout

Das neue Frontend ist komplett in Jetpack Compose gebaut. Es gibt keine XML-Layouts fuer die Hauptoberflaeche.

Die sichtbare UI-Struktur sieht so aus:

```text
MainActivity
  -> MogLogTheme
     -> MainScreen
        -> Scaffold
           -> floatingActionButton: AiChatFab
           -> bottomBar: MainBottomBar
           -> content Box
              -> MainNavigationContent
                 -> AnimatedContent
                    -> DashboardScreen
                    -> TrainScreen
                    -> IntelScreen
                    -> FeedScreen
                    -> ProfileScreen
              -> AiChatOverlay
```

### MainScreen

`MainScreen` ist die zentrale App-Shell. Dort liegen der aktuelle Navigation-State, der Chat-State und die Verbindung zum `AiService`.

Wichtige States:

- `selectedDestinationName` speichert die aktuell gewaehlte Hauptseite.
- `isChatOpen` steuert, ob das Chat-Overlay sichtbar ist.
- `chatDraft` speichert den aktuellen Text im Chat-Eingabefeld.
- `isSending` deaktiviert Eingabe und Send-Button waehrend einer laufenden AI-Anfrage.
- `chatMessages` ist eine `mutableStateListOf<ChatUiMessage>()` fuer den sichtbaren Chatverlauf.

`selectedDestinationName`, `isChatOpen` und `chatDraft` nutzen `rememberSaveable`, damit einfache Activity-Recreations ueberstanden werden. Der Chatverlauf selbst ist aktuell nur In-Memory-State.

### Scaffold

`MainScreen` nutzt ein `Scaffold` als aeusseren Layout-Rahmen:

- `containerColor = PrototypeColors.Background`
- `floatingActionButton` zeigt den AI-Chat-FAB, solange der Chat geschlossen ist.
- `bottomBar` zeigt die neue Bottom Navigation.
- Der Content liegt in einer `Box`, die den `innerPadding` des Scaffold beachtet.

Die `Box` enthaelt bewusst zwei Ebenen: zuerst den aktuell ausgewaehlten Screen, darueber optional das Chat-Overlay.

### Bottom Navigation

Die Bottom Bar lebt in `ui/navigation/MainBottomBar.kt`.

Sie zeigt die fuenf `MainDestination`-Eintraege:

- Dashboard
- Train
- Intel
- Feed
- Profile

Jeder Eintrag hat Label, Titel, Eyebrow-Text, Metrikdaten, Detailtext und ein Icon. Der aktive Eintrag wird rot hervorgehoben. Hintergrundfarbe, Content-Farbe, Icon-Groesse, Skalierung und Alpha werden mit Compose-Animationen weich ueberblendet.

Die Icons kommen nicht aus einer Icon-Library, sondern werden in `PrototypeIcons.kt` per `Canvas` gezeichnet. Das passt zum aktuellen Prototype-Stil und vermeidet zusaetzliche Asset-Dateien.

### Navigation Content

`MainNavigationContent` rendert den aktuell gewaehlten Bereich mit `AnimatedContent`.

Beim Wechsel zwischen Tabs kombiniert die App:

- `fadeIn`
- `fadeOut`
- `slideInHorizontally`
- `slideOutHorizontally`

Die Richtung der Slide-Animation orientiert sich an der Reihenfolge der `MainDestination`-Eintraege. Dadurch fuehlt sich die Bottom Navigation wie eine echte horizontale App-Struktur an.

### Prototype Screens

Die fuenf Screens in `MainScreens.kt` sind aktuell duenne Wrapper:

```text
DashboardScreen -> MainDestination.Dashboard.renderPrototypeScreen()
TrainScreen     -> MainDestination.Train.renderPrototypeScreen()
IntelScreen     -> MainDestination.Intel.renderPrototypeScreen()
FeedScreen      -> MainDestination.Feed.renderPrototypeScreen()
ProfileScreen   -> MainDestination.Profile.renderPrototypeScreen()
```

Alle nutzen `PrototypePageScreen`. Dadurch ist das Layout auf allen Hauptseiten gleich, nur die Texte und Kennzahlen kommen aus dem jeweiligen `MainDestination`.

`PrototypePageScreen` besteht aus:

```text
Column
  -> Header mit Eyebrow und Titel
  -> MetricCard
  -> DetailCard
  -> NEXT Button
```

Der Screen ist vertikal scrollbar und hat `20.dp` horizontales sowie `24.dp` vertikales Padding. Die einzelnen Bloecke erscheinen nacheinander mit `AnimatedVisibility`, `fadeIn` und `slideInVertically`. Beim Wechsel der Seite wird die Reveal-Animation ueber den `title` neu gestartet.

Der `NEXT`-Button ruft `MainDestination.next()` auf und springt zur naechsten Hauptseite. Das ist aktuell ein Prototype-Verhalten und noch kein echter App-Workflow.

### Cards und visuelles System

`PrototypeCards.kt` definiert die wiederverwendeten UI-Bausteine:

- `MetricCard` zeigt eine animierte Zahl, Einheit und vier Progress-Bloecke.
- `DetailCard` zeigt Detailtitel, grosse Hintergrundzahl und Beschreibungstext.
- `PrototypePanel` rahmt groessere Flaechen wie das Chat-Overlay.
- `PrototypeCard` ist die Basis fuer Karten mit Padding, Hintergrund und Border.
- `ProgressBlocks` animiert aktive/inaktive Fortschrittssegmente.

`PrototypeColors.kt` definiert das dunkle Prototype-Farbsystem:

- Hintergrund: fast schwarz
- Surface-Flaechen: dunkle Grautoene
- Akzent: kraeftiges Rot
- Text: helles Weiss und gedimmtes Grau
- Chat-Bubbles: Rot fuer User, dunkle Surface fuer Assistant
- Scrim: halbtransparenter dunkler Overlay-Hintergrund

Das Layout ist bewusst kantig und technisch: kleine Radien, schmale Accent-Lines, uppercase Labels und starke Kontraste.

### AI Chat Overlay

Der AI-Coach lebt in `ui/chat/AiChatOverlay.kt`.

Der Chat besteht aus:

```text
AiChatFab
AiChatOverlay
  -> Scrim
  -> PrototypePanel
     -> ChatHeader
     -> LazyColumn mit ChatMessageBubble
     -> optional TypingBubble
     -> ChatComposer
```

Wenn der Chat geschlossen ist, zeigt `Scaffold` unten rechts einen 58.dp grossen `AiChatFab`. Beim Oeffnen verschwindet der FAB per `AnimatedVisibility`.

Das Overlay legt einen dunklen Scrim ueber die App. Ein Klick auf den Scrim schliesst den Chat. Das eigentliche Chat-Panel sitzt unten, respektiert `imePadding()` fuer die Tastatur und begrenzt seine Hoehe responsiv mit `BoxWithConstraints`.

Der Nachrichtenbereich ist eine `LazyColumn`. Sobald neue Nachrichten ankommen oder `isSending` aktiv ist, scrollt die Liste automatisch zum letzten Eintrag. User-Nachrichten werden rechts ausgerichtet, AI-Nachrichten links.

Der Composer verwendet ein `BasicTextField` und einen quadratischen Send-Button. Der Button ist nur aktiv, wenn der Draft nicht leer ist und keine Anfrage laeuft.

### AI Chat Flow

Der Chat-Service lebt in:

```text
app/src/main/java/com/leet/moglog/infrastructure/ai/AiService.kt
```

Ablauf:

1. User oeffnet den Chat ueber den FAB.
2. Beim ersten Oeffnen fuegt `MainScreen` eine Assistant-Begruessung ein, die nicht an den AI-Kontext gesendet wird.
3. User sendet eine Nachricht.
4. `MainScreen` fuegt die User-Nachricht zu `chatMessages` hinzu.
5. `buildAiHistory()` filtert Nachrichten mit `includeInContext = true`.
6. `AiService.sendMessages(history)` sendet System Prompt und Verlauf an den Chat-Completion-Endpunkt.
7. Das Ergebnis wird als Assistant-Nachricht angezeigt.
8. Fehlerantworten werden sichtbar angezeigt, aber nicht erneut in den AI-Kontext aufgenommen.

Der AI-Service nutzt:

- Endpoint: `https://chat-ai.academiccloud.de/v1/chat/completions`
- Model: `gemma-3-27b-it`
- `temperature = 0.4`
- `top_p = 0.8`
- `max_tokens = 300`

Der System Prompt begrenzt den Bot auf kurze Fitnessantworten, plain text, gleiche Sprache wie der User und keine nicht-fitnessbezogenen Antworten.

## AI API Key

Der API-Key wird aus `local.properties` gelesen:

```properties
AI_API_KEY=your_key_here
```

`app/build.gradle.kts` schreibt den Wert nach:

```kotlin
BuildConfig.AI_API_KEY
```

`local.properties` bleibt lokal und sollte keine echten Secrets im Git enthalten.

Wenn kein Key gesetzt ist, gibt der aktuelle `AiService` eine Fehlermeldung zurueck, statt eine Anfrage ohne Authorization zu senden.

## Exercise Data

Die Exercise-Daten liegen in:

```text
app/src/main/assets/exercises.json
```

Der aktuelle Datensatz enthaelt 30 Exercises. Eine Exercise enthaelt:

- `id`
- `name`
- `description`
- optional `imageUrl`
- optional `videoUrl`
- `muscleTarget`
- `difficulty`
- `equipment`

`ExerciseRepository` laedt die JSON-Datei lazy ueber `JsonLoader`. In der App liest `JsonService` aus Android Assets; Tests koennen alternative Loader verwenden.

## Exercise Filtering

`ExerciseFilterService` filtert eine gegebene Exercise-Liste nach:

- ID-Text
- Name-Text
- Beschreibungstext
- Difficulty
- required Equipment
- vorhandenes Bild
- vorhandenes Video
- Muscle Region
- Muscle Group
- konkretem Muscle
- Effectiveness Level

Wenn Muskel- und Effektivitaetsfilter kombiniert werden, muessen sie auf demselben `MuscleTarget` passen. Dadurch zaehlt zum Beispiel nicht irgendein hoch effektiver Muskel-Target, wenn der gesuchte Muskel ein anderer ist.

## Room Database

Die Room-Datenbank ist definiert in:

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

Type Converter:

- `EnumConverters`
- `CollectionConverters`
- `CommonConverters`

`CollectionConverters` speichert unter anderem `List<Equipment>`, `List<Workout>`, `List<ScheduledWorkout>` und `Set<DayOfWeek>` als JSON.

## User und Training Profile

`UserProfile` speichert Basisdaten:

- User-ID
- Anzeigename
- Erstellungsdatum
- Alter
- Groesse
- Geschlecht
- aktive Training-Profile-ID

`TrainingProfile` speichert die Trainingspraeferenzen:

- User-ID
- Profilname
- Hauptziel
- Fitnesslevel
- Trainingstage
- Session-Dauer
- Trainingsstil
- Trainingsort
- Trainingsfokus
- verfuegbares Equipment

`trainingFrequency` wird aus der Anzahl der Trainingstage abgeleitet.

## Workout Plan Generation

Die Plan-Generierung liegt in:

```text
app/src/main/java/com/leet/moglog/workout/WorkoutPlanGenerator.kt
```

Ablauf:

1. `WorkoutPlanGenerator.generate(profile)` bekommt ein `TrainingProfile`.
2. Die passende Split-Art wird regelbasiert berechnet.
3. `WorkoutTemplateRepository` sucht Templates, die zu Frequenz, Split, Ziel, Level, Stil, Ort und Equipment passen.
4. Das erste passende Template wird zu einem `WorkoutPlanDraft`.
5. Wenn kein Template passt, entsteht ein leerer Custom-Plan als Fallback.

Unterstuetzte Splits:

- `FULL_BODY`
- `UPPER_LOWER`
- `TORSO_LIMB_SPLIT`
- `PUSH_PULL_LEGS`
- `ARMS_TORSO_LEGS`
- `BRO_SPLIT`

Templates liegen in:

```text
app/src/main/java/com/leet/moglog/workout/templates/
```

## Onboarding Flow

`OnboardingService` beschreibt den geplanten High-Level-Flow:

1. User-Profil erstellen.
2. Training-Profil erstellen.
3. Training-Profil als aktiv setzen.
4. Initialen Workout-Plan-Draft generieren.
5. Draft in `WorkoutPlan` mappen.
6. Plan ueber `WorkoutPlanRepository` speichern.

Dieser Flow existiert im Domain-Code, ist aber im aktuellen Frontend noch nicht als echte Onboarding-Oberflaeche umgesetzt.

## Tests

Unit Tests liegen in:

```text
app/src/test/java/com/leet/moglog/
```

Aktuelle Testbereiche:

- `ExerciseRepositoryTest`
- `ExerciseFilterServiceTest`
- `WorkoutTemplateRepositoryTest`
- `WorkoutPlanGeneratorTest`

Tests ausfuehren:

```powershell
.\gradlew.bat test
```

Debug-Build erstellen:

```powershell
.\gradlew.bat assembleDebug
```

## Lokal starten

1. Projekt in Android Studio oeffnen.
2. Sicherstellen, dass `local.properties` den Android SDK Path enthaelt.
3. Optional `AI_API_KEY` in `local.properties` setzen.
4. Gradle Sync ausfuehren.
5. Emulator starten oder Android-Geraet verbinden.
6. `app`-Run-Configuration starten.

## Wie die Teile zusammenhaengen

```text
MainActivity
  -> MogLogTheme
  -> MainScreen
     -> MainNavigationContent
        -> PrototypePageScreen
     -> AiChatOverlay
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

## Sinnvolle Einstiegspunkte

1. `MainActivity.kt` fuer den App-Start.
2. `ui/MainScreen.kt` fuer App-Shell, Navigation-State und Chat-State.
3. `ui/navigation/MainDestination.kt` fuer alle Hauptbereiche und Prototype-Daten.
4. `ui/navigation/MainBottomBar.kt` fuer die Bottom Navigation.
5. `ui/screens/PrototypePageScreen.kt` fuer das aktuelle Seitenlayout.
6. `ui/chat/AiChatOverlay.kt` fuer den Coach-Chat.
7. `infrastructure/ai/AiService.kt` fuer den AI-Request.
8. `exercise/ExerciseRepository.kt` und `exercise/ExerciseFilterService.kt` fuer Exercise-Daten.
9. `workout/WorkoutPlanGenerator.kt` fuer Split- und Planlogik.
10. `onboarding/OnboardingService.kt` fuer den geplanten End-to-End-Flow.

## Aktuelle Limitierungen

- Die Hauptseiten sind noch Prototype-Screens mit Platzhaltertexten und statischen Kennzahlen.
- Bottom Navigation und Chat funktionieren als UI-Struktur, sind aber noch nicht mit echten Fitnessdaten verbunden.
- Onboarding, Exercise Library, Plan Overview und Workout Detail Screens fehlen noch im Frontend.
- Der Chatverlauf wird aktuell nur im Compose-State gehalten und nicht persistiert.
- Es gibt noch keine zentrale Dependency Injection fuer Datenbank, Repositories und Services.
- Workout-Generation faellt auf einen leeren Custom-Plan zurueck, wenn kein Template passt.
- Template-Exercise-IDs muessen manuell mit `exercises.json` synchron gehalten werden.
