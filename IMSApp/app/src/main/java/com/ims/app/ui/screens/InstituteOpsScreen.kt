package com.ims.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.AdmissionFieldType
import com.ims.app.data.model.AdmissionStatus
import com.ims.app.data.model.GraduationStatus
import com.ims.app.data.model.SmsAudience
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiPill
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.NightSurfaceAlt
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.InstituteOpsViewModel

private enum class OpsTab {
    ACADEMICS,
    ADMISSIONS_SMS,
    LIFECYCLE,
    NEWS
}

@Composable
fun InstituteOpsScreen(
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: InstituteOpsViewModel = viewModel()
) {
    var activeTab by remember { mutableStateOf(OpsTab.ACADEMICS) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBackground)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4D83FB).copy(alpha = 0.25f),
                        Color.Transparent,
                        Color.Transparent
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HiFiCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Institute Operations", color = TextHigh, style = MaterialTheme.typography.headlineLarge)
                        Text("Manage courses, admissions, alerts, categories, and graduation from one place.", color = TextMuted)
                        TextButton(onClick = onBack) {
                            Text("Back to Dashboard", color = TextHigh)
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HiFiPill("Academics", activeTab == OpsTab.ACADEMICS) { activeTab = OpsTab.ACADEMICS }
                    HiFiPill("Admissions + SMS", activeTab == OpsTab.ADMISSIONS_SMS) { activeTab = OpsTab.ADMISSIONS_SMS }
                    HiFiPill("Lifecycle", activeTab == OpsTab.LIFECYCLE) { activeTab = OpsTab.LIFECYCLE }
                    HiFiPill("News", activeTab == OpsTab.NEWS) { activeTab = OpsTab.NEWS }
                }
            }

            when (activeTab) {
                OpsTab.ACADEMICS -> {
                    academicsTab(viewModel)
                }

                OpsTab.ADMISSIONS_SMS -> {
                    admissionsAndSmsTab(viewModel)
                }

                OpsTab.LIFECYCLE -> {
                    lifecycleTab(viewModel)
                }

                OpsTab.NEWS -> {
                    newsTab(viewModel)
                }
            }

            item {
                if (viewModel.statusMessage.isNotBlank()) {
                    HiFiCard(containerColor = Color(0xFF2B9D6D).copy(alpha = 0.2f)) {
                        Text(viewModel.statusMessage, modifier = Modifier.padding(12.dp), color = TextHigh)
                    }
                }
            }

            item {
                if (viewModel.operationError.isNotBlank()) {
                    HiFiCard(containerColor = Color(0xFFB53A4A).copy(alpha = 0.2f)) {
                        Text(viewModel.operationError, modifier = Modifier.padding(12.dp), color = TextHigh)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(86.dp))
            }
        }

        HiFiBottomTabBar(
            selected = "profile",
            modifier = Modifier.align(Alignment.BottomCenter),
            onHome = onOpenHome,
            onAttend = onOpenAttendance,
            onExams = onOpenExams,
            onProfile = onOpenProfile
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.academicsTab(viewModel: InstituteOpsViewModel) {
    item {
        var subjectName by remember { mutableStateOf("") }
        var elective by remember { mutableStateOf(false) }

        HiFiCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Subjects", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Subject Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NightSurfaceAlt,
                        unfocusedContainerColor = NightSurfaceAlt,
                        focusedTextColor = TextHigh,
                        unfocusedTextColor = TextHigh
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = elective, onCheckedChange = { elective = it })
                    Text("Mark as elective", color = TextMuted)
                }
                Button(onClick = {
                    viewModel.addSubject(subjectName, elective)
                    subjectName = ""
                    elective = false
                }) {
                    Text("Add Subject")
                }
            }
        }
    }

    items(viewModel.subjects.take(6)) { subject ->
        HiFiCard {
            Text("• ${subject.name} ${if (subject.isElective) "(Elective)" else ""}", color = TextMuted, modifier = Modifier.padding(12.dp))
        }
    }

    item {
        var courseName by remember { mutableStateOf("") }
        val selectedIds = remember { mutableStateOf(setOf<String>()) }

        HiFiCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Courses", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = courseName,
                    onValueChange = { courseName = it },
                    label = { Text("Course Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NightSurfaceAlt,
                        unfocusedContainerColor = NightSurfaceAlt,
                        focusedTextColor = TextHigh,
                        unfocusedTextColor = TextHigh
                    )
                )
                Text("Attach Subjects", color = TextMuted)
                viewModel.subjects.take(8).forEach { subject ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = subject.id in selectedIds.value,
                            onCheckedChange = { checked ->
                                selectedIds.value = if (checked) {
                                    selectedIds.value + subject.id
                                } else {
                                    selectedIds.value - subject.id
                                }
                            }
                        )
                        Text(subject.name, color = TextMuted)
                    }
                }
                Button(onClick = {
                    viewModel.addCourse(courseName, selectedIds.value.toList())
                    courseName = ""
                    selectedIds.value = emptySet()
                }) {
                    Text("Create Course")
                }
            }
        }
    }

    items(viewModel.courses.take(4)) { course ->
        HiFiCard {
            Text("• ${course.name} (${course.subjectIds.size} subjects)", color = TextMuted, modifier = Modifier.padding(12.dp))
        }
    }

    item {
        var batchName by remember { mutableStateOf("") }
        var selectedCourseId by remember { mutableStateOf("") }
        var showCourseMenu by remember { mutableStateOf(false) }
        var selectedStudentId by remember { mutableStateOf("") }
        var showStudentMenu by remember { mutableStateOf(false) }
        val selectedStudents = remember { mutableStateOf(setOf<String>()) }

        HiFiCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Batches", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                
                OutlinedTextField(
                    value = batchName,
                    onValueChange = { batchName = it },
                    label = { Text("Batch Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NightSurfaceAlt,
                        unfocusedContainerColor = NightSurfaceAlt,
                        focusedTextColor = TextHigh,
                        unfocusedTextColor = TextHigh
                    )
                )
                
                // Course Dropdown
                Box {
                    Button(onClick = { showCourseMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(viewModel.courses.firstOrNull { it.id == selectedCourseId }?.name ?: "Select Course")
                    }
                    DropdownMenu(expanded = showCourseMenu, onDismissRequest = { showCourseMenu = false }) {
                        viewModel.courses.forEach { course ->
                            DropdownMenuItem(
                                text = { Text(course.name) },
                                onClick = {
                                    selectedCourseId = course.id
                                    showCourseMenu = false
                                }
                            )
                        }
                    }
                }
                
                // Student Dropdown
                Text("Select Students", color = TextMuted)
                Box {
                    Button(
                        onClick = { showStudentMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = NightSurfaceAlt,
                            contentColor = TextHigh
                        )
                    ) {
                        val selectedStudent = viewModel.students.firstOrNull { it.id == selectedStudentId }
                        Text(selectedStudent?.let { "${it.name} (${it.rollNo})" } ?: "Select Student")
                    }
                    DropdownMenu(expanded = showStudentMenu, onDismissRequest = { showStudentMenu = false }) {
                        viewModel.students.forEach { student ->
                            DropdownMenuItem(
                                text = { Text("${student.name} (${student.rollNo})") },
                                onClick = {
                                    selectedStudentId = student.id
                                    selectedStudents.value = selectedStudents.value + student.id
                                    showStudentMenu = false
                                }
                            )
                        }
                    }
                }
                
                // Show selected students
                if (selectedStudents.value.isNotEmpty()) {
                    Text("Selected Students (${selectedStudents.value.size}):", color = TextMuted)
                    selectedStudents.value.forEach { studentId ->
                        val student = viewModel.students.firstOrNull { it.id == studentId }
                        student?.let {
                            Text("  - ${it.name} (${it.rollNo})", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                
                Button(onClick = {
                    if (batchName.isNotBlank() && selectedCourseId.isNotBlank() && selectedStudents.value.isNotEmpty()) {
                        viewModel.addBatch(batchName, selectedCourseId, selectedStudents.value.toList())
                        batchName = ""
                        selectedCourseId = ""
                        selectedStudentId = ""
                        selectedStudents.value = emptySet()
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Create Batch")
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.admissionsAndSmsTab(viewModel: InstituteOpsViewModel) {
    item {
        var formTitle by remember { mutableStateOf("") }
        var includeGuardian by remember { mutableStateOf(false) }
        HiFiCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Admission Form Templates", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = formTitle,
                    onValueChange = { formTitle = it },
                    label = { Text("Form Title") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NightSurfaceAlt,
                        unfocusedContainerColor = NightSurfaceAlt,
                        focusedTextColor = TextHigh,
                        unfocusedTextColor = TextHigh
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = includeGuardian, onCheckedChange = { includeGuardian = it })
                    Text("Include Guardian Name field", color = TextMuted)
                }
                Button(onClick = {
                    viewModel.createAdmissionForm(formTitle, includeGuardian)
                    formTitle = ""
                    includeGuardian = false
                }) {
                    Text("Create Template")
                }
            }
        }
    }

    items(viewModel.admissionForms.take(4)) { form ->
        HiFiCard {
            Text("• ${form.title} (${form.fields.size} fields)", color = TextMuted, modifier = Modifier.padding(12.dp))
        }
    }

    item {
        val selectedForm = viewModel.admissionForms.firstOrNull { it.id == viewModel.selectedAdmissionFormId }
        val fieldValues = remember { mutableStateOf(mapOf<String, String>()) }
        var showFormMenu by remember { mutableStateOf(false) }

        // Reset field values when form changes
        val currentFormId = viewModel.selectedAdmissionFormId
        val lastFormId = remember { mutableStateOf("") }
        if (currentFormId != lastFormId.value) {
            lastFormId.value = currentFormId
            fieldValues.value = selectedForm?.fields?.associate { field ->
                field.id to (field.placeholder.takeIf { it.isNotBlank() && field.type == AdmissionFieldType.SELECT }
                    ?: if (field.type == AdmissionFieldType.SELECT) field.options.firstOrNull().orEmpty() else "")
            } ?: emptyMap()
        }

        HiFiCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Submit Admission", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                Box {
                    Button(onClick = { showFormMenu = true }) {
                        Text(selectedForm?.title ?: "Select Form")
                    }
                    DropdownMenu(expanded = showFormMenu, onDismissRequest = { showFormMenu = false }) {
                        viewModel.admissionForms.forEach { form ->
                            DropdownMenuItem(
                                text = { Text(form.title) },
                                onClick = {
                                    viewModel.setSelectedFormId(form.id)
                                    showFormMenu = false
                                }
                            )
                        }
                    }
                }

                selectedForm?.fields?.forEach { field ->
                    val value = fieldValues.value[field.id] ?: ""
                    val label = "${field.label}${if (field.required) " *" else ""}"

                    when (field.type) {
                        AdmissionFieldType.SELECT -> {
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedTextField(
                                    value = value.ifBlank { field.options.firstOrNull() ?: "" },
                                    onValueChange = {},
                                    label = { Text(label) },
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    field.options.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                fieldValues.value = fieldValues.value + (field.id to option)
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                                // Make the whole field clickable
                                Box(modifier = Modifier.matchParentSize().clickable { expanded = true })
                            }
                        }
                        else -> {
                            OutlinedTextField(
                                value = value,
                                onValueChange = { newVal ->
                                    fieldValues.value = fieldValues.value + (field.id to newVal)
                                },
                                label = { Text(label) },
                                placeholder = { if (field.placeholder.isNotBlank()) Text(field.placeholder, color = TextMuted) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = field.type != AdmissionFieldType.TEXTAREA
                            )
                        }
                    }
                }

                Button(onClick = {
                    viewModel.submitAdmission(fieldValues.value)
                    // Reset all fields
                    fieldValues.value = selectedForm?.fields?.associate { field ->
                        field.id to if (field.type == AdmissionFieldType.SELECT) field.options.firstOrNull().orEmpty() else ""
                    } ?: emptyMap()
                }) {
                    Text("Submit")
                }
            }
        }
    }

    items(viewModel.admissionSubmissions.take(10)) { submission ->
        HiFiCard {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            submission.studentName.ifBlank { "Unknown Applicant" },
                            color = TextHigh,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (submission.uniqueStudentId.isNotBlank()) {
                            Text(
                                "ID: ${submission.uniqueStudentId}",
                                color = TextMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            "Submitted: ${submission.submittedOn}",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                        val statusColor = when (submission.status) {
                            AdmissionStatus.ADMITTED -> Color(0xFF3FD090)
                            AdmissionStatus.REJECTED -> Color(0xFFF25863)
                            AdmissionStatus.REVIEWED, AdmissionStatus.UNDER_REVIEW -> Color(0xFFF3C845)
                            else -> TextMuted
                        }
                        Text(
                            submission.status.name,
                            color = statusColor,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (submission.status == AdmissionStatus.SUBMITTED || submission.status == AdmissionStatus.UNDER_REVIEW) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { viewModel.reviewAdmission(submission.id, AdmissionStatus.REVIEWED) }) {
                                Text("Review", style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = { viewModel.reviewAdmission(submission.id, AdmissionStatus.ADMITTED) }) {
                                Text("Admit", color = Color(0xFF3FD090), style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = { viewModel.reviewAdmission(submission.id, AdmissionStatus.REJECTED) }) {
                                Text("Reject", color = Color(0xFFF25863), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }

    item {
        var audienceValue by remember { mutableStateOf("") }
        var smsMessage by remember { mutableStateOf("") }
        var showAudienceMenu by remember { mutableStateOf(false) }

        HiFiCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SMS Alerts", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                Box {
                    Button(onClick = { showAudienceMenu = true }) {
                        Text("Audience: ${viewModel.selectedAudience.name}")
                    }
                    DropdownMenu(expanded = showAudienceMenu, onDismissRequest = { showAudienceMenu = false }) {
                        SmsAudience.entries.forEach { audience ->
                            DropdownMenuItem(
                                text = { Text(audience.name) },
                                onClick = {
                                    viewModel.setAudience(audience)
                                    showAudienceMenu = false
                                }
                            )
                        }
                    }
                }
                if (viewModel.selectedAudience != SmsAudience.ALL) {
                    OutlinedTextField(
                        value = audienceValue,
                        onValueChange = { audienceValue = it },
                        label = {
                            val label = when (viewModel.selectedAudience) {
                                SmsAudience.SINGLE_ROLL -> "Roll Number"
                                SmsAudience.CATEGORY -> "Category ID"
                                SmsAudience.BATCH -> "Batch ID"
                                SmsAudience.ALL -> ""
                            }
                            Text(label)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = smsMessage,
                    onValueChange = { smsMessage = it },
                    label = { Text("Message") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = {
                    viewModel.sendSms(audienceValue, smsMessage)
                    smsMessage = ""
                }) {
                    Text("Send SMS")
                }
            }
        }
    }

    items(viewModel.smsAlerts.take(10)) { alert ->
        HiFiCard {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "To: ${alert.audience.name}${if (alert.audienceValue.isNotBlank() && alert.audience != SmsAudience.ALL) " (${alert.audienceValue})" else ""}",
                        color = TextHigh,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "${alert.recipientsCount} recipient(s)",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    alert.message,
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Sent: ${alert.sentOn}",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.lifecycleTab(viewModel: InstituteOpsViewModel) {
    item {
        var categoryName by remember { mutableStateOf("") }
        var categoryDescription by remember { mutableStateOf("") }
        val selectedStudents = remember { mutableStateOf(setOf<String>()) }

        HiFiCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Student Categories", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(categoryName, { categoryName = it }, label = { Text("Category Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(categoryDescription, { categoryDescription = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                viewModel.students.take(8).forEach { student ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = student.id in selectedStudents.value,
                            onCheckedChange = { checked ->
                                selectedStudents.value = if (checked) selectedStudents.value + student.id else selectedStudents.value - student.id
                            }
                        )
                        Text("${student.name} (${student.rollNo})", color = TextMuted)
                    }
                }
                Button(onClick = {
                    viewModel.createCategory(categoryName, categoryDescription, selectedStudents.value.toList())
                    categoryName = ""
                    categoryDescription = ""
                    selectedStudents.value = emptySet()
                }) {
                    Text("Create Category")
                }
            }
        }
    }

    items(viewModel.categories.take(10)) { category ->
        var expanded by remember { mutableStateOf(false) }
        val studentNames = viewModel.studentNamesForCategory(category.id)
        HiFiCard {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(category.name, color = TextHigh, fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium)
                        if (category.description.isNotBlank()) {
                            Text(category.description, color = TextMuted,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${category.studentIds.size} student(s)", color = TextMuted,
                            style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { expanded = !expanded }) {
                        Text(if (expanded) "Hide ▲" else "Show ▼", color = TextHigh,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (expanded) {
                    if (studentNames.isEmpty()) {
                        Text("No students assigned yet.", color = TextMuted,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp))
                    } else {
                        studentNames.forEachIndexed { i, name ->
                            Text("${i + 1}. $name", color = TextMuted,
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    item {
        var selectedStudentId by remember { mutableStateOf("") }
        var creditsText by remember { mutableStateOf("120") }
        var convocationDate by remember { mutableStateOf("2026-06-30") }
        var showStudentMenu by remember { mutableStateOf(false) }

        HiFiCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Graduation Facilities", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                Box {
                    Button(onClick = { showStudentMenu = true }) {
                        Text(viewModel.students.firstOrNull { it.id == selectedStudentId }?.name ?: "Select Student")
                    }
                    DropdownMenu(expanded = showStudentMenu, onDismissRequest = { showStudentMenu = false }) {
                        viewModel.students.forEach { student ->
                            DropdownMenuItem(
                                text = { Text("${student.name} (${student.rollNo})") },
                                onClick = {
                                    selectedStudentId = student.id
                                    showStudentMenu = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(creditsText, { creditsText = it }, label = { Text("Earned Credits") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val credits = creditsText.toIntOrNull() ?: 0
                        if (selectedStudentId.isNotBlank()) {
                            viewModel.updateCredits(selectedStudentId, credits)
                        }
                    }) {
                        Text("Update Credits")
                    }
                    Button(onClick = {
                        if (selectedStudentId.isNotBlank()) {
                            viewModel.markGraduated(selectedStudentId, convocationDate)
                        }
                    }) {
                        Text("Mark Graduated")
                    }
                }
                OutlinedTextField(convocationDate, { convocationDate = it }, label = { Text("Convocation Date (yyyy-mm-dd)") }, modifier = Modifier.fillMaxWidth())
            }
        }
    }

    items(viewModel.graduationRecords.take(8)) { record ->
        HiFiCard {
            val statusColor = when (record.status) {
                GraduationStatus.GRADUATED -> Color(0xFF44D087)
                GraduationStatus.ELIGIBLE -> Color(0xFFF4C646)
                GraduationStatus.IN_PROGRESS -> TextMuted
            }
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    viewModel.studentNameById(record.studentId),
                    color = TextHigh,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Credits: ${record.earnedCredits} / ${record.requiredCredits}",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Status: ${record.status.name}",
                    color = statusColor,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                record.convocationDate?.let {
                    Text("Convocation: $it", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.newsTab(viewModel: InstituteOpsViewModel) {
    item {
        var newsTitle by remember { mutableStateOf("") }
        var newsCategory by remember { mutableStateOf("General") }
        var showCategoryMenu by remember { mutableStateOf(false) }

        HiFiCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Manage News", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                
                OutlinedTextField(
                    value = newsTitle,
                    onValueChange = { newsTitle = it },
                    label = { Text("News Title") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NightSurfaceAlt,
                        unfocusedContainerColor = NightSurfaceAlt,
                        focusedTextColor = TextHigh,
                        unfocusedTextColor = TextHigh
                    )
                )
                
                Box {
                    Button(onClick = { showCategoryMenu = true }) {
                        Text("Category: $newsCategory")
                    }
                    DropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                        listOf("General", "Academics", "Attendance", "Results", "Exams", "Events", "Holidays").forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    newsCategory = category
                                    showCategoryMenu = false
                                }
                            )
                        }
                    }
                }
                
                Button(onClick = {
                    if (newsTitle.isNotBlank()) {
                        viewModel.addNews(newsTitle, newsCategory)
                        newsTitle = ""
                        newsCategory = "General"
                    }
                }) {
                    Text("Add News")
                }
            }
        }
    }

    items(viewModel.dashboardNews.take(10)) { news ->
        HiFiCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(news.title, color = TextHigh, style = MaterialTheme.typography.bodyMedium)
                    Text("${news.category} - ${news.postedOn}", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = { viewModel.deleteNews(news.id) }) {
                    Text("Delete", color = Color(0xFFE74C3C))
                }
            }
        }
    }
}
