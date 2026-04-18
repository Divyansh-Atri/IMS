# Task 3 Android Implementation Notes

## 1. Tech Stack

1. Native Android (Kotlin)
2. Jetpack Compose (Material 3)
3. MVVM-style structure
4. In-memory repository for quick demo flows

## 2. Implemented Modules

1. Dashboard
2. Examinations
3. Attendance
4. Results (Student and Parent view)
5. Notice Board
6. Leave Management

## 3. BuildConfigField Requirement

In app module build file:

```kotlin
buildConfigField("String", "APP_IDENTIFIER", "\"your.rollnumber.0\"")
```

Replace with team format if needed:

```kotlin
buildConfigField("String", "APP_IDENTIFIER", "\"your.rollnumber.teammate_rollnumber\"")
```

## 4. Role Switching

Role chip on Dashboard allows demo testing of flows for:
1. Admin
2. Teacher
3. Student
4. Parent

## 5. Simulated Backend

Repository stubs provide in-memory data for:
1. Student lists
2. Attendance records
3. Exam setup
4. Manual component-wise marks entry
5. Manual grade range setup and automatic grade mapping
6. Notice board posts
7. Leave request apply/review workflow

## 6. What to Show in Demo

1. Dashboard search and quick navigation
2. Mark attendance with remarks and save state
3. Create exam with manual theory/lab weightage
4. Enter marks manually for all students, define grade ranges, publish results
5. Login as Student and Parent to verify published results visibility
6. Post institute notice as Admin/Teacher and view it across roles
7. Submit leave request as Student and approve/reject as Teacher/Admin
8. Switch role and re-open dashboard
