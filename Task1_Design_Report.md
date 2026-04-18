# Task 1 Design Report - Institute Management System (IMS)

## 1. UML Class Diagram (Entire IMS)

Note: The UML below is kept as-is and can be redrawn neatly by hand in split sheets if needed.

~~~mermaid
classDiagram
direction LR

class UserRole {
  <<enumeration>>
  ADMIN
  TEACHER
  STUDENT
  PARENT
}

class Student {
  +String id
  +String name
  +String rollNo
}

class AttendanceStatus {
  <<enumeration>>
  PRESENT
  ABSENT
  LEAVE
}

class AttendanceEntry {
  +Student student
  +AttendanceStatus status
  +String remarks
}

class ExamComponent {
  +String name
  +Int maxMarks
  +Int weightage
}

class Exam {
  +String id
  +String title
  +String type
  +String date
  +List~ExamComponent~ components
}

class GradeRange {
  +Int minPercent
  +Int maxPercent
  +String grade
}

class ComponentResult {
  +String componentName
  +Int obtainedMarks
  +Int maxMarks
  +Int weightage
}

class Result {
  +String examId
  +String examTitle
  +Student student
  +Int totalMarks
  +Int maxTotalMarks
  +Int percentage
  +String grade
  +List~ComponentResult~ componentResults
}

class NoticePriority {
  <<enumeration>>
  HIGH
  MEDIUM
  LOW
}

class Notice {
  +String id
  +String title
  +String description
  +String postedBy
  +String target
  +NoticePriority priority
  +String postedOn
}

class LeaveRequestStatus {
  <<enumeration>>
  PENDING
  APPROVED
  REJECTED
}

class LeaveRequest {
  +String id
  +Student student
  +String fromDate
  +String toDate
  +String reason
  +LeaveRequestStatus status
  +String reviewedBy
}

class SessionUser {
  +UserRole role
  +String name
  +String rollNo
  +String username
}

class AppSession {
  <<singleton>>
  +SessionUser currentUser
}

class FakeImsRepository {
  <<repository>>
  +getStudents()
  +createAttendanceSheet()
  +saveAttendance(entries)
  +createExam(title, type, date, components)
  +saveGradeRanges(examId, ranges)
  +publishResults(examId, marksByStudentId)
  +getPublishedResultsForStudent(studentId)
  +getPublishedResultsForParent(parentUsername)
  +getNotices()
  +postNotice(...)
  +createLeaveRequest(studentId, fromDate, toDate, reason)
  +getAllLeaveRequests()
  +updateLeaveRequestStatus(requestId, status, reviewerName)
}

class DashboardViewModel {
  +searchQuery
  +studentCount
  +latestNews
  +filteredModulesForRole(role)
}

class AttendanceViewModel {
  +entries
  +saveMessage
  +updateStatus(studentId, status)
  +updateRemarks(studentId, remarks)
  +saveAttendance()
}

class ExamsViewModel {
  +title
  +type
  +date
  +draftComponents
  +selectedExamId
  +gradeRanges
  +students
  +marksByStudentId
  +publishMessage
  +addComponent()
  +createExam()
  +selectExam(examId)
  +addGradeRange()
  +saveGradeRanges()
  +publishResults()
}

class ResultsViewModel {
  +results
  +message
  +loadResults(currentUser)
}

class NoticeBoardViewModel {
  +notices
  +title
  +description
  +target
  +priority
  +message
  +loadNotices()
  +postNotice(currentUser)
  +deleteNotice(noticeId)
}

class LeaveManagementViewModel {
  +requests
  +fromDate
  +toDate
  +reason
  +message
  +loadRequests(currentUser)
  +submitLeaveRequest(currentUser)
  +approveRequest(requestId, reviewer)
  +rejectRequest(requestId, reviewer)
}

class SettingsViewModel {
  +saveMessage
  +saveSettings()
}

class Screen {
  <<sealed>>
  Login
  Dashboard
  Attendance
  AttendanceReport
  Exams
  Results
  NoticeBoard
  LeaveManagement
  Settings
}

UserRole "1" <-- "many" SessionUser : role
AppSession --> SessionUser : stores

AttendanceEntry "*" --> "1" Student : for
Exam "1" *-- "1..*" ExamComponent : contains
Result "*" --> "1" Student : belongs to
Result "*" --> "1" Exam : for
Result "1" *-- "1..*" ComponentResult : details
Notice "*" --> "1" NoticePriority : priority
LeaveRequest "*" --> "1" LeaveRequestStatus : status

FakeImsRepository --> Student : stores list
FakeImsRepository --> AttendanceEntry : manages
FakeImsRepository --> Exam : manages
FakeImsRepository --> GradeRange : stores
FakeImsRepository --> Result : stores
FakeImsRepository --> Notice : stores
FakeImsRepository --> LeaveRequest : stores

DashboardViewModel --> FakeImsRepository : uses
AttendanceViewModel --> FakeImsRepository : uses
ExamsViewModel --> FakeImsRepository : uses
ResultsViewModel --> FakeImsRepository : uses
NoticeBoardViewModel --> FakeImsRepository : uses
LeaveManagementViewModel --> FakeImsRepository : uses
SettingsViewModel --> FakeImsRepository : uses

DashboardViewModel --> Screen : navigates
ResultsViewModel --> SessionUser : reads current user
NoticeBoardViewModel --> SessionUser : posts as
LeaveManagementViewModel --> SessionUser : reviews as
~~~

## 2. Responsibilities Table

| Class | Responsibility |
|---|---|
| DashboardViewModel | Filters quick modules by role and exposes dashboard state |
| AttendanceViewModel | Maintains attendance sheet updates and save state |
| ExamsViewModel | Manages manual exam setup, grade ranges, and result publishing |
| ResultsViewModel | Loads published results for student and parent roles |
| NoticeBoardViewModel | Handles posting, viewing, and deleting notices |
| LeaveManagementViewModel | Handles leave request submission and review workflow |
| SettingsViewModel | Saves application settings for the demo |
| FakeImsRepository | Stores all demo data in memory and simulates backend behavior |
| Student | Represents student identity and roll number |
| AttendanceEntry | Stores a student attendance status and remarks |
| Exam | Stores exam metadata and component list |
| ExamComponent | Stores manual component marks and weightage |
| GradeRange | Maps percentage ranges to letter grades |
| Result | Stores total marks, percentage, grade, and component breakdown |
| Notice | Stores notice board content and priority |
| LeaveRequest | Stores leave request dates, reason, and review status |
| SessionUser | Stores the currently logged-in user in memory |
| AppSession | Holds the active session user across screens |
| Screen | Defines navigation routes for the Compose app |

## 3. Dynamic Diagrams

### 3.1 Sequence Diagram - Student Admission

~~~mermaid
sequenceDiagram
actor Admin
participant UI as Admission UI
participant A as AdmissionService
participant ID as IdGenerator
participant R as StudentRepository
participant N as NotificationService

Admin->>UI: Fill customizable form
UI->>A: submitAdmission(formData)
A->>A: validateFields()
A->>ID: generateStudentId()
ID-->>A: newId
A->>R: saveStudent(newId, formData)
R-->>A: studentCreated
A->>N: sendAdmissionConfirmation(newId)
A-->>UI: success(newId)
UI-->>Admin: Show confirmation
~~~

### 3.2 Sequence Diagram - Mark Attendance

~~~mermaid
sequenceDiagram
actor Teacher
participant UI as Attendance UI
participant AS as AttendanceService
participant BR as BatchRepository
participant AR as AttendanceRepository

Teacher->>UI: Select batch and date
UI->>AS: startSession(batchId, date)
AS->>BR: getStudents(batchId)
BR-->>AS: studentList
AS-->>UI: showStudentList

Teacher->>UI: Mark present/absent + remarks
UI->>AS: submitRecords(records)
AS->>AR: saveSession()
AR-->>AS: sessionId
AS->>AR: saveRecords(sessionId, records)
AS-->>UI: attendanceSaved
UI-->>Teacher: Show saved message
~~~

### 3.3 Sequence Diagram - Fee Payment

~~~mermaid
sequenceDiagram
actor Student
participant UI as Fee UI
participant FS as FinanceService
participant IR as InvoiceRepository
participant PR as PaymentRepository
participant NS as NotificationService

Student->>UI: Open pending fees
UI->>FS: fetchPendingInvoices(studentId)
FS->>IR: getPending(studentId)
IR-->>FS: invoiceList
FS-->>UI: showInvoices

Student->>UI: Pay selected invoice
UI->>FS: makePayment(invoiceId, mode, amount)
FS->>PR: savePayment(invoiceId, amount, mode)
PR-->>FS: paymentSaved
FS->>IR: markPaid(invoiceId)
FS->>NS: sendPaymentReceipt(studentId)
FS-->>UI: paymentSuccess
UI-->>Student: Show receipt
~~~

### 3.4 State Diagram - Student Lifecycle

~~~mermaid
stateDiagram-v2
[*] --> Applicant
Applicant --> Verified : documentsValidated
Applicant --> Rejected : validationFailed
Verified --> Admitted : feePaid + seatAllocated
Admitted --> Active : classesStarted
Active --> OnLeave : approvedLeave
OnLeave --> Active : leaveCompleted
Active --> Inactive : prolongedAbsence/disciplinaryAction
Inactive --> Active : reinstated
Active --> Alumni : courseCompleted
Rejected --> [*]
Alumni --> [*]
~~~

## 4. Design Narrative and Analysis

The design is split into clear parts, so each module does one job.
UI, business logic, and data are separated, which made the structure easier to manage.
I kept dependencies simple by using services and repositories instead of tightly linking classes.
This helped keep coupling low and made future module changes easier.

## 5. Pattern and Anti-Pattern Analysis

Patterns used:
1. Repository Pattern: keeps database access separate from business logic.
2. Strategy Pattern: supports different exam grading styles like marks, GPA, and CCE.
3. Observer style updates: notifications and screen state react to events like result publish.

Anti-patterns avoided:
1. God Class: responsibilities are split across focused classes.
2. Spaghetti Code: flows are structured through services and ViewModels.
3. Hard-coded role logic everywhere: RBAC is centralized with role-permission mapping.

## 6. Reflection

Strongest points:
1. The model covers full IMS scope while still being modular.
2. Attendance and exam flow are practical and easy to explain in diagrams.

Weakest points:
1. Cross-module reporting is still basic and can be improved.
2. Permission rules may get complex later if roles grow too much.
