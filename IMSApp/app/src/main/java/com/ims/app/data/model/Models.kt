package com.ims.app.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    ADMIN,
    TEACHER,
    STUDENT,
    PARENT
}

@Serializable
@IgnoreExtraProperties
data class AppUser(
    @DocumentId
    val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "STUDENT",
    val rollNo: String? = null,
    val phone: String? = null,
    val photoUrl: String? = null,
    val active: Boolean = true,
    val createdAt: Long = 0L
)

@Serializable
@IgnoreExtraProperties
data class Student(
    @DocumentId
    val id: String = "",
    val name: String,
    val rollNo: String
)

@Serializable
enum class AttendanceStatus {
    PRESENT,
    ABSENT,
    LEAVE
}

@Serializable
@IgnoreExtraProperties
data class AttendanceEntry(
    @DocumentId
    val id: String = "",
    val student: Student,
    val status: AttendanceStatus = AttendanceStatus.PRESENT,
    val remarks: String = ""
)

@Serializable
@IgnoreExtraProperties
data class SubjectAttendanceSummary(
    val subject: String,
    val presentCount: Int = 0,
    val absentCount: Int = 0,
    val leaveCount: Int = 0,
    val totalSessions: Int = 0,
    val attendancePercentage: Int = 0,
    val status: AttendanceStatus = AttendanceStatus.ABSENT
)

@Serializable
@IgnoreExtraProperties
data class ExamComponent(
    val name: String,
    val maxMarks: Int,
    val weightage: Int
)

@Serializable
@IgnoreExtraProperties
data class Exam(
    @DocumentId
    val id: String = "",
    val title: String,
    val type: String,
    val date: String,
    val components: List<ExamComponent> = emptyList()
)

@Serializable
@IgnoreExtraProperties
data class GradeRange(
    val minPercent: Int,
    val maxPercent: Int,
    val grade: String
)

@Serializable
@IgnoreExtraProperties
data class ComponentResult(
    val componentName: String,
    val obtainedMarks: Int,
    val maxMarks: Int,
    val weightage: Int
)

@Serializable
@IgnoreExtraProperties
data class Result(
    @DocumentId
    val id: String = "",
    val examId: String,
    val examTitle: String,
    val student: Student,
    val totalMarks: Int,
    val maxTotalMarks: Int,
    val percentage: Int,
    val grade: String,
    val componentResults: List<ComponentResult>
)

@Serializable
enum class NoticePriority {
    HIGH,
    MEDIUM,
    LOW
}

@Serializable
@IgnoreExtraProperties
data class Notice(
    @DocumentId
    val id: String = "",
    val title: String,
    val description: String,
    val postedBy: String,
    val target: String,
    val priority: NoticePriority,
    val postedOn: String
)

@Serializable
@IgnoreExtraProperties
enum class LeaveRequestStatus {
    PENDING,
    APPROVED,
    REJECTED
}

@Serializable
@IgnoreExtraProperties
data class LeaveRequest(
    @DocumentId
    val id: String = "",
    val student: Student,
    val fromDate: String,
    val toDate: String,
    val reason: String,
    val status: LeaveRequestStatus = LeaveRequestStatus.PENDING,
    val reviewedBy: String? = null
)
