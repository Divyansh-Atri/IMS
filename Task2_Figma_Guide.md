# Task 2 UI/UX Prototyping Guide (Dashboard + Examinations + Attendance)

## 1. Scope

Designed screens are only for:
1. Dashboard (mandatory)
2. Examinations (Category A)
3. Attendance (Category B)

## 2. Low-Fidelity Wireframe Plan

### Dashboard
1. Login -> role switch chip (Admin/Teacher/Student/Parent)
2. Home cards: Attendance, Exams, News, Settings
3. Search bar for quick navigation
4. Latest news list

### Attendance
1. Select batch + subject + date
2. Student list with Present/Absent/Leave toggle
3. Remarks input per student
4. Save + confirmation
5. Daily report screen

### Examinations
1. Exam list
2. Create exam (name, type, date)
3. Add exam components (theory/practical, weight)
4. Enter marks per student
5. Result summary screen (grade + basic stats)

## 3. High-Fidelity Prototype Structure

### Visual Direction
1. Mobile-first Android layout
2. Rounded cards, clear hierarchy, minimal clutter
3. Light and dark variants

### Suggested Style Tokens
1. Primary: #0B6E4F
2. Secondary: #F4A259
3. Surface: #F7F9FC
4. Error: #C62828
5. Font: Manrope or Poppins

## 4. User Flow Map

1. Login -> Dashboard
2. Dashboard -> Attendance -> Mark -> Save -> Back to Dashboard
3. Dashboard -> Exams -> Create Exam -> Enter Marks -> Publish Result
4. Dashboard -> Search -> jump to module directly

## 5. Inspiration Sources and Mapping

1. Google Classroom
- Clean class card layout -> used for module cards on dashboard
- Simple status chips -> used for attendance states

2. Notion Mobile
- Dense but readable lists -> used for student/marks list screens
- Consistent spacing -> used across all forms

3. Duolingo
- Strong feedback style -> used for success confirmations and progress hints
- High-contrast CTA buttons -> used for Save/Publish actions

## 6. Usability Principles Applied

1. Visibility of system status
- Save state, publish state, and operation success are shown clearly.

2. Consistency
- Same card, button, and input patterns in all three modules.

3. Error prevention
- Required form fields, mark range checks, and confirmation before publish.

4. Feedback
- Snackbars and inline messages after each key action.

## 7. Figma File Organization

1. Page 1: Wireframes
2. Page 2: High-fidelity screens (light)
3. Page 3: High-fidelity screens (dark)
4. Page 4: Components (buttons, cards, chips, input fields)
5. Page 5: User flow arrows and prototype links
