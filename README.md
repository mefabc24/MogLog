# MogLog

MogLog is a fitness and workout planning application for Android,
developed as a university team project at Reutlingen University.

The main focus of the project was the development of the
underlying application logic, data models and persistence layer,
rather than a fully functional user interface.

## Features

- User and training profile management
- Rule-based workout plan generation
- Training splits and workout templates
- Exercise catalog and filtering
- Local database persistence
- AI-powered fitness chat
- Unit tests for core application logic

## Tech Stack

- Kotlin
- Jetpack Compose
- Room / SQLite
- OkHttp
- Gson
- Gradle
- JUnit

## Project Status

The project primarily focuses on backend and domain logic.
The Jetpack Compose frontend serves as a UI prototype and
is not yet fully connected to the underlying application logic.

## Getting Started

Open the project in Android Studio, sync the Gradle dependencies
and run the application on an Android device or emulator.

The AI chat requires an Academic Cloud AI API key, which can
be configured in `local.properties`:

    AI_API_KEY=your_api_key

Do not commit your API key to the repository.
