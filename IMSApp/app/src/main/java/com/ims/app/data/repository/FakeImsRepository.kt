package com.ims.app.data.repository

import android.content.Context
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.gson.Gson
import com.ims.app.data.model.AttendanceEntry
import com.ims.app.data.model.AttendanceStatus
import com.ims.app.data.model.BatchItem
import com.ims.app.data.model.CourseItem
import com.ims.app.data.model.ComponentResult
import com.ims.app.data.model.DashboardNews
import com.ims.app.data.model.Exam
import com.ims.app.data.model.ExamComponent
import com.ims.app.data.model.GradeRange
import com.ims.app.data.model.GraduationRecord
import com.ims.app.data.model.GraduationStatus
import com.ims.app.data.model.InstituteGeneralSettings
import com.ims.app.data.model.LeaveRequest
import com.ims.app.data.model.LeaveRequestStatus
import com.ims.app.data.model.RegionSettings
import com.ims.app.data.model.Notice
import com.ims.app.data.model.NoticePriority
import com.ims.app.data.model.Result
import com.ims.app.data.model.SmsAlert
import com.ims.app.data.model.SmsAudience
import com.ims.app.data.model.Student
import com.ims.app.data.model.StudentCategory
import com.ims.app.data.model.SubjectItem
import com.ims.app.data.model.SubjectAttendanceSummary
import com.ims.app.data.model.AdmissionFormTemplate
import com.ims.app.data.model.TimeTableEntry
import com.ims.app.data.model.AdmissionSubmission
import com.ims.app.data.model.AdmissionField
import com.ims.app.data.model.AdmissionFieldType
import com.ims.app.data.model.AdmissionStatus
import com.ims.app.data.model.GuardianInfo
import com.ims.app.data.model.EmergencyContact
import com.ims.app.data.model.PreviousEducation
import com.ims.app.data.remote.FirebaseRuntime
import org.json.JSONArray
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class FakeImsRepository {
    private data class AttendanceCounter(
        val presentCount: Int = 0,
        val absentCount: Int = 0,
        val leaveCount: Int = 0,
        val totalSessions: Int = 0
    )

    private val gson = Gson()

    private val localPrefs by lazy {
        FirebaseRuntime.appContext?.getSharedPreferences(LOCAL_PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val firebasePayloadRef: DocumentReference? = if (FirebaseRuntime.isConfigured) {
        FirebaseFirestore.getInstance()
            .collection("ims_state")
            .document("payload")
    } else {
        null
    }

    private val studentsJson = """
        [
          {"name": "Aarav Sharma", "roll_no": "2024111001"},
          {"name": "Vivaan Verma", "roll_no": "2024111002"},
          {"name": "Aditya Singh", "roll_no": "2024111003"},
          {"name": "Ishaan Gupta", "roll_no": "2024111004"},
          {"name": "Rohan Yadav", "roll_no": "2024111005"},
          {"name": "Siddharth Jain", "roll_no": "2024111006"},
          {"name": "Kunal Mishra", "roll_no": "2024111007"},
          {"name": "Pranav Tiwari", "roll_no": "2024111008"},
          {"name": "Manav Srivastava", "roll_no": "2024111009"},
          {"name": "Harsh Vashisht", "roll_no": "2024111010"},
          {"name": "Rahul Kumar", "roll_no": "2024111011"},
          {"name": "Nitin Choudhary", "roll_no": "2024111012"},
          {"name": "Deepak Chauhan", "roll_no": "2024111013"},
          {"name": "Ankit Tripathi", "roll_no": "2024111014"},
          {"name": "Mohit Saxena", "roll_no": "2024111015"},
          {"name": "Kartik Agrawal", "roll_no": "2024111016"},
          {"name": "Abhishek Pandey", "roll_no": "2024111017"},
          {"name": "Yash Thakur", "roll_no": "2024111018"},
          {"name": "Akash Dubey", "roll_no": "2024111019"},
          {"name": "Saurabh Bansal", "roll_no": "2024111020"},
          {"name": "Ananya Sharma", "roll_no": "2024111021"},
          {"name": "Diya Patel", "roll_no": "2024111022"},
          {"name": "Kavya Singh", "roll_no": "2024111023"},
          {"name": "Pooja Verma", "roll_no": "2024111024"},
          {"name": "Sneha Gupta", "roll_no": "2024111025"},
          {"name": "Neha Yadav", "roll_no": "2024111026"},
          {"name": "Aditi Mishra", "roll_no": "2024111027"},
          {"name": "Priya Jain", "roll_no": "2024111028"},
          {"name": "Riya Srivastava", "roll_no": "2024111029"},
          {"name": "Nandini Tiwari", "roll_no": "2024111030"},
          {"name": "Meera Saxena", "roll_no": "2024111031"},
          {"name": "Isha Tripathi", "roll_no": "2024111032"},
          {"name": "Shreya Agrawal", "roll_no": "2024111033"},
          {"name": "Muskan Chauhan", "roll_no": "2024111034"},
          {"name": "Palak Dubey", "roll_no": "2024111035"},
          {"name": "Tanvi Bansal", "roll_no": "2024111036"},
          {"name": "Ritika Thakur", "roll_no": "2024111037"},
          {"name": "Sanya Vashisht", "roll_no": "2024111038"},
          {"name": "Bhavya Choudhary", "roll_no": "2024111039"},
          {"name": "Komal Pandey", "roll_no": "2024111040"},
          {"name": "Lakshya Rastogi", "roll_no": "2024111041"},
          {"name": "Devansh Nigam", "roll_no": "2024111042"},
          {"name": "Tarun Khatri", "roll_no": "2024111043"},
          {"name": "Gaurav Joshi", "roll_no": "2024111044"},
          {"name": "Himanshu Rawat", "roll_no": "2024111045"},
          {"name": "Sakshi Bhardwaj", "roll_no": "2024111046"},
          {"name": "Pragya Kaushik", "roll_no": "2024111047"},
          {"name": "Vaishnavi Saini", "roll_no": "2024111048"},
          {"name": "Simran Narang", "roll_no": "2024111049"},
          {"name": "Radhika Malhotra", "roll_no": "2024111050"}
        ]
    """.trimIndent()

    private val parentStudentMap: Map<String, String> by lazy {
        InMemoryState.students.take(10).associate { student ->
            "parent${student.id}" to student.id
        }
    }

    private object InMemoryState {
        var attendanceSheet: List<AttendanceEntry>? = null
        val subjectAttendanceStatsBySubject = mutableMapOf<String, MutableMap<String, AttendanceCounter>>()
        val exams = mutableListOf<Exam>()
        val gradeRangesByExamId = mutableMapOf<String, List<GradeRange>>()
        val publishedResultsByExamId = mutableMapOf<String, List<Result>>()
        val notices = mutableListOf<Notice>()
        val leaveRequests = mutableListOf<LeaveRequest>()
        var regionSettings = RegionSettings()
        var generalSettings = InstituteGeneralSettings()
        val subjects = mutableListOf<SubjectItem>()
        val courses = mutableListOf<CourseItem>()
        val batches = mutableListOf<BatchItem>()
        val admissionForms = mutableListOf<AdmissionFormTemplate>()
        val admissionSubmissions = mutableListOf<AdmissionSubmission>()
        val smsAlerts = mutableListOf<SmsAlert>()
        val studentCategories = mutableListOf<StudentCategory>()
        val graduationRecords = mutableListOf<GraduationRecord>()
        val dashboardNews = mutableListOf<DashboardNews>()
        val timeTableEntries = mutableListOf<TimeTableEntry>()
        val students = mutableListOf<Student>()
    }

    // Private alias to avoid JVM signature clash with getStudents() public method
    private fun studentsRef() = InMemoryState.students

    private data class PersistedState(
        val attendanceSheet: List<AttendanceEntry>? = null,
        val subjectAttendanceStatsBySubject: Map<String, Map<String, AttendanceCounter>> = emptyMap(),
        val exams: List<Exam> = emptyList(),
        val gradeRangesByExamId: Map<String, List<GradeRange>> = emptyMap(),
        val publishedResultsByExamId: Map<String, List<Result>> = emptyMap(),
        val notices: List<Notice> = emptyList(),
        val leaveRequests: List<LeaveRequest> = emptyList(),
        val regionSettings: RegionSettings = RegionSettings(),
        val generalSettings: InstituteGeneralSettings = InstituteGeneralSettings(),
        val subjects: List<SubjectItem> = emptyList(),
        val courses: List<CourseItem> = emptyList(),
        val batches: List<BatchItem> = emptyList(),
        val admissionForms: List<AdmissionFormTemplate> = emptyList(),
        val admissionSubmissions: List<AdmissionSubmission> = emptyList(),
        val smsAlerts: List<SmsAlert> = emptyList(),
        val studentCategories: List<StudentCategory> = emptyList(),
        val graduationRecords: List<GraduationRecord> = emptyList(),
        val dashboardNews: List<DashboardNews> = emptyList(),
        val timeTableEntries: List<TimeTableEntry> = emptyList()
    )

    companion object {
        private val SUBJECTS = listOf("Data Structures", "Operating Systems", "Computer Networks", "Mobile Development", "Cloud Foundations")
        private const val LOCAL_PREFS_NAME = "ims_state_cache"
        private const val LOCAL_PAYLOAD_KEY = "payload"
        private val stateLock = Any()
        @Volatile
        private var hydratedOnce = false
        @Volatile
        private var firestoreListener: ListenerRegistration? = null
    }

    init {
        registerFirestoreListener()
        hydrateStateFromFirebaseIfNeeded()

        if (InMemoryState.students.isEmpty()) {
            InMemoryState.students += parseStudents(studentsJson)
        }

        if (InMemoryState.exams.isEmpty()) {
            InMemoryState.exams += listOf(
                Exam(
                    id = "EX101",
                    title = "Mid-Semester Exam",
                    type = "CS Batch A",
                    date = "2026-04-25",
                    components = listOf(ExamComponent("Theory", 100, 100))
                ),
                Exam(
                    id = "EX102",
                    title = "Unit Test - Operating Systems",
                    type = "CS Batch A",
                    date = "2026-05-02",
                    components = listOf(ExamComponent("Operating Systems", 50, 100))
                ),
                Exam(
                    id = "EX103",
                    title = "Final - Cloud Foundations",
                    type = "AI Batch B",
                    date = "2026-05-10",
                    components = listOf(ExamComponent("Cloud Foundations", 100, 100))
                ),
                Exam(
                    id = "EX104",
                    title = "Lab Practical - Data Structures",
                    type = "CS Batch A",
                    date = "2026-03-18",
                    components = listOf(ExamComponent("Lab", 30, 100))
                )
            )
            persistState()
        }

        if (InMemoryState.notices.isEmpty()) {
            InMemoryState.notices += listOf(
                Notice(
                    id = "N1",
                    title = "Orientation Seminar",
                    description = "All first-year students report to auditorium at 10:00 AM tomorrow.",
                    postedBy = "Admin",
                    target = "All",
                    priority = NoticePriority.HIGH,
                    postedOn = "2026-04-15"
                ),
                Notice(
                    id = "N2",
                    title = "Lab Safety Checklist",
                    description = "Bring lab coat and identity card for practical sessions this week.",
                    postedBy = "Teacher",
                    target = "Students",
                    priority = NoticePriority.MEDIUM,
                    postedOn = "2026-04-16"
                )
            )
            persistState()
        }

        if (InMemoryState.dashboardNews.isEmpty()) {
            InMemoryState.dashboardNews += listOf(
                DashboardNews("NEWS1", "Mid-term schedule uploaded", "2026-04-15", "Academics"),
                DashboardNews("NEWS2", "Attendance freeze on Friday", "2026-04-16", "Attendance"),
                DashboardNews("NEWS3", "Internal marks review window open", "2026-04-17", "Results"),
                DashboardNews("NEWS4", "Lab evaluation slots updated", "2026-04-18", "Exams")
            )
            persistState()
        }

        if (InMemoryState.timeTableEntries.isEmpty()) {
            InMemoryState.timeTableEntries += listOf(
                TimeTableEntry("TT1", "Data Structures", "Dr. Smith", "CS Batch A", "Monday", "09:00", "10:00"),
                TimeTableEntry("TT2", "Operating Systems", "Prof. Johnson", "CS Batch A", "Monday", "10:30", "11:30"),
                TimeTableEntry("TT3", "Computer Networks", "Dr. Brown", "CS Batch A", "Tuesday", "09:00", "10:00"),
                TimeTableEntry("TT4", "Mobile Development", "Prof. Davis", "CS Batch A", "Wednesday", "14:00", "15:00"),
                TimeTableEntry("TT5", "Cloud Foundations", "Dr. Wilson", "AI Batch B", "Thursday", "11:00", "12:00"),
                TimeTableEntry("TT6", "Data Structures", "Dr. Smith", "AI Batch B", "Tuesday", "09:00", "10:00"),
                TimeTableEntry("TT7", "Computer Networks", "Dr. Brown", "AI Batch B", "Wednesday", "10:30", "11:30")
            )
            persistState()
        }

        if (InMemoryState.subjects.isEmpty()) {
            InMemoryState.subjects += listOf(
                SubjectItem(id = "SUB1", name = "Data Structures", isElective = false),
                SubjectItem(id = "SUB2", name = "Operating Systems", isElective = false),
                SubjectItem(id = "SUB3", name = "Computer Networks", isElective = false),
                SubjectItem(id = "SUB4", name = "Mobile Development", isElective = true),
                SubjectItem(id = "SUB5", name = "Cloud Foundations", isElective = true)
            )
            persistState()
        }

        if (InMemoryState.courses.isEmpty()) {
            InMemoryState.courses += listOf(
                CourseItem(id = "CR1", name = "B.Tech CSE", subjectIds = listOf("SUB1", "SUB2", "SUB3", "SUB4")),
                CourseItem(id = "CR2", name = "B.Tech AI", subjectIds = listOf("SUB1", "SUB3", "SUB5"))
            )
            persistState()
        }

        if (InMemoryState.batches.isEmpty()) {
            val csStudents = studentsRef().take(25).map { it.id }
            val aiStudents = studentsRef().drop(25).take(25).map { it.id }
            InMemoryState.batches += listOf(
                BatchItem(id = "BT1", name = "CS Batch A", courseId = "CR1", studentIds = csStudents),
                BatchItem(id = "BT2", name = "AI Batch B", courseId = "CR2", studentIds = aiStudents)
            )
            persistState()
        }

        if (InMemoryState.admissionForms.isEmpty()) {
            InMemoryState.admissionForms += AdmissionFormTemplate(
                id = "AF1",
                title = "Comprehensive Undergraduate Admission",
                description = "Complete admission form with all required information for undergraduate programs",
                fields = listOf(
                    AdmissionField(id = "full_name", label = "Full Name", type = AdmissionFieldType.TEXT, required = true, placeholder = "Enter your full name"),
                    AdmissionField(id = "email", label = "Email", type = AdmissionFieldType.EMAIL, required = true, placeholder = "your.email@example.com"),
                    AdmissionField(id = "phone", label = "Phone", type = AdmissionFieldType.PHONE, required = true, placeholder = "+91 9876543210"),
                    AdmissionField(id = "dob", label = "Date of Birth", type = AdmissionFieldType.DATE, required = true),
                    AdmissionField(id = "address", label = "Address", type = AdmissionFieldType.TEXTAREA, required = true, placeholder = "Complete residential address"),
                    AdmissionField(id = "city", label = "City", type = AdmissionFieldType.TEXT, required = true),
                    AdmissionField(id = "pincode", label = "Pincode", type = AdmissionFieldType.NUMBER, required = true, placeholder = "6 digits"),
                    AdmissionField(id = "program", label = "Preferred Program", type = AdmissionFieldType.SELECT, required = true, options = listOf("B.Tech CSE", "B.Tech AI", "B.Tech ECE", "B.Tech ME")),
                    AdmissionField(id = "category", label = "Category", type = AdmissionFieldType.SELECT, required = true, options = listOf("General", "OBC", "SC", "ST", "EWS")),
                    AdmissionField(id = "nationality", label = "Nationality", type = AdmissionFieldType.TEXT, required = true, placeholder = "Indian"),
                    AdmissionField(id = "blood_group", label = "Blood Group", type = AdmissionFieldType.SELECT, required = false, options = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"))
                )
            )
            persistState()
        }

        if (InMemoryState.studentCategories.isEmpty()) {
            InMemoryState.studentCategories += listOf(
                StudentCategory(id = "CAT1", name = "Merit", description = "Students with > 85% aggregate", studentIds = studentsRef().take(8).map { it.id }),
                StudentCategory(id = "CAT2", name = "Sports", description = "Students in institute sports squads", studentIds = studentsRef().slice(8..14).map { it.id })
            )
            persistState()
        }

        if (InMemoryState.graduationRecords.isEmpty()) {
            InMemoryState.graduationRecords += studentsRef().mapIndexed { index, student ->
                val credits = 110 + (index % 35)
                val status = when {
                    credits >= 140 -> GraduationStatus.GRADUATED
                    credits >= 125 -> GraduationStatus.ELIGIBLE
                    else -> GraduationStatus.IN_PROGRESS
                }
                GraduationRecord(
                    id = "GR${student.id}",
                    studentId = student.id,
                    requiredCredits = 140,
                    earnedCredits = credits,
                    status = status,
                    convocationDate = if (status == GraduationStatus.GRADUATED) "2026-06-30" else null
                )
            }
            persistState()
        }
    }

    private fun registerFirestoreListener() {
        if (!FirebaseRuntime.isConfigured || firebasePayloadRef == null || firestoreListener != null) return

        synchronized(stateLock) {
            if (firestoreListener != null || firebasePayloadRef == null) return

            firestoreListener = firebasePayloadRef.addSnapshotListener { snapshot, _ ->
                val payload = snapshot?.getString("payload") ?: return@addSnapshotListener
                val parsed = runCatching { gson.fromJson(payload, PersistedState::class.java) }.getOrNull() ?: return@addSnapshotListener
                applyPersistedState(parsed)
            }
        }
    }

    private fun applyPersistedState(parsed: PersistedState) {
        synchronized(stateLock) {
            InMemoryState.attendanceSheet = parsed.attendanceSheet
            InMemoryState.subjectAttendanceStatsBySubject.clear()
            parsed.subjectAttendanceStatsBySubject.forEach { (subject, studentStats) ->
                InMemoryState.subjectAttendanceStatsBySubject[subject] = studentStats.toMutableMap()
            }
            InMemoryState.exams.clear()
            InMemoryState.exams += parsed.exams

            InMemoryState.gradeRangesByExamId.clear()
            InMemoryState.gradeRangesByExamId.putAll(parsed.gradeRangesByExamId)

            InMemoryState.publishedResultsByExamId.clear()
            InMemoryState.publishedResultsByExamId.putAll(parsed.publishedResultsByExamId)

            InMemoryState.notices.clear()
            InMemoryState.notices += parsed.notices

            InMemoryState.leaveRequests.clear()
            InMemoryState.leaveRequests += parsed.leaveRequests

            InMemoryState.regionSettings = parsed.regionSettings
            InMemoryState.generalSettings = parsed.generalSettings

            InMemoryState.subjects.clear()
            InMemoryState.subjects += parsed.subjects

            InMemoryState.courses.clear()
            InMemoryState.courses += parsed.courses

            InMemoryState.batches.clear()
            InMemoryState.batches += parsed.batches

            InMemoryState.admissionForms.clear()
            InMemoryState.admissionForms += parsed.admissionForms

            InMemoryState.admissionSubmissions.clear()
            InMemoryState.admissionSubmissions += parsed.admissionSubmissions

            InMemoryState.smsAlerts.clear()
            InMemoryState.smsAlerts += parsed.smsAlerts

            InMemoryState.studentCategories.clear()
            InMemoryState.studentCategories += parsed.studentCategories

            InMemoryState.graduationRecords.clear()
            InMemoryState.graduationRecords += parsed.graduationRecords

            InMemoryState.dashboardNews.clear()
            InMemoryState.dashboardNews += parsed.dashboardNews

            InMemoryState.timeTableEntries.clear()
            InMemoryState.timeTableEntries += parsed.timeTableEntries
        }
    }

    private fun hydrateStateFromFirebaseIfNeeded() {
        if (hydratedOnce) return
        val payloadRef = firebasePayloadRef

        synchronized(stateLock) {
            if (hydratedOnce) return

            val localPayload = localPrefs?.getString(LOCAL_PAYLOAD_KEY, null)
            if (!localPayload.isNullOrBlank()) {
                val parsedLocal = runCatching { gson.fromJson(localPayload, PersistedState::class.java) }.getOrNull()
                if (parsedLocal != null) {
                    applyPersistedState(parsedLocal)
                }
            }

            val payload = if (FirebaseRuntime.isConfigured && payloadRef != null) {
                runCatching {
                    val snapshot = Tasks.await(payloadRef.get(), 1200, TimeUnit.MILLISECONDS)
                    snapshot.getString("payload")
                }.getOrNull()
            } else {
                null
            }

            if (!payload.isNullOrBlank()) {
                val parsed = runCatching { gson.fromJson(payload, PersistedState::class.java) }.getOrNull()
                if (parsed != null) {
                    applyPersistedState(parsed)
                }
            }

            hydratedOnce = true
        }
    }

    private fun persistState() {
        synchronized(stateLock) {
            val snapshot = PersistedState(
                attendanceSheet = InMemoryState.attendanceSheet,
                subjectAttendanceStatsBySubject = InMemoryState.subjectAttendanceStatsBySubject,
                exams = InMemoryState.exams.toList(),
                gradeRangesByExamId = InMemoryState.gradeRangesByExamId.toMap(),
                publishedResultsByExamId = InMemoryState.publishedResultsByExamId.toMap(),
                notices = InMemoryState.notices.toList(),
                leaveRequests = InMemoryState.leaveRequests.toList(),
                regionSettings = InMemoryState.regionSettings,
                generalSettings = InMemoryState.generalSettings,
                subjects = InMemoryState.subjects.toList(),
                courses = InMemoryState.courses.toList(),
                batches = InMemoryState.batches.toList(),
                admissionForms = InMemoryState.admissionForms.toList(),
                admissionSubmissions = InMemoryState.admissionSubmissions.toList(),
                smsAlerts = InMemoryState.smsAlerts.toList(),
                studentCategories = InMemoryState.studentCategories.toList(),
                graduationRecords = InMemoryState.graduationRecords.toList(),
                dashboardNews = InMemoryState.dashboardNews.toList(),
                timeTableEntries = InMemoryState.timeTableEntries.toList()
            )
            runCatching {
                val payload = gson.toJson(snapshot)
                localPrefs?.edit()?.putString(LOCAL_PAYLOAD_KEY, payload)?.apply()
                firebasePayloadRef?.let { ref ->
                    Tasks.await(ref.set(mapOf("payload" to payload)), 1200, TimeUnit.MILLISECONDS)
                }
            }
        }
    }

    fun getLatestNews(): List<String> {
        val newsItems = InMemoryState.dashboardNews
            .sortedByDescending { it.postedOn }
            .map { it.postedOn to it.title }
        val smsItems = InMemoryState.smsAlerts
            .sortedByDescending { it.sentOn }
            .map { it.sentOn to "📩 SMS (${it.audience.name}): ${it.message}" }
        return (newsItems + smsItems)
            .sortedByDescending { it.first }
            .map { it.second }
    }

    fun getDashboardNews(): List<DashboardNews> = InMemoryState.dashboardNews
        .sortedByDescending { it.postedOn }

    fun addDashboardNews(title: String, category: String, postedOn: String = LocalDate.now().toString()): DashboardNews {
        val news = DashboardNews(
            id = "NEWS${InMemoryState.dashboardNews.size + 1}",
            title = title.trim(),
            postedOn = postedOn,
            category = category.trim().ifBlank { "General" }
        )
        InMemoryState.dashboardNews += news
        persistState()
        return news
    }

    fun deleteDashboardNews(newsId: String) {
        InMemoryState.dashboardNews.removeAll { it.id == newsId }
        persistState()
    }

    fun getStudents(): List<Student> = InMemoryState.students.toList()

    fun findStudentByNameAndRoll(name: String, rollNo: String): Student? {
        return studentsRef().firstOrNull {
            it.name.equals(name.trim(), ignoreCase = true) && it.rollNo == rollNo.trim()
        }
    }

    fun findStudentById(studentId: String): Student? = studentsRef().firstOrNull { it.id == studentId }

    fun getParentMappedStudent(parentUsername: String): Student? {
        val studentId = parentStudentMap[parentUsername.trim().lowercase()] ?: return null
        return findStudentById(studentId)
    }

    fun addStudent(student: Student) {
        InMemoryState.students += student
        persistState()
    }

    fun addStudentToBatch(student: Student, batchId: String): Student? {
        val batchIndex = InMemoryState.batches.indexOfFirst { it.id == batchId }
        if (batchIndex == -1) return null

        val batch = InMemoryState.batches[batchIndex]
        val courseName = InMemoryState.courses.firstOrNull { it.id == batch.courseId }?.name.orEmpty()
        val normalizedStudent = student.copy(batch = batch.name, course = courseName)

        InMemoryState.students += normalizedStudent
        InMemoryState.batches[batchIndex] = batch.copy(studentIds = (batch.studentIds + normalizedStudent.id).distinct())
        persistState()
        return normalizedStudent
    }

    fun findStudentByRollNo(rollNo: String): Student? {
        return studentsRef().firstOrNull { it.rollNo.equals(rollNo.trim(), ignoreCase = true) }
    }

    fun getStudentsByBatch(batch: String): List<Student> {
        return studentsRef().filter { it.batch.equals(batch.trim(), ignoreCase = true) }
    }

    fun getStudentsByCourse(course: String): List<Student> {
        return studentsRef().filter { it.course.equals(course.trim(), ignoreCase = true) }
    }

    fun getCourseById(courseId: String): CourseItem? = InMemoryState.courses.firstOrNull { it.id == courseId }

    fun getBatchById(batchId: String): BatchItem? = InMemoryState.batches.firstOrNull { it.id == batchId }

    fun createAttendanceSheet(): List<AttendanceEntry> {
        val existing = InMemoryState.attendanceSheet
        if (existing != null) {
            val normalized = normalizeAttendanceEntries(existing)
            InMemoryState.attendanceSheet = normalized
            return normalized
        }

        val initialized = studentsRef().map { AttendanceEntry(student = it) }
        InMemoryState.attendanceSheet = initialized
        persistState()
        return initialized
    }

    fun updateAttendanceSheet(entries: List<AttendanceEntry>) {
        InMemoryState.attendanceSheet = normalizeAttendanceEntries(entries)
        persistState()
    }

    fun getAttendanceSheet(): List<AttendanceEntry> {
        val current = InMemoryState.attendanceSheet ?: return createAttendanceSheet()
        val normalized = normalizeAttendanceEntries(current)
        if (normalized.size != current.size || normalized != current) {
            InMemoryState.attendanceSheet = normalized
            persistState()
        }
        return normalized
    }

    fun saveAttendance(entries: List<AttendanceEntry>, subject: String = "DSA"): String {
        val normalized = normalizeAttendanceEntries(entries)
        InMemoryState.attendanceSheet = normalized
        upsertSubjectAttendanceStats(subject, normalized)
        persistState()
        val absentCount = normalized.count { it.status == AttendanceStatus.ABSENT }
        return "Attendance saved for $subject (${normalized.size} students, $absentCount absent)."
    }

    fun getSubjectAttendanceForStudent(studentId: String, subjects: List<String> = SUBJECTS): List<SubjectAttendanceSummary> {
        return subjects.map { subject ->
            val stats = InMemoryState.subjectAttendanceStatsBySubject[subject]?.get(studentId) ?: AttendanceCounter()
            val percentage = if (stats.totalSessions == 0) 0 else (stats.presentCount * 100 / stats.totalSessions)
            val status = when {
                stats.totalSessions == 0 -> AttendanceStatus.ABSENT
                percentage >= 75 -> AttendanceStatus.PRESENT
                percentage >= 60 -> AttendanceStatus.LEAVE
                else -> AttendanceStatus.ABSENT
            }

            SubjectAttendanceSummary(
                subject = subject,
                presentCount = stats.presentCount,
                absentCount = stats.absentCount,
                leaveCount = stats.leaveCount,
                totalSessions = stats.totalSessions,
                attendancePercentage = percentage,
                status = status
            )
        }
    }

    private fun upsertSubjectAttendanceStats(subject: String, entries: List<AttendanceEntry>) {
        val key = subject.trim().ifBlank { "DSA" }
        val subjectMap = InMemoryState.subjectAttendanceStatsBySubject.getOrPut(key) { mutableMapOf() }

        entries.forEach { entry ->
            val previous = subjectMap[entry.student.id] ?: AttendanceCounter()
            val updated = when (entry.status) {
                AttendanceStatus.PRESENT -> previous.copy(
                    presentCount = previous.presentCount + 1,
                    totalSessions = previous.totalSessions + 1
                )
                AttendanceStatus.ABSENT -> previous.copy(
                    absentCount = previous.absentCount + 1,
                    totalSessions = previous.totalSessions + 1
                )
                AttendanceStatus.LEAVE -> previous.copy(
                    leaveCount = previous.leaveCount + 1,
                    totalSessions = previous.totalSessions + 1
                )
            }
            subjectMap[entry.student.id] = updated
        }
    }

    private fun normalizeAttendanceEntries(entries: List<AttendanceEntry>): List<AttendanceEntry> {
        val byStudentId = entries.associateBy { it.student.id }
        return studentsRef().map { student ->
            val existing = byStudentId[student.id]
            if (existing != null) {
                existing.copy(student = student)
            } else {
                AttendanceEntry(student = student)
            }
        }
    }

    fun createExam(title: String, type: String, date: String, components: List<ExamComponent>): Exam {
        val exam = Exam(
            id = "EX${InMemoryState.exams.size + 1}",
            title = title,
            type = type,
            date = date,
            components = components
        )
        InMemoryState.exams += exam
        persistState()
        return exam
    }

    fun updateExam(examId: String, type: String, date: String, components: List<ExamComponent>): Exam? {
        val index = InMemoryState.exams.indexOfFirst { it.id == examId }
        if (index == -1) return null

        val existing = InMemoryState.exams[index]
        val updated = existing.copy(
            type = type,
            date = date,
            components = components
        )
        InMemoryState.exams[index] = updated
        persistState()
        return updated
    }

    fun getExams(): List<Exam> = InMemoryState.exams.toList()

    fun saveGradeRanges(examId: String, ranges: List<GradeRange>) {
        InMemoryState.gradeRangesByExamId[examId] = ranges.sortedByDescending { it.minPercent }
        persistState()
    }

    fun getGradeRanges(examId: String): List<GradeRange> = InMemoryState.gradeRangesByExamId[examId] ?: emptyList()

    fun publishResults(
        examId: String,
        marksByStudentId: Map<String, List<Int>>
    ): List<Result> {
        val exam = InMemoryState.exams.firstOrNull { it.id == examId } ?: return emptyList()
        val gradeRanges = getGradeRanges(examId)
        if (exam.components.isEmpty() || gradeRanges.isEmpty()) return emptyList()

        val maxTotalMarks = exam.components.sumOf { it.maxMarks }
        if (maxTotalMarks <= 0) return emptyList()

        val results = studentsRef().mapNotNull { student ->
            val componentMarks = marksByStudentId[student.id] ?: return@mapNotNull null
            if (componentMarks.size != exam.components.size) return@mapNotNull null

            val componentResults = exam.components.mapIndexed { index, component ->
                val safeMarks = componentMarks[index].coerceIn(0, component.maxMarks)
                ComponentResult(
                    componentName = component.name,
                    obtainedMarks = safeMarks,
                    maxMarks = component.maxMarks,
                    weightage = component.weightage
                )
            }

            val totalMarks = componentResults.sumOf { it.obtainedMarks }
            val percentage = ((totalMarks * 100.0) / maxTotalMarks).toInt()
            val grade = gradeRanges.firstOrNull { percentage in it.minPercent..it.maxPercent }?.grade ?: "N/A"

            Result(
                examId = exam.id,
                examTitle = exam.title,
                student = student,
                totalMarks = totalMarks,
                maxTotalMarks = maxTotalMarks,
                percentage = percentage,
                grade = grade,
                componentResults = componentResults
            )
        }

        InMemoryState.publishedResultsByExamId[examId] = results
        persistState()
        return results
    }

    fun getPublishedResultsForStudent(studentId: String): List<Result> {
        return InMemoryState.publishedResultsByExamId.values
            .flatten()
            .filter { it.student.id == studentId }
            .sortedByDescending { it.examId }
    }

    fun getPublishedResultsForParent(parentUsername: String): List<Result> {
        val student = getParentMappedStudent(parentUsername) ?: return emptyList()
        return getPublishedResultsForStudent(student.id)
    }

    fun getParentLoginHint(): String {
        return "Parent demo: username parent1...parent10, password same as username"
    }

    fun isParentCredentialValid(username: String, password: String): Boolean {
        val normalized = username.trim().lowercase()
        return password.trim().lowercase() == normalized && parentStudentMap.containsKey(normalized)
    }

    fun getParentCredentialsPreview(limit: Int = 5): List<String> {
        return parentStudentMap.entries
            .take(limit)
            .mapNotNull { (parentUsername, studentId) ->
                findStudentById(studentId)?.let { student ->
                    "$parentUsername -> ${student.name} (${student.rollNo})"
                }
            }
    }

    fun usesDatabase(): Boolean = FirebaseRuntime.isConfigured

    fun storageSummary(): String {
        return if (FirebaseRuntime.isConfigured) {
            "Firebase Firestore is configured with local persistence. Mutable app data is synced to ims_state/payload and kept on device cache."
        } else {
            "Firebase is not configured yet. Add app/google-services.json to enable cloud persistence."
        }
    }

    fun clearPublishedResults(examId: String) {
        InMemoryState.publishedResultsByExamId.remove(examId)
        InMemoryState.gradeRangesByExamId.remove(examId)
        persistState()
    }

    fun clearAllExamData() {
        InMemoryState.exams.clear()
        InMemoryState.publishedResultsByExamId.clear()
        InMemoryState.gradeRangesByExamId.clear()
        persistState()
    }

    fun getPublishedResults(examId: String): List<Result> = InMemoryState.publishedResultsByExamId[examId] ?: emptyList()

    fun hasExam(examId: String): Boolean = InMemoryState.exams.any { it.id == examId }

    fun hasPublishedResults(examId: String): Boolean = InMemoryState.publishedResultsByExamId[examId]?.isNotEmpty() == true

    fun hasGradeRanges(examId: String): Boolean = InMemoryState.gradeRangesByExamId[examId]?.isNotEmpty() == true

    fun validateComponentMarks(examId: String, marksByStudentId: Map<String, List<Int>>): Boolean {
        val exam = InMemoryState.exams.firstOrNull { it.id == examId } ?: return false
        if (exam.components.isEmpty()) return false

        val requiredStudentIds = studentsRef().map { it.id }.toSet()
        // Only validate students that are provided — don't require all students
        if (!requiredStudentIds.containsAll(marksByStudentId.keys)) return false

        return marksByStudentId.all { (_, marks) ->
            if (marks.size != exam.components.size) return@all false
            marks.zip(exam.components).all { (entered, component) -> entered in 0..component.maxMarks }
        }
    }

    fun getNotices(): List<Notice> = InMemoryState.notices
        .sortedWith(
            compareByDescending<Notice> {
                when (it.priority) {
                    NoticePriority.HIGH -> 3
                    NoticePriority.MEDIUM -> 2
                    NoticePriority.LOW -> 1
                }
            }.thenByDescending { it.id }
        )

    fun postNotice(
        title: String,
        description: String,
        postedBy: String,
        target: String,
        priority: NoticePriority,
        postedOn: String
    ): Notice {
        val notice = Notice(
            id = "N${InMemoryState.notices.size + 1}",
            title = title,
            description = description,
            postedBy = postedBy,
            target = target,
            priority = priority,
            postedOn = postedOn
        )
        InMemoryState.notices += notice
        persistState()
        return notice
    }

    fun deleteNotice(noticeId: String): Boolean {
        val deleted = InMemoryState.notices.removeIf { it.id == noticeId }
        if (deleted) persistState()
        return deleted
    }

    fun createLeaveRequest(studentId: String, fromDate: String, toDate: String, reason: String): LeaveRequest? {
        val student = findStudentById(studentId) ?: return null
        val request = LeaveRequest(
            id = "L${InMemoryState.leaveRequests.size + 1}",
            student = student,
            fromDate = fromDate,
            toDate = toDate,
            reason = reason
        )
        InMemoryState.leaveRequests += request
        persistState()
        return request
    }

    fun getAllLeaveRequests(): List<LeaveRequest> = InMemoryState.leaveRequests.toList().reversed()

    fun getLeaveRequestsForStudent(studentId: String): List<LeaveRequest> {
        return InMemoryState.leaveRequests
            .filter { it.student.id == studentId }
            .reversed()
    }

    fun updateLeaveRequestStatus(
        requestId: String,
        status: LeaveRequestStatus,
        reviewerName: String
    ): LeaveRequest? {
        val index = InMemoryState.leaveRequests.indexOfFirst { it.id == requestId }
        if (index == -1) return null
        val updated = InMemoryState.leaveRequests[index].copy(
            status = status,
            reviewedBy = reviewerName
        )
        InMemoryState.leaveRequests[index] = updated
        persistState()
        return updated
    }

    fun getRegionSettings(): RegionSettings = InMemoryState.regionSettings

    fun updateRegionSettings(language: String, country: String, currency: String, timeZone: String): RegionSettings {
        val updated = RegionSettings(
            language = language.trim().ifBlank { InMemoryState.regionSettings.language },
            country = country.trim().ifBlank { InMemoryState.regionSettings.country },
            currency = currency.trim().ifBlank { InMemoryState.regionSettings.currency },
            timeZone = timeZone.trim().ifBlank { InMemoryState.regionSettings.timeZone }
        )
        InMemoryState.regionSettings = updated
        persistState()
        return updated
    }

    fun getGeneralSettings(): InstituteGeneralSettings = InMemoryState.generalSettings

    fun updateGeneralSettings(gradingSystem: String, autoUniqueIdsEnabled: Boolean): InstituteGeneralSettings {
        val current = InMemoryState.generalSettings
        val updated = current.copy(
            gradingSystem = gradingSystem.trim().ifBlank { current.gradingSystem },
            autoUniqueIdsEnabled = autoUniqueIdsEnabled
        )
        InMemoryState.generalSettings = updated
        persistState()
        return updated
    }

    fun generateStudentUniqueId(prefix: String = "STU"): String {
        val current = InMemoryState.generalSettings
        if (!current.autoUniqueIdsEnabled) return "AUTO-ID-DISABLED"
        val id = "$prefix-${current.nextStudentSequence.toString().padStart(5, '0')}"
        InMemoryState.generalSettings = current.copy(nextStudentSequence = current.nextStudentSequence + 1)
        persistState()
        return id
    }

    fun getSubjects(): List<SubjectItem> = InMemoryState.subjects.sortedBy { it.name }

    fun addSubject(name: String, isElective: Boolean): SubjectItem {
        val subject = SubjectItem(
            id = "SUB${InMemoryState.subjects.size + 1}",
            name = name.trim(),
            isElective = isElective
        )
        InMemoryState.subjects += subject
        persistState()
        return subject
    }

    fun getCourses(): List<CourseItem> = InMemoryState.courses.sortedBy { it.name }

    fun addCourse(name: String, subjectIds: List<String>): CourseItem {
        val validSubjectIds = subjectIds.filter { id -> InMemoryState.subjects.any { it.id == id } }
        val course = CourseItem(
            id = "CR${InMemoryState.courses.size + 1}",
            name = name.trim(),
            subjectIds = validSubjectIds
        )
        InMemoryState.courses += course
        persistState()
        return course
    }

    fun updateCourseSubjects(courseId: String, subjectIds: List<String>): CourseItem? {
        val index = InMemoryState.courses.indexOfFirst { it.id == courseId }
        if (index == -1) return null
        val validSubjectIds = subjectIds.filter { id -> InMemoryState.subjects.any { it.id == id } }
        val updated = InMemoryState.courses[index].copy(subjectIds = validSubjectIds)
        InMemoryState.courses[index] = updated
        persistState()
        return updated
    }

    fun getBatches(): List<BatchItem> = InMemoryState.batches.sortedBy { it.name }

    fun addBatch(name: String, courseId: String, studentIds: List<String>): BatchItem {
        val validStudents = studentIds.filter { id -> studentsRef().any { it.id == id } }.distinct()
        val courseName = InMemoryState.courses.firstOrNull { it.id == courseId }?.name.orEmpty()

        // A student should belong to one active batch group.
        InMemoryState.batches.replaceAll { existing ->
            existing.copy(studentIds = existing.studentIds.filterNot { it in validStudents })
        }

        val batch = BatchItem(
            id = "BT${InMemoryState.batches.size + 1}",
            name = name.trim(),
            courseId = courseId,
            studentIds = validStudents
        )
        InMemoryState.batches += batch

        if (validStudents.isNotEmpty()) {
            InMemoryState.students.replaceAll { student ->
                if (student.id in validStudents) {
                    student.copy(batch = batch.name, course = courseName)
                } else {
                    student
                }
            }
        }

        persistState()
        return batch
    }

    fun transferStudentBetweenBatches(studentId: String, fromBatchId: String, toBatchId: String): Boolean {
        if (fromBatchId == toBatchId) return false
        val fromIndex = InMemoryState.batches.indexOfFirst { it.id == fromBatchId }
        val toIndex = InMemoryState.batches.indexOfFirst { it.id == toBatchId }
        if (fromIndex == -1 || toIndex == -1) return false
        val fromBatch = InMemoryState.batches[fromIndex]
        val toBatch = InMemoryState.batches[toIndex]
        if (studentId !in fromBatch.studentIds) return false

        InMemoryState.batches[fromIndex] = fromBatch.copy(studentIds = fromBatch.studentIds.filterNot { it == studentId })
        val updatedToBatch = toBatch.copy(studentIds = (toBatch.studentIds + studentId).distinct())
        InMemoryState.batches[toIndex] = updatedToBatch

        val toCourseName = InMemoryState.courses.firstOrNull { it.id == updatedToBatch.courseId }?.name.orEmpty()
        InMemoryState.students.replaceAll { student ->
            if (student.id == studentId) {
                student.copy(batch = updatedToBatch.name, course = toCourseName)
            } else {
                student
            }
        }

        persistState()
        return true
    }

    fun getAdmissionForms(): List<AdmissionFormTemplate> = InMemoryState.admissionForms.filter { it.isActive }

    fun createAdmissionForm(title: String, description: String, fields: List<AdmissionField>): AdmissionFormTemplate {
        val form = AdmissionFormTemplate(
            id = "AF${InMemoryState.admissionForms.size + 1}",
            title = title.trim(),
            description = description.trim(),
            fields = fields
        )
        InMemoryState.admissionForms += form
        persistState()
        return form
    }

    fun generateUniqueStudentId(): String {
        val year = LocalDate.now().year
        val sequence = (InMemoryState.admissionSubmissions.size + 1).toString().padStart(4, '0')
        return "STU${year}${sequence}"
    }

    fun submitAdmission(
        formId: String,
        studentName: String,
        values: Map<String, String>,
        guardians: List<GuardianInfo>,
        emergencyContacts: List<EmergencyContact>,
        previousEducation: List<PreviousEducation>,
        photoUrl: String = ""
    ): AdmissionSubmission {
        val form = InMemoryState.admissionForms.firstOrNull { it.id == formId }
        val cleaned = values.mapValues { it.value.trim() }

        // Only validate fields that are actually provided in the UI (text, email, phone types)
        // Skip date/file/textarea fields that the UI doesn't expose
        form?.fields?.filter { field ->
            field.required &&
            field.type in listOf(AdmissionFieldType.TEXT, AdmissionFieldType.EMAIL, AdmissionFieldType.PHONE)
        }?.forEach { field ->
            if (cleaned[field.id].isNullOrBlank()) {
                throw IllegalArgumentException("Required field '${field.label}' is missing")
            }
        }

        val uniqueId = generateUniqueStudentId()
        val submission = AdmissionSubmission(
            id = "AD${InMemoryState.admissionSubmissions.size + 1}",
            formId = formId,
            studentName = studentName.trim(),
            values = cleaned,
            guardians = guardians,
            emergencyContacts = emergencyContacts,
            previousEducation = previousEducation,
            photoUrl = photoUrl,
            uniqueStudentId = uniqueId,
            submittedOn = LocalDate.now().toString(),
            reviewedOn = "",
            reviewedBy = "",
            rejectionReason = "",
            status = AdmissionStatus.SUBMITTED,
            adminNotes = ""
        )
        InMemoryState.admissionSubmissions += submission
        persistState()
        return submission
    }

    fun getAdmissionSubmissions(): List<AdmissionSubmission> = InMemoryState.admissionSubmissions
        .sortedByDescending { it.submittedOn }

    fun updateAdmissionStatus(
        submissionId: String, 
        status: AdmissionStatus, 
        reviewedBy: String = "",
        adminNotes: String = "",
        rejectionReason: String = ""
    ): AdmissionSubmission? {
        val index = InMemoryState.admissionSubmissions.indexOfFirst { it.id == submissionId }
        if (index == -1) return null
        val updated = InMemoryState.admissionSubmissions[index].copy(
            status = status,
            reviewedOn = LocalDate.now().toString(),
            reviewedBy = reviewedBy,
            adminNotes = adminNotes,
            rejectionReason = rejectionReason
        )
        InMemoryState.admissionSubmissions[index] = updated
        persistState()
        return updated
    }

    fun getAdmissionSubmissionsByStatus(status: AdmissionStatus): List<AdmissionSubmission> {
        return InMemoryState.admissionSubmissions.filter { it.status == status }
            .sortedByDescending { it.submittedOn }
    }

    fun sendSmsAlert(audience: SmsAudience, audienceValue: String, message: String): SmsAlert {
        val recipients = resolveRecipientsCount(audience, audienceValue)
        val alert = SmsAlert(
            id = "SMS${InMemoryState.smsAlerts.size + 1}",
            audience = audience,
            audienceValue = audienceValue,
            message = message.trim(),
            sentOn = LocalDate.now().toString(),
            recipientsCount = recipients
        )
        InMemoryState.smsAlerts += alert
        persistState()
        return alert
    }

    fun getSmsAlerts(): List<SmsAlert> = InMemoryState.smsAlerts.sortedByDescending { it.sentOn }

    fun getStudentCategories(): List<StudentCategory> = InMemoryState.studentCategories.sortedBy { it.name }

    fun createStudentCategory(name: String, description: String): StudentCategory {
        val category = StudentCategory(
            id = "CAT${InMemoryState.studentCategories.size + 1}",
            name = name.trim(),
            description = description.trim()
        )
        InMemoryState.studentCategories += category
        persistState()
        return category
    }

    fun updateCategoryStudents(categoryId: String, studentIds: List<String>): StudentCategory? {
        val index = InMemoryState.studentCategories.indexOfFirst { it.id == categoryId }
        if (index == -1) return null
        val validStudents = studentIds.filter { id -> studentsRef().any { it.id == id } }.distinct()
        val updated = InMemoryState.studentCategories[index].copy(studentIds = validStudents)
        InMemoryState.studentCategories[index] = updated
        persistState()
        return updated
    }

    fun getGraduationRecords(): List<GraduationRecord> = InMemoryState.graduationRecords.toList()

    fun updateStudentCredits(studentId: String, earnedCredits: Int): GraduationRecord? {
        val index = InMemoryState.graduationRecords.indexOfFirst { it.studentId == studentId }
        if (index == -1) return null
        val current = InMemoryState.graduationRecords[index]
        val safeCredits = earnedCredits.coerceIn(0, current.requiredCredits)
        val status = when {
            safeCredits >= current.requiredCredits -> GraduationStatus.ELIGIBLE
            safeCredits >= current.requiredCredits - 15 -> GraduationStatus.ELIGIBLE
            else -> GraduationStatus.IN_PROGRESS
        }
        val updated = current.copy(
            earnedCredits = safeCredits,
            status = status,
            convocationDate = if (status == GraduationStatus.GRADUATED) current.convocationDate else null
        )
        InMemoryState.graduationRecords[index] = updated
        persistState()
        return updated
    }

    fun markAsGraduated(studentId: String, convocationDate: String): GraduationRecord? {
        val index = InMemoryState.graduationRecords.indexOfFirst { it.studentId == studentId }
        if (index == -1) return null
        val current = InMemoryState.graduationRecords[index]
        val updated = current.copy(
            earnedCredits = current.requiredCredits,
            status = GraduationStatus.GRADUATED,
            convocationDate = convocationDate
        )
        InMemoryState.graduationRecords[index] = updated
        persistState()
        return updated
    }

    fun getStudentName(studentId: String): String {
        return findStudentById(studentId)?.name ?: "Unknown"
    }

    private fun resolveRecipientsCount(audience: SmsAudience, audienceValue: String): Int {
        return when (audience) {
            SmsAudience.ALL -> studentsRef().size
            SmsAudience.SINGLE_ROLL -> studentsRef().count { it.rollNo.equals(audienceValue.trim(), ignoreCase = true) }
            SmsAudience.CATEGORY -> InMemoryState.studentCategories.firstOrNull { it.id == audienceValue }?.studentIds?.size ?: 0
            SmsAudience.BATCH -> InMemoryState.batches.firstOrNull { it.id == audienceValue }?.studentIds?.size ?: 0
        }
    }

    private fun parseStudents(json: String): List<Student> {
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            val rollNo = item.getString("roll_no")
            val name = item.getString("name")
            val isCSBatch = index < 25
            Student(
                id = (index + 1).toString(),
                name = name,
                rollNo = rollNo,
                batch = if (isCSBatch) "CS Batch A" else "AI Batch B",
                course = if (isCSBatch) "B.Tech CSE" else "B.Tech AI",
                email = "${name.lowercase().replace(" ", ".")}@ims.edu",
                phone = "+91 98765${(10000 + index).toString().takeLast(5)}",
                enrolledDate = "2024-07-15"
            )
        }
    }

    // TimeTableEntry methods
    fun getTimeTableEntries(): List<TimeTableEntry> = InMemoryState.timeTableEntries.toList()

    fun addTimeTableEntry(
        subject: String,
        teacher: String,
        className: String,
        dayOfWeek: String,
        startTime: String,
        endTime: String
    ): TimeTableEntry {
        val entry = TimeTableEntry(
            id = "TT${InMemoryState.timeTableEntries.size + 1}",
            subject = subject.trim(),
            teacher = teacher.trim(),
            className = className.trim(),
            dayOfWeek = dayOfWeek.trim(),
            startTime = startTime.trim(),
            endTime = endTime.trim()
        )
        InMemoryState.timeTableEntries += entry
        persistState()
        return entry
    }

    fun deleteTimeTableEntry(entryId: String) {
        InMemoryState.timeTableEntries.removeAll { it.id == entryId }
        persistState()
    }
}
