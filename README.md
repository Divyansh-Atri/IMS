# Institute Management System (IMS) - Android App

A modern Android Institute Management System prototype built for DASS Assignment 3 using Kotlin and Jetpack Compose.

The application demonstrates role-based flows and common academic workflows such as attendance tracking, exam records, notice communication, results, and leave management.

## Key Features

- Role-oriented login experience
- Dashboard for quick academic insights
- Attendance and attendance report views
- Examination and result management screens
- Notice board announcements
- Leave request and tracking workflow
- Settings and session handling
- Optional Firebase-backed persistence

## Technology Stack

- Kotlin
- Jetpack Compose (Material 3)
- Navigation Compose
- Android Architecture Components (ViewModel, Lifecycle)
- Firebase (Auth, Firestore, Storage)
- Gson and Kotlin serialization

## Repository Structure

```text
.
|- IMSApp/                    # Android Studio project
|  |- app/                    # Main application module
|- Student_Details.md         # Reference student dataset details
|- task1.pdf                  # Assignment artifact
|- IMS_Design_Report_UML.pdf  # UML design artifact
```

## Prerequisites

- Android Studio (latest stable recommended)
- JDK 17
- Android SDK 34
- Gradle internet access for first sync

## Quick Start

1. Clone this repository.
2. Open the `IMSApp` folder in Android Studio.
3. Let Gradle sync complete.
4. Run on an emulator or physical device (minSdk 24).

### Build from terminal

```bash
cd IMSApp
./gradlew :app:assembleDebug
```

### Optional compile check

```bash
cd IMSApp
./gradlew :app:compileDebugKotlin
```

## Firebase Configuration (Optional but Recommended)

The app can run without Firebase; in that case, runtime behavior is limited to local/in-memory state.

To enable cloud-backed behavior:

1. Create a Firebase project.
2. Add an Android app and use package name `com.ims.app`.
3. Download `google-services.json` and place it in `IMSApp/app/google-services.json`.
4. Configure Firestore and Storage in your Firebase project.
5. Provide Firebase values through `.env` at `IMSApp/.env`:

```env
FIREBASE_API_KEY=...
FIREBASE_APP_ID=...
FIREBASE_PROJECT_ID=...
FIREBASE_STORAGE_BUCKET=...
FIREBASE_MESSAGING_SENDER_ID=...
```

## Assignment Identifier Configuration

Update the `APP_IDENTIFIER` in `IMSApp/app/build.gradle.kts`:

```kotlin
buildConfigField("String", "APP_IDENTIFIER", "\"your.rollnumber.0\"")
```

Suggested team format:

```kotlin
buildConfigField("String", "APP_IDENTIFIER", "\"your.rollnumber.teammate_rollnumber\"")
```

## Demo Credentials

- Admin: `admin` / `admin123`
- Teacher: `teacher1` to `teacher10` (password same as username)
- Parent: `parent1` to `parent10` (password same as username)
- Student: use exact student name + roll number

## Usability Principles

1. Visibility of System Status
	- Color-coded Present/Absent/Leave pills and Pass/Fail badges provide instant feedback.
	- Attendance progress is shown with percentage indicators, with red highlighting for values below 75%.

2. Recognition over Recall
	- Bottom navigation with icons and labels remains visible to reduce memory load.
	- Dashboard module shortcuts help users access key areas without memorizing navigation paths.

3. Consistency and Standards
	- Unified card shape, spacing, color palette, and action button style are used across all 8 screens.

## Design Inspirations

1. Notion
	- Inspired the card-based module grid and clean sans-serif typography.

2. Linear
	- Inspired the dark-mode color system, subtle borders, and status pill badges.

3. Todoist
	- Inspired the bottom navigation layout and color-coded priority/status indicators.

## Troubleshooting

- Gradle sync fails: verify JDK 17, SDK 34, and network access.
- Firebase services unavailable: verify `IMSApp/app/google-services.json` and package name mapping.
- Data not persisting: verify Firestore configuration and project credentials in `IMSApp/.env`.
- Build issues after dependency changes: run `./gradlew clean` and sync again.

## Notes

- Student reference list is available in `Student_Details.md`.
- Figma design reference: [IMS App – Wireframes & Hi-Fi UI](https://www.figma.com/design/TkPWbK8OVgm6IxQrvxnCHR/IMS-App-%E2%80%93-Wireframes---Hi-Fi-UI?node-id=0-1&t=MzWM2FnwYUU0GL6W-1)
- This repository is maintained as part of coursework deliverables for DASS Assignment 3.
