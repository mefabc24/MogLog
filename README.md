# MogLog

MogLog ist eine Android-App fuer Fitness- und Trainingsplanung. Das aktuelle Frontend ist ein Jetpack-Compose-Prototyp mit fuenf Hauptseiten und einem schwebenden AI-Coach-Chat.

Die ausfuehrlichere Projektbeschreibung mit Backend-, Domain-, Datenbank- und AI-Service-Details liegt daneben in [README_BACKEND.md](README_BACKEND.md).

## Frontend Kurzfassung

Das Frontend ist komplett mit Jetpack Compose gebaut. Es gibt fuer die Hauptoberflaeche keine XML-Layouts. Die UI besteht aus Kotlin-Funktionen mit `@Composable`.

Einfacher Aufbau:

```text
MainActivity
  -> MogLogTheme
     -> MainScreen
        -> Scaffold
           -> MainNavigationContent
           -> MainBottomBar
           -> AiChatFab
           -> AiChatOverlay
```

Kurz gesagt:

- `MainActivity` startet die Compose-App.
- `MogLogTheme` gibt Farben und Schriftstile vor.
- `MainScreen` ist die zentrale App-Oberflaeche.
- `Scaffold` ist das Grundgeruest fuer Inhalt, Bottom Bar und Floating Button.
- `MainNavigationContent` zeigt die aktuell ausgewaehlte Seite.
- `MainBottomBar` ist die Navigation unten.
- `AiChatFab` ist der kleine Chat-Button.
- `AiChatOverlay` ist das Chat-Fenster.

## Wichtigste Frontend-Dateien

```text
app/src/main/java/com/leet/moglog/
  MainActivity.kt
  ui/
    MainScreen.kt
    navigation/
      MainDestination.kt
      MainNavigation.kt
      MainBottomBar.kt
    screens/
      MainScreens.kt
      PrototypePageScreen.kt
    chat/
      AiChatModels.kt
      AiChatOverlay.kt
    components/
      PrototypeCards.kt
      PrototypeColors.kt
      PrototypeIcons.kt
    theme/
      Theme.kt
      Color.kt
      Type.kt
```

## 1. App-Start

Die App startet in `MainActivity.kt`.

```kotlin
setContent {
    MogLogTheme {
        MainScreen()
    }
}
```

Das bedeutet:

1. Android oeffnet die App.
2. `setContent` startet Jetpack Compose.
3. `MogLogTheme` setzt das Design.
4. `MainScreen` zeichnet die eigentliche Oberflaeche.

## 2. MainScreen

`ui/MainScreen.kt` ist die wichtigste Frontend-Datei. Dort wird entschieden, was gerade sichtbar ist.

Wichtige States:

```kotlin
selectedDestinationName
isChatOpen
chatDraft
isSending
chatMessages
```

Einfach erklaert:

- `selectedDestinationName`: Welche Hauptseite ist aktiv?
- `isChatOpen`: Ist der AI-Chat offen?
- `chatDraft`: Was steht gerade im Chat-Eingabefeld?
- `isSending`: Wartet die App gerade auf eine AI-Antwort?
- `chatMessages`: Welche Chat-Nachrichten gibt es schon?

Wenn sich einer dieser Werte aendert, aktualisiert Compose automatisch die passende UI.

## 3. Navigation

Die App hat fuenf Hauptseiten:

```text
Dashboard
Train
Intel
Feed
Profile
```

Diese Ziele stehen in `ui/navigation/MainDestination.kt`.

Jedes Ziel enthaelt:

- Text fuer die Bottom Bar
- Seitentitel
- kleine Ueberschrift
- Kennzahl
- Detailtext
- Icon-Typ

Der Seitenwechsel passiert in `ui/navigation/MainNavigation.kt`.

```kotlin
when (destination) {
    Dashboard -> DashboardScreen(...)
    Train -> TrainScreen(...)
    Intel -> IntelScreen(...)
    Feed -> FeedScreen(...)
    Profile -> ProfileScreen(...)
}
```

`AnimatedContent` sorgt dabei fuer eine weiche Animation beim Wechsel.

## 4. Bottom Bar

Die untere Navigation steht in `ui/navigation/MainBottomBar.kt`.

Sie geht alle Ziele aus `MainDestination` durch und zeigt fuer jedes Ziel einen Button mit Icon und Text.

Wenn man einen Tab antippt:

```text
Tap auf Tab
  -> selectedDestinationName wird geaendert
  -> MainNavigationContent bekommt ein neues Ziel
  -> neue Seite wird angezeigt
```

Der aktive Tab bekommt eine andere Farbe und kleine Animationen.

## 5. Screens

Die Screens stehen in `ui/screens/MainScreens.kt`.

Aktuell sind die fuenf Seiten noch Prototype-Seiten. Sie benutzen alle denselben Baukasten:

```kotlin
PrototypePageScreen(...)
```

Der Unterschied zwischen den Seiten kommt aus den Daten in `MainDestination`.

`PrototypePageScreen.kt` baut diese Struktur:

```text
kleine Ueberschrift
grosser Titel
MetricCard
DetailCard
NEXT Button
```

Der `NEXT`-Button springt zur naechsten Hauptseite.

## 6. Wiederverwendbare Komponenten

In `ui/components/` liegen Bausteine, die mehrfach genutzt werden.

Wichtige Komponenten:

- `MetricCard`: Karte mit Zahl, Einheit und Fortschrittsbloecken.
- `DetailCard`: Karte mit Titel, grosser Zahl und Beschreibung.
- `PrototypePanel`: Panel fuer das Chat-Fenster.
- `PrototypeColors`: zentrale Farben.
- `PrototypeIcons`: selbst gezeichnete Icons.

Der Vorteil: Das Design bleibt einheitlich, weil Karten, Farben und Icons nicht ueberall neu gebaut werden.

## 7. AI-Chat

Der Chat besteht aus drei Teilen:

```text
AiChatFab
  -> oeffnet den Chat

AiChatOverlay
  -> zeigt Chat-Fenster, Nachrichten, Eingabe und Send-Button

AiService
  -> sendet Nachrichten an die AI-API
```

Der Ablauf beim Senden:

```text
User schreibt Nachricht
  -> Send Button
     -> Nachricht kommt in chatMessages
     -> Eingabefeld wird geleert
     -> isSending = true
     -> AiService.sendMessages(...)
     -> AI-Antwort kommt zurueck
     -> Antwort kommt in chatMessages
     -> isSending = false
```

Die Chat-UI lebt in:

```text
ui/chat/AiChatOverlay.kt
ui/chat/AiChatModels.kt
```

Der API-Code lebt in:

```text
infrastructure/ai/AiService.kt
```

## 8. Ganz einfacher Merksatz

```text
MainActivity startet alles.
MainScreen haelt den Zustand.
MainDestination kennt alle Seiten.
MainBottomBar wechselt die Seiten.
MainNavigationContent zeigt die richtige Seite.
PrototypePageScreen baut den Seiteninhalt.
AiChatOverlay zeigt den Chat.
AiService holt die AI-Antwort.
```

## Tech Stack

- Kotlin
- Android
- Jetpack Compose
- Material 3
- OkHttp
- Gson
- Room
- KSP

