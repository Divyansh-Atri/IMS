package com.ims.app.data.repository

import android.content.Context
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.gson.Gson
import com.ims.app.data.model.AttendanceEntry
import com.ims.app.data.model.AttendanceStatus
import com.ims.app.data.model.ComponentResult
import com.ims.app.data.model.Exam
import com.ims.app.data.model.ExamComponent
import com.ims.app.data.model.GradeRange
import com.ims.app.data.model.LeaveRequest
import com.ims.app.data.model.LeaveRequestStatus
import com.ims.app.data.model.Notice
import com.ims.app.data.model.NoticePriority
import com.ims.app.data.model.Result
import com.ims.app.data.model.Student
import com.ims.app.data.model.SubjectAttendanceSummary
import com.ims.app.data.remote.FirebaseRuntime
import org.json.JSONArray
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

    private val students: List<Student> = parseStudents(studentsJson)
    private val parentStudentMap: Map<String, String> = students.take(10).associate { student ->
        "parent${student.id}" to student.id
    }

    private object InMemoryState {
        var attendanceSheet: List<AttendanceEntry>? = null
        val subjectAttendanceStatsBySubject = mutableMapOf<String, MutableMap<String, AttendanceCounter>>()
        val exams = mutableListOf<Exam>()
        val gradeRangesByExamId = mutableMapOf<String, List<GradeRange>>()
        val publishedResultsByExamId = mutableMapOf<String, List<Result>>()
        val notices = mutableListOf<Notice>()
        val leaveRequests = mutableListOf<LeaveRequest>()
    }

    private data class PersistedState(
        val attendanceSheet: List<AttendanceEntry>? = null,
        val subjectAttendanceStatsBySubject: Map<String, Map<String, AttendanceCounter>> = emptyMap(),
        val exams: List<Exam> = emptyList(),
        val gradeRangesByExamId: Map<String, List<GradeRange>> = emptyMap(),
        val publishedResultsByExamId: Map<String, List<Result>> = emptyMap(),
        val notices: List<Notice> = emptyList(),
        val leaveRequests: List<LeaveRequest> = emptyList()
    )

    companion object {
        private val SUBJECTS = listOf("DSA", "OS", "CN", "Maths", "AI-ML")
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
                    title = "Unit Test - Maths",
                    type = "All Batches",
                    date = "2026-05-02",
                    components = listOf(ExamComponent("Maths", 50, 100))
                ),
                Exam(
                    id = "EX103",
                    title = "Final - Physics",
                    type = "CS + EC",
                    date = "2026-05-10",
                    components = listOf(ExamComponent("Physics", 100, 100))
                ),
                Exam(
                    id = "EX104",
                    title = "Lab Practical",
                    type = "CS Batch B",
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
                leaveRequests = InMemoryState.leaveRequests.toList()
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

    fun getLatestNews(): List<String> = listOf(
        "Mid-term schedule uploaded",
        "Attendance freeze on Friday",
        "Internal marks review window open",
        "Lab evaluation slots updated"
    )

    fun getStudents(): List<Student> = students

    fun findStudentByNameAndRoll(name: String, rollNo: String): Student? {
        return students.firstOrNull {
            it.name.equals(name.trim(), ignoreCase = true) && it.rollNo == rollNo.trim()
        }
    }

    fun findStudentById(studentId: String): Student? = students.firstOrNull { it.id == studentId }

    fun getParentMappedStudent(parentUsername: String): Student? {
        val studentId = parentStudentMap[parentUsername.trim().lowercase()] ?: return null
        return findStudentById(studentId)
    }

    fun createAttendanceSheet(): List<AttendanceEntry> {
        val existing = InMemoryState.attendanceSheet
        if (existing != null) {
            val normalized = normalizeAttendanceEntries(existing)
            InMemoryState.attendanceSheet = normalized
            return normalized
        }

        val initialized = students.map { AttendanceEntry(student = it) }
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
        return students.map { student ->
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

        val results = students.mapNotNull { student ->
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

        val requiredStudentIds = students.map { it.id }.toSet()
        if (marksByStudentId.keys != requiredStudentIds) return false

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

    private fun parseStudents(json: String): List<Student> {
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            Student(
                id = (index + 1).toString(),
                name = item.getString("name"),
                rollNo = item.getString("roll_no")
            )
        }
    }
}
