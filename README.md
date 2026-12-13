# MogLog

MogLog is a fitness and workout planning application for Android,
developed as a university team project at Reutlingen University.

The project focuses on personalized workout planning, exercise
management and AI-assisted fitness guidance.

## Features

- User and training profile management
- Rule-based workout plan generation
- Training splits and workout templates
- Exercise catalog with filtering
- Local data persistence
- AI-powered fitness chat
- Jetpack Compose UI prototype
- Unit tests for workout generation and exercise filtering

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Room / SQLite
- OkHttp
- Gson
- Gradle
- JUnit

## Project Status

MogLog is a university project prototype.
Core domain logic and data persistence are implemented, while
parts of the user interface remain at the prototype stage.

## Getting Started

Open the project in Android Studio, sync the Gradle dependencies
and run the application on an Android device or emulator.

The AI chat requires an API key for the Academic Cloud AI service.
Configure it locally in `local.properties`:

    AI_API_KEY=your_api_key

Do not commit your API key to the repository.
