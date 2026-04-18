package com.ims.app.data.model

enum class UserRole {
    ADMIN,
    TEACHER,
    STUDENT,
    PARENT
}

data class Student(
    val id: String,
    val name: String,
    val rollNo: String
)

enum class AttendanceStatus {
    PRESENT,
    ABSENT,
    LEAVE
}

data class AttendanceEntry(
    val student: Student,
    val status: AttendanceStatus = AttendanceStatus.PRESENT,
    val remarks: String = ""
)

data class ExamComponent(
    val name: String,
    val maxMarks: Int,
    val weightage: Int
)

data class Exam(
    val id: String,
    val title: String,
    val type: String,
    val date: String,
    val components: List<ExamComponent> = emptyList()
)

data class GradeRange(
    val minPercent: Int,
    val maxPercent: Int,
    val grade: String
)

data class ComponentResult(
    val componentName: String,
    val obtainedMarks: Int,
    val maxMarks: Int,
    val weightage: Int
)

data class Result(
    val examId: String,
    val examTitle: String,
    val student: Student,
    val totalMarks: Int,
    val maxTotalMarks: Int,
    val percentage: Int,
    val grade: String,
    val componentResults: List<ComponentResult>
)

enum class NoticePriority {
    HIGH,
    MEDIUM,
    LOW
}

data class Notice(
    val id: String,
    val title: String,
    val description: String,
    val postedBy: String,
    val target: String,
    val priority: NoticePriority,
    val postedOn: String
)

enum class LeaveRequestStatus {
    PENDING,
    APPROVED,
    REJECTED
}

data class LeaveRequest(
    val id: String,
    val student: Student,
    val fromDate: String,
    val toDate: String,
    val reason: String,
    val status: LeaveRequestStatus = LeaveRequestStatus.PENDING,
    val reviewedBy: String? = null
)
