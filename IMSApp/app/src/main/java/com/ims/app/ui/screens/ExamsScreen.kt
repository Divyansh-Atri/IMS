package com.ims.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.ui.components.DatePickerInputField
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.viewmodel.ExamsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamsScreen(
    onBack: () -> Unit,
    viewModel: ExamsViewModel = viewModel()
) {
    val selectedExam = viewModel.exams.firstOrNull { it.id == viewModel.selectedExamId }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Examinations") })
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.07f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Create New Exam", fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = viewModel.title,
                            onValueChange = { viewModel.title = it },
                            label = { Text("Exam Title") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = viewModel.type,
                            onValueChange = { viewModel.type = it },
                            label = { Text("Exam Type") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DatePickerInputField(
                            value = viewModel.date,
                            onDateSelected = { viewModel.date = it },
                            label = "Date",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Exam Components",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Add all components manually (example: Theory, Lab). Weight total must be 100%.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = viewModel.componentName,
                            onValueChange = { viewModel.componentName = it },
                            label = { Text("Component Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = viewModel.componentMaxMarks,
                                onValueChange = { viewModel.componentMaxMarks = it },
                                label = { Text("Max Marks") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = viewModel.componentWeightage,
                                onValueChange = { viewModel.componentWeightage = it },
                                label = { Text("Weight %") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = viewModel::addComponent, modifier = Modifier.weight(1f)) {
                                Text("Add Component")
                            }
                            Text(
                                text = "Total weight: ${viewModel.draftComponents.sumOf { it.weightage }}%",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (viewModel.draftComponents.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            viewModel.draftComponents.forEachIndexed { index, component ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${component.name}: ${component.maxMarks} (${component.weightage}%)",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(onClick = { viewModel.removeComponent(index) }) {
                                            Text("Remove")
                                        }
                                    }
                                }
                            }
                        }

                        Button(onClick = viewModel::createExam, modifier = Modifier.fillMaxWidth()) {
                            Text("Create Exam")
                        }
                    }
                }
            }

            if (viewModel.publishMessage.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f))
                    ) {
                        Text(
                            viewModel.publishMessage,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                Text("Created Exams", style = MaterialTheme.typography.titleMedium)
            }

            items(viewModel.exams, key = { it.id }) { exam ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("${exam.id} - ${exam.title}", fontWeight = FontWeight.SemiBold)
                        Text("Type: ${exam.type} | Date: ${exam.date}")
                        exam.components.forEach {
                            Text("${it.name}: ${it.maxMarks} marks (${it.weightage}%)", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.selectExam(exam.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Select")
                            }
                            Button(
                                onClick = {
                                    viewModel.selectExam(exam.id)
                                    viewModel.publishResults()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Publish Results")
                            }
                        }
                    }
                }
            }

            if (selectedExam != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Selected Exam: ${selectedExam.id} - ${selectedExam.title}",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Define grade ranges manually. The system will auto-assign grades from these ranges.",
                                style = MaterialTheme.typography.bodySmall
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = viewModel.gradeMinPercent,
                                    onValueChange = { viewModel.gradeMinPercent = it },
                                    label = { Text("Min %") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = viewModel.gradeMaxPercent,
                                    onValueChange = { viewModel.gradeMaxPercent = it },
                                    label = { Text("Max %") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = viewModel.gradeLabel,
                                    onValueChange = { viewModel.gradeLabel = it },
                                    label = { Text("Grade") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = viewModel::addGradeRange, modifier = Modifier.weight(1f)) {
                                    Text("Add Range")
                                }
                                OutlinedButton(onClick = viewModel::saveGradeRanges, modifier = Modifier.weight(1f)) {
                                    Text("Save Ranges")
                                }
                            }

                            if (viewModel.gradeRanges.isNotEmpty()) {
                                viewModel.gradeRanges.forEachIndexed { index, range ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                "${range.grade}: ${range.minPercent}% - ${range.maxPercent}%",
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedButton(onClick = { viewModel.removeGradeRange(index) }) {
                                                Text("Remove")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Manual Marks Entry", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Enter marks manually for every student and component.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val horizontalScroll = rememberScrollState()
                            Column(modifier = Modifier.horizontalScroll(horizontalScroll)) {
                                viewModel.students.forEach { student ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text("${student.name} (${student.rollNo})", fontWeight = FontWeight.Medium)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                selectedExam.components.forEachIndexed { index, component ->
                                                    val value = viewModel.marksByStudentId[student.id]
                                                        ?.getOrNull(index)
                                                        .orEmpty()
                                                    OutlinedTextField(
                                                        value = value,
                                                        onValueChange = {
                                                            viewModel.updateStudentComponentMark(student.id, index, it)
                                                        },
                                                        label = { Text("${component.name} / ${component.maxMarks}") },
                                                        singleLine = true,
                                                        modifier = Modifier.width(160.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = viewModel::publishResults,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Publish Results")
                            }
                        }
                    }
                }
            }

            if (viewModel.publishedResults.isNotEmpty()) {
                item {
                    Text("Result Preview", style = MaterialTheme.typography.titleMedium)
                }

                items(viewModel.publishedResults, key = { it.student.id }) { result ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(result.student.name, fontWeight = FontWeight.Medium)
                                Text(result.student.rollNo, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                "${result.totalMarks}/${result.maxTotalMarks} | ${result.percentage}% (${result.grade})",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item {
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to Dashboard")
                }
            }
        }
    }
}
