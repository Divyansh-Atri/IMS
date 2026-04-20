package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.Exam
import com.ims.app.data.model.ExamComponent
import com.ims.app.data.model.GradeRange
import com.ims.app.data.model.Result
import com.ims.app.data.model.Student
import com.ims.app.data.model.BatchItem
import com.ims.app.data.model.CourseItem
import com.ims.app.data.model.SubjectItem
import com.ims.app.data.repository.FakeImsRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ExamsViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var title by mutableStateOf("")
    var type by mutableStateOf("")
    var date by mutableStateOf("")
    var componentName by mutableStateOf("")
    var componentMaxMarks by mutableStateOf("")
    var componentWeightage by mutableStateOf("")

    var selectedExamId by mutableStateOf<String?>(null)
        private set

    var editingExamId by mutableStateOf<String?>(null)
        private set

    var gradeMinPercent by mutableStateOf("")
    var gradeMaxPercent by mutableStateOf("")
    var gradeLabel by mutableStateOf("")

    var gradeRanges by mutableStateOf(emptyList<GradeRange>())
        private set

    var students by mutableStateOf(emptyList<Student>())
        private set

    var batches by mutableStateOf(emptyList<BatchItem>())
        private set

    var subjects by mutableStateOf(emptyList<SubjectItem>())
        private set

    var courses by mutableStateOf(emptyList<CourseItem>())
        private set

    var marksByStudentId by mutableStateOf<Map<String, List<String>>>(emptyMap())
        private set

    var draftComponents by mutableStateOf(emptyList<ExamComponent>())
        private set

    var exams by mutableStateOf(emptyList<Exam>())
        private set

    var publishedResults by mutableStateOf(emptyList<Result>())
        private set

    var publishMessage by mutableStateOf("")
        private set

    init {
        refreshData()
    }

    fun refreshData() {
        exams = repository.getExams()
        students = repository.getStudents()
        batches = repository.getBatches()
        subjects = repository.getSubjects()
        courses = repository.getCourses()

        selectedExamId?.let { examId ->
            if (repository.hasExam(examId)) {
                gradeRanges = repository.getGradeRanges(examId)
                initializeMarksGrid(examId)
                publishedResults = repository.getPublishedResults(examId)
            } else {
                selectedExamId = null
                gradeRanges = emptyList()
                publishedResults = emptyList()
                marksByStudentId = emptyMap()
            }
        }
    }

    fun addComponent() {
        val name = componentName.trim()
        val maxMarks = componentMaxMarks.toIntOrNull()
        val weightage = componentWeightage.toIntOrNull()

        if (name.isBlank() || maxMarks == null || weightage == null) {
            publishMessage = "Enter valid component name, max marks, and weightage."
            return
        }

        if (maxMarks <= 0 || weightage <= 0) {
            publishMessage = "Max marks and weightage must be greater than 0."
            return
        }

        draftComponents = draftComponents + ExamComponent(name, maxMarks, weightage)
        componentName = ""
        componentMaxMarks = ""
        componentWeightage = ""
        publishMessage = "Component added."
    }

    fun removeComponent(index: Int) {
        draftComponents = draftComponents.filterIndexed { i, _ -> i != index }
        publishMessage = "Component removed."
    }

    private fun validateExamDraft(): Boolean {
        if (title.isBlank() || type.isBlank() || date.isBlank()) {
            publishMessage = "Please fill exam title, batch, and date."
            return false
        }

        if (batches.none { it.name == type.trim() }) {
            publishMessage = "Please select a valid batch from the list."
            return false
        }

        if (!isExamDateAfterToday(date.trim())) {
            publishMessage = "Exam date must be after today."
            return false
        }

        if (draftComponents.isEmpty()) {
            publishMessage = "Add at least Theory/Lab components manually before creating exam."
            return false
        }

        return true
    }

    private fun normalizeComponents(components: List<ExamComponent>): List<ExamComponent> {
        if (components.isEmpty()) return components
        val totalWeight = components.sumOf { it.weightage }
        if (totalWeight <= 0) return components
        if (totalWeight == 100) return components

        var assigned = 0
        return components.mapIndexed { index, component ->
            val adjusted = if (index == components.lastIndex) {
                (100 - assigned).coerceAtLeast(1)
            } else {
                ((component.weightage * 100f) / totalWeight).toInt().coerceAtLeast(1)
            }
            assigned += adjusted
            component.copy(weightage = adjusted)
        }
    }

    fun createExam() {
        if (!validateExamDraft()) return

        val normalizedComponents = normalizeComponents(draftComponents)

        val createdExam = repository.createExam(
            title = title.trim(),
            type = type.trim(),
            date = date.trim(),
            components = normalizedComponents
        )
        exams = repository.getExams()
        selectExam(createdExam.id)
        title = ""
        date = ""
        draftComponents = emptyList()
        publishMessage = "Exam created successfully."
    }

    fun startEditingExam(examId: String) {
        val exam = exams.firstOrNull { it.id == examId } ?: run {
            publishMessage = "Unable to load exam for editing."
            return
        }

        editingExamId = exam.id
        title = exam.title
        type = exam.type
        date = exam.date
        draftComponents = exam.components
        componentName = ""
        componentMaxMarks = ""
        componentWeightage = ""
        publishMessage = "Editing ${exam.title}."
    }

    fun cancelEditing() {
        editingExamId = null
        title = ""
        type = ""
        date = ""
        draftComponents = emptyList()
        componentName = ""
        componentMaxMarks = ""
        componentWeightage = ""
        publishMessage = ""
    }

    fun saveExamDraft(): Boolean {
        if (editingExamId == null) {
            createExam()
            return publishMessage == "Exam created successfully."
        }

        // When editing, only validate title and date are not blank; skip future-date check
        if (title.isBlank() || date.isBlank()) {
            publishMessage = "Please fill exam title and date."
            return false
        }
        if (draftComponents.isEmpty()) {
            publishMessage = "Add at least one component before saving."
            return false
        }

        val examId = editingExamId ?: return false
        val normalizedComponents = normalizeComponents(draftComponents)

        val updated = repository.updateExam(
            examId = examId,
            type = type.trim(),
            date = date.trim(),
            components = normalizedComponents
        )

        if (updated == null) {
            publishMessage = "Unable to update exam."
            return false
        }

        exams = repository.getExams()
        selectExam(updated.id)
        cancelEditing()
        publishMessage = "Exam updated successfully."
        return true
    }

    private fun isExamDateAfterToday(inputDate: String): Boolean {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }
        val parsedDate = runCatching { formatter.parse(inputDate) }.getOrNull() ?: return false

        val examDay = Calendar.getInstance().apply {
            time = parsedDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return examDay.after(today)
    }

    fun selectExam(examId: String) {
        selectedExamId = examId
        gradeRanges = repository.getGradeRanges(examId)
        initializeMarksGrid(examId)
        publishedResults = repository.getPublishedResults(examId)
    }

    private fun studentsForExam(exam: Exam?): List<Student> {
        if (exam == null) return students
        val batch = batches.firstOrNull { it.name.equals(exam.type, ignoreCase = true) }
        if (batch == null) return students
        val ids = batch.studentIds.toSet()
        return students.filter { it.id in ids }
    }

    fun studentsForSelectedExam(): List<Student> {
        val exam = exams.firstOrNull { it.id == selectedExamId }
        return studentsForExam(exam)
    }

    fun selectedExamCourseName(): String {
        val exam = exams.firstOrNull { it.id == selectedExamId } ?: return ""
        val batch = batches.firstOrNull { it.name.equals(exam.type, ignoreCase = true) } ?: return ""
        return courses.firstOrNull { it.id == batch.courseId }?.name.orEmpty()
    }

    private fun initializeMarksGrid(examId: String) {
        val exam = exams.firstOrNull { it.id == examId }
        if (exam == null || exam.components.isEmpty()) {
            marksByStudentId = emptyMap()
            return
        }

        val targetStudents = studentsForExam(exam)
        marksByStudentId = targetStudents.associate { student ->
            val existingMarks = marksByStudentId[student.id]
            student.id to List(exam.components.size) { idx -> existingMarks?.getOrNull(idx).orEmpty() }
        }
    }

    fun updateStudentComponentMark(studentId: String, componentIndex: Int, mark: String) {
        val current = marksByStudentId[studentId] ?: return
        if (componentIndex !in current.indices) return
        val updated = current.toMutableList()
        updated[componentIndex] = mark.filter { it.isDigit() }
        marksByStudentId = marksByStudentId.toMutableMap().apply {
            this[studentId] = updated
        }
    }

    fun addGradeRange() {
        val min = gradeMinPercent.toIntOrNull()
        val max = gradeMaxPercent.toIntOrNull()
        val label = gradeLabel.trim().uppercase()

        if (min == null || max == null || label.isBlank()) {
            publishMessage = "Enter valid min%, max%, and grade label."
            return
        }

        if (min !in 0..100 || max !in 0..100 || min > max) {
            publishMessage = "Grade range must be between 0 and 100 and min <= max."
            return
        }

        gradeRanges = (gradeRanges + GradeRange(minPercent = min, maxPercent = max, grade = label))
            .sortedByDescending { it.minPercent }

        gradeMinPercent = ""
        gradeMaxPercent = ""
        gradeLabel = ""
        publishMessage = "Grade range added."
    }

    fun removeGradeRange(index: Int) {
        gradeRanges = gradeRanges.filterIndexed { i, _ -> i != index }
        publishMessage = "Grade range removed."
    }

    fun saveGradeRanges() {
        val examId = selectedExamId
        if (examId == null) {
            publishMessage = "Select an exam first."
            return
        }

        if (gradeRanges.isEmpty()) {
            publishMessage = "Add at least one grade range."
            return
        }

        repository.saveGradeRanges(examId, gradeRanges)
        publishMessage = "Grade ranges saved for exam $examId."
    }

    fun publishResults() {
        val examId = selectedExamId
        if (examId == null) {
            publishMessage = "Select an exam first."
            return
        }

        if (gradeRanges.isEmpty()) {
            publishMessage = "Add and save grade ranges before publishing results."
            return
        }

        val exam = exams.firstOrNull { it.id == examId }
        if (exam == null) {
            publishMessage = "Selected exam was not found."
            return
        }

        val targetStudents = studentsForExam(exam)

        // Only include students who have marks filled in (at least one non-empty field)
        val filledStudents = targetStudents.filter { student ->
            val rawMarks = marksByStudentId[student.id].orEmpty()
            rawMarks.any { it.isNotBlank() }
        }

        if (filledStudents.isEmpty()) {
            publishMessage = "Enter marks for at least one student."
            return
        }

        val marksMap = filledStudents.associate { student ->
            val rawMarks = marksByStudentId[student.id].orEmpty()
            val parsedMarks = rawMarks.mapIndexed { index, value ->
                val numeric = value.toIntOrNull() ?: 0
                val maxAllowed = exam.components.getOrNull(index)?.maxMarks ?: 0
                numeric.coerceIn(0, maxAllowed)
            }
            student.id to parsedMarks
        }

        if (!repository.validateComponentMarks(examId, marksMap)) {
            publishMessage = "One or more marks are out of allowed range."
            return
        }

        repository.saveGradeRanges(examId, gradeRanges)
        publishedResults = repository.publishResults(examId, marksMap)
        publishMessage = if (publishedResults.isEmpty()) {
            "No results found for selected exam."
        } else {
            "Results published for ${publishedResults.size} students."
        }
    }
}
