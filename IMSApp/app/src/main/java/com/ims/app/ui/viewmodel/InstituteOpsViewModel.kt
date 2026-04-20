package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.AdmissionField
import com.ims.app.data.model.AdmissionFieldType
import com.ims.app.data.model.AdmissionStatus
import com.ims.app.data.model.BatchItem
import com.ims.app.data.model.CourseItem
import com.ims.app.data.model.GraduationRecord
import com.ims.app.data.model.SmsAlert
import com.ims.app.data.model.SmsAudience
import com.ims.app.data.model.Student
import com.ims.app.data.model.GuardianInfo
import com.ims.app.data.model.EmergencyContact
import com.ims.app.data.model.PreviousEducation
import com.ims.app.data.model.StudentCategory
import com.ims.app.data.model.SubjectItem
import com.ims.app.data.repository.FakeImsRepository

class InstituteOpsViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var subjects by mutableStateOf<List<SubjectItem>>(emptyList())
        private set

    var courses by mutableStateOf<List<CourseItem>>(emptyList())
        private set

    var batches by mutableStateOf<List<BatchItem>>(emptyList())
        private set

    var students by mutableStateOf<List<Student>>(emptyList())
        private set

    var smsAlerts by mutableStateOf<List<SmsAlert>>(emptyList())
        private set

    var categories by mutableStateOf<List<StudentCategory>>(emptyList())
        private set

    var graduationRecords by mutableStateOf<List<GraduationRecord>>(emptyList())
        private set

    var dashboardNews by mutableStateOf(repository.getDashboardNews())
        private set

    var selectedAudience by mutableStateOf(SmsAudience.ALL)
        private set

    var selectedAdmissionFormId by mutableStateOf("")
        private set

    var statusMessage by mutableStateOf("")
        private set

    var operationError by mutableStateOf("")
        private set

    val admissionForms get() = repository.getAdmissionForms()
    val admissionSubmissions get() = repository.getAdmissionSubmissions()

    init {
        refresh()
    }

    fun refresh() {
        subjects = repository.getSubjects()
        courses = repository.getCourses()
        batches = repository.getBatches()
        students = repository.getStudents()
        smsAlerts = repository.getSmsAlerts()
        categories = repository.getStudentCategories()
        graduationRecords = repository.getGraduationRecords()
        dashboardNews = repository.getDashboardNews()

        if (selectedAdmissionFormId.isBlank()) {
            selectedAdmissionFormId = admissionForms.firstOrNull()?.id.orEmpty()
        }
    }

    fun clearMessages() {
        statusMessage = ""
        operationError = ""
    }

    fun setAudience(audience: SmsAudience) {
        selectedAudience = audience
    }

    fun setSelectedFormId(formId: String) {
        selectedAdmissionFormId = formId
    }

    fun addSubject(name: String, isElective: Boolean) {
        clearMessages()
        if (name.isBlank()) {
            operationError = "Subject name is required."
            return
        }
        repository.addSubject(name, isElective)
        refresh()
        statusMessage = "Subject added successfully."
    }

    fun addCourse(name: String, subjectIds: List<String>) {
        clearMessages()
        if (name.isBlank()) {
            operationError = "Course name is required."
            return
        }
        if (subjectIds.isEmpty()) {
            operationError = "Select at least one subject for the course."
            return
        }
        repository.addCourse(name, subjectIds)
        refresh()
        statusMessage = "Course created successfully."
    }

    fun addBatch(name: String, courseId: String, studentIds: List<String>): Boolean {
        clearMessages()
        if (name.isBlank()) {
            operationError = "Batch name is required."
            return false
        }
        if (courseId.isBlank()) {
            operationError = "Select a course for the batch."
            return false
        }
        if (courses.none { it.id == courseId }) {
            operationError = "Selected course is invalid. Please reselect course."
            return false
        }
        repository.addBatch(name, courseId, studentIds)
        refresh()
        statusMessage = "Batch created successfully."
        return true
    }

    fun transferStudent(studentId: String, fromBatchId: String, toBatchId: String) {
        clearMessages()
        val moved = repository.transferStudentBetweenBatches(studentId, fromBatchId, toBatchId)
        if (!moved) {
            operationError = "Transfer failed. Verify selected student and batches."
            return
        }
        refresh()
        statusMessage = "Student transferred successfully."
    }

    fun createAdmissionForm(title: String, includeGuardian: Boolean) {
        clearMessages()
        if (title.isBlank()) {
            operationError = "Admission form title is required."
            return
        }

        val courseOptions = courses.map { it.name }.distinct().ifEmpty { listOf("B.Tech CSE", "B.Tech AI") }

        val fields = mutableListOf(
            AdmissionField("full_name", "Full Name", AdmissionFieldType.TEXT, required = true),
            AdmissionField("email", "Email", AdmissionFieldType.EMAIL, required = true),
            AdmissionField("phone", "Phone", AdmissionFieldType.PHONE, required = true),
            AdmissionField("program", "Preferred Program", AdmissionFieldType.SELECT, required = true, options = courseOptions)
        )
        if (includeGuardian) {
            fields += AdmissionField("guardian_name", "Guardian Name", AdmissionFieldType.TEXT, required = true)
        }

        repository.createAdmissionForm(title, "Custom admission form", fields)
        refresh()
        selectedAdmissionFormId = admissionForms.lastOrNull()?.id.orEmpty()
        statusMessage = "Admission form template created."
    }

    fun submitAdmission(values: Map<String, String>) {
        clearMessages()
        if (selectedAdmissionFormId.isBlank()) {
            operationError = "Create or select an admission form first."
            return
        }

        runCatching {
            val studentName = values["full_name"] ?: ""
            val guardians = emptyList<GuardianInfo>()
            val emergencyContacts = emptyList<EmergencyContact>()
            val previousEducation = emptyList<PreviousEducation>()
            
            repository.submitAdmission(
                formId = selectedAdmissionFormId,
                studentName = studentName,
                values = values,
                guardians = guardians,
                emergencyContacts = emergencyContacts,
                previousEducation = previousEducation
            )
        }.onSuccess {
            refresh()
            statusMessage = "Admission submitted successfully."
        }.onFailure { e ->
            operationError = "Failed to submit admission: ${e.message}"
        }
    }

    fun reviewAdmission(submissionId: String, status: AdmissionStatus) {
        clearMessages()
        repository.updateAdmissionStatus(submissionId, status)
        refresh()
        statusMessage = "Admission status updated."
    }

    fun sendSms(audienceValue: String, message: String) {
        clearMessages()
        if (message.isBlank()) {
            operationError = "SMS message cannot be empty."
            return
        }
        val value = when (selectedAudience) {
            SmsAudience.ALL -> "ALL"
            else -> audienceValue.trim()
        }
        if (selectedAudience != SmsAudience.ALL && value.isBlank()) {
            operationError = "Audience value is required for selected audience type."
            return
        }

        repository.sendSmsAlert(selectedAudience, value, message)
        refresh()
        statusMessage = "SMS alert sent and logged successfully."
    }

    fun createCategory(name: String, description: String, selectedStudentIds: List<String>) {
        clearMessages()
        if (name.isBlank()) {
            operationError = "Category name is required."
            return
        }
        val category = repository.createStudentCategory(name, description)
        repository.updateCategoryStudents(category.id, selectedStudentIds)
        refresh()
        statusMessage = "Student category created successfully."
    }

    fun updateCredits(studentId: String, credits: Int) {
        clearMessages()
        repository.updateStudentCredits(studentId, credits)
        refresh()
        statusMessage = "Credits updated."
    }

    fun markGraduated(studentId: String, convocationDate: String) {
        clearMessages()
        if (convocationDate.isBlank()) {
            operationError = "Convocation date is required."
            return
        }
        repository.markAsGraduated(studentId, convocationDate)
        refresh()
        statusMessage = "Student marked as graduated."
    }

    fun studentNameById(studentId: String): String = repository.getStudentName(studentId)

    fun studentNamesForCategory(categoryId: String): List<String> {
        val category = categories.firstOrNull { it.id == categoryId } ?: return emptyList()
        return category.studentIds.mapNotNull { id ->
            val name = repository.getStudentName(id)
            if (name == "Unknown") null else name
        }
    }

    fun addNews(title: String, category: String) {
        clearMessages()
        if (title.isBlank()) {
            operationError = "News title is required."
            return
        }
        repository.addDashboardNews(title, category)
        refresh()
        statusMessage = "News added successfully."
    }

    fun deleteNews(newsId: String) {
        clearMessages()
        repository.deleteDashboardNews(newsId)
        refresh()
        statusMessage = "News deleted successfully."
    }
}
