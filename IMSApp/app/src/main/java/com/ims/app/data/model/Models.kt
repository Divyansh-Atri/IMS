package com.ims.app.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.serialization.Serializable
import java.time.LocalDate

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
    val name: String = "",
    val rollNo: String = "",
    val batch: String = "",
    val phone: String = "",
    val email: String = "",
    val course: String = "",
    val enrolledDate: String = ""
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
    val title: String = "",
    val type: String = "",
    val date: String = "",
    val components: List<ExamComponent> = emptyList()
)

@Serializable
@IgnoreExtraProperties
data class GradeRange(
    val minPercent: Int = 0,
    val maxPercent: Int = 100,
    val grade: String = ""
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
    val examId: String = "",
    val examTitle: String = "",
    val student: Student = Student(),
    val totalMarks: Int = 0,
    val maxTotalMarks: Int = 0,
    val percentage: Int = 0,
    val grade: String = "",
    val componentResults: List<ComponentResult> = emptyList()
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
    val title: String = "",
    val description: String = "",
    val postedBy: String = "",
    val target: String = "",
    val priority: NoticePriority = NoticePriority.LOW,
    val postedOn: String = ""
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
    val student: Student = Student(),
    val fromDate: String = "",
    val toDate: String = "",
    val reason: String = "",
    val status: LeaveRequestStatus = LeaveRequestStatus.PENDING,
    val reviewedBy: String? = null
)

@Serializable
@IgnoreExtraProperties
data class DashboardNews(
    val id: String,
    val title: String,
    val postedOn: String,
    val category: String
)

@Serializable
@IgnoreExtraProperties
data class RegionSettings(
    val language: String = "English",
    val country: String = "India",
    val currency: String = "INR",
    val timeZone: String = "Asia/Kolkata"
)

@Serializable
@IgnoreExtraProperties
data class InstituteGeneralSettings(
    val gradingSystem: String = "Marks",
    val autoUniqueIdsEnabled: Boolean = true,
    val nextStudentSequence: Int = 1051
)

@Serializable
@IgnoreExtraProperties
data class SubjectItem(
    val id: String,
    val name: String,
    val isElective: Boolean = false
)

@Serializable
@IgnoreExtraProperties
data class CourseItem(
    val id: String,
    val name: String,
    val subjectIds: List<String> = emptyList()
)

@Serializable
@IgnoreExtraProperties
data class BatchItem(
    val id: String,
    val name: String,
    val courseId: String,
    val studentIds: List<String> = emptyList()
)

@Serializable
enum class AdmissionFieldType {
    TEXT,
    EMAIL,
    PHONE,
    DATE,
    SELECT,
    NUMBER,
    TEXTAREA,
    FILE,
    CHECKBOX
}

@Serializable
@IgnoreExtraProperties
data class AdmissionField(
    val id: String = "",
    val label: String = "",
    val type: AdmissionFieldType = AdmissionFieldType.TEXT,
    val required: Boolean = true,
    val options: List<String> = emptyList(),
    val placeholder: String = "",
    val validation: String = ""
)

@Serializable
@IgnoreExtraProperties
data class AdmissionFormTemplate(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val fields: List<AdmissionField> = emptyList(),
    val isActive: Boolean = true,
    val createdOn: String = ""
)

@Serializable
data class GuardianInfo(
    val name: String = "",
    val relationship: String = "",
    val phone: String = "",
    val email: String = "",
    val occupation: String = "",
    val isPrimary: Boolean = false
)

@Serializable
data class EmergencyContact(
    val name: String = "",
    val relationship: String = "",
    val phone: String = "",
    val address: String = ""
)

@Serializable
data class PreviousEducation(
    val schoolName: String = "",
    val board: String = "",
    val yearOfPassing: String = "",
    val percentage: String = "",
    val stream: String = ""
)

@Serializable
enum class AdmissionStatus {
    SUBMITTED,
    UNDER_REVIEW,
    REVIEWED,
    ADMITTED,
    REJECTED,
    WAITLISTED
}

@Serializable
@IgnoreExtraProperties
data class AdmissionSubmission(
    val id: String = "",
    val formId: String = "",
    val studentName: String = "",
    val values: Map<String, String> = emptyMap(),
    val guardians: List<GuardianInfo> = emptyList(),
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val previousEducation: List<PreviousEducation> = emptyList(),
    val photoUrl: String = "",
    val uniqueStudentId: String = "",
    val submittedOn: String = "",
    val reviewedOn: String = "",
    val reviewedBy: String = "",
    val rejectionReason: String = "",
    val status: AdmissionStatus = AdmissionStatus.SUBMITTED,
    val adminNotes: String = ""
)

@Serializable
enum class SmsAudience {
    ALL,
    SINGLE_ROLL,
    CATEGORY,
    BATCH
}

@Serializable
@IgnoreExtraProperties
data class SmsAlert(
    val id: String = "",
    val audience: SmsAudience = SmsAudience.ALL,
    val audienceValue: String = "",
    val message: String = "",
    val sentOn: String = "",
    val recipientsCount: Int = 0
)

@Serializable
@IgnoreExtraProperties
data class StudentCategory(
    val id: String,
    val name: String,
    val description: String,
    val studentIds: List<String> = emptyList()
)

@Serializable
enum class GraduationStatus {
    IN_PROGRESS,
    ELIGIBLE,
    GRADUATED
}

@Serializable
@IgnoreExtraProperties
data class GraduationRecord(
    val id: String,
    val studentId: String,
    val requiredCredits: Int,
    val earnedCredits: Int,
    val status: GraduationStatus,
    val convocationDate: String? = null
)

@Serializable
data class TimeTableEntry(
    val id: String,
    val subject: String,
    val teacher: String,
    val className: String,
    val dayOfWeek: String,
    val startTime: String,
    val endTime: String,
    val createdAt: String = LocalDate.now().toString()
)
