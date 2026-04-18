# DASS Assignment 3 - IMS

Android-based Institute Management System (IMS) prototype built with Jetpack Compose.

This repository contains:

1. `Task1_Design_Report.md`
2. `Task2_Figma_Guide.md`
3. `Task3_Documentation.md`
4. `Student_Details.md`
5. `IMSApp/` (Android application source)

## Modules Implemented

1. Dashboard
2. Attendance
3. Examinations
4. Results
5. Notice Board
6. Leave Management

## Tech Stack

1. Kotlin
2. Jetpack Compose (Material 3)
3. Android Navigation Compose
4. Firebase Realtime Database (optional but recommended)

## Prerequisites

1. Android Studio (latest stable recommended)
2. JDK 17
3. Android SDK with API 34
4. Internet connection for Gradle dependency download
5. Firebase project (for cloud persistence)

## Quick Start (Local)

1. Clone or download this repository.
2. Open `IMSApp` as the project root in Android Studio.
3. Wait for Gradle sync to complete.
4. Connect a device or start an emulator (API 24+).
5. Run the app.

The app can run without Firebase config, but persistence will be in-memory only.

## Firebase Setup (Recommended)

Follow these steps so another person can run the app with cloud persistence:

1. Go to Firebase Console and create a project.
2. Add an Android app in Firebase with package name:
	`com.ims.app`
3. Download `google-services.json`.
4. Place the file at:
	`IMSApp/app/google-services.json`
5. In Firebase Console, open Realtime Database and create a database.
6. For initial testing, you can use test mode, then tighten rules later.
7. Re-sync Gradle and run the app.

When Firebase is configured, mutable app data is synced to:

`ims_state/payload`

## BuildConfig Identifier

In `IMSApp/app/build.gradle.kts`, update:

```kotlin
buildConfigField("String", "APP_IDENTIFIER", "\"your.rollnumber.0\"")
```

Team submission format:

```kotlin
buildConfigField("String", "APP_IDENTIFIER", "\"your.rollnumber.teammate_rollnumber\"")
```

## Demo Credentials

1. Admin:
	username `admin`, password `admin123`
2. Teacher:
	username `teacher1` to `teacher10`, password same as username
3. Student:
	login using exact student name + roll number
4. Parent:
	username `parent1` to `parent10`, password same as username

## Build From Terminal

From project root:

```bash
cd IMSApp
./gradlew :app:assembleDebug
```

To verify Kotlin compilation:

```bash
cd IMSApp
./gradlew :app:compileDebugKotlin
```

## Troubleshooting

1. Gradle sync fails:
	verify internet, JDK 17, and Android SDK installation.
2. Firebase not working:
	check `IMSApp/app/google-services.json` exists and package name is `com.ims.app`.
3. App runs but data does not persist:
	ensure Realtime Database is created and project is correctly linked.
4. Build error about Google services:
	re-download `google-services.json` from the same Firebase project.

## Notes

1. Student list is preloaded from local JSON for demo data.
2. If Firebase is not configured, app behavior remains functional with local runtime state.
