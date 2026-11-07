package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChannelType
import com.example.data.model.DefectSeverity
import com.example.data.model.ExecutionStatus
import com.example.data.model.TestCaseEntity
import com.example.data.model.TestExecutionEntity
import com.example.data.model.TestRunEntity
import com.example.ui.TestTrackViewModel
import com.example.ui.components.ChannelBadge
import com.example.ui.components.MultiSegmentProgressBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.StatusBlocked
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusPassed
import com.example.ui.theme.StatusRetest
import com.example.ui.theme.StatusUntested

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestRunsScreen(
    viewModel: TestTrackViewModel,
    onNavigateToDefectCreation: (testCaseId: Long?, runId: Long?, title: String, channel: ChannelType) -> Unit,
    modifier: Modifier = Modifier
) {
    val testRuns by viewModel.testRuns.collectAsStateWithLifecycle()
    val testCases by viewModel.testCases.collectAsStateWithLifecycle()
    val executions by viewModel.executions.collectAsStateWithLifecycle()
    val selectedRunId by viewModel.selectedRunId.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()

    var showCreateRunDialog by remember { mutableStateOf(false) }
    var executingItem by remember { mutableStateOf<Pair<TestExecutionEntity, TestCaseEntity?>?>(null) }
    var statusFilter by remember { mutableStateOf<ExecutionStatus?>(null) }

    val caseMap = remember(testCases) { testCases.associateBy { it.id } }
    val currentRun = testRuns.firstOrNull { it.id == selectedRunId } ?: testRuns.firstOrNull()

    // Filter executions for current run
    val runExecs = executions.filter { it.runId == currentRun?.id }
    val filteredExecs = if (statusFilter == null) {
        runExecs
    } else {
        runExecs.filter { it.status == statusFilter }
    }

    val passedCount = runExecs.count { it.status == ExecutionStatus.PASSED }
    val failedCount = runExecs.count { it.status == ExecutionStatus.FAILED }
    val blockedCount = runExecs.count { it.status == ExecutionStatus.BLOCKED }
    val untestedCount = runExecs.count { it.status == ExecutionStatus.UNTESTED }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateRunDialog = true },
                containerColor = MpesaGreen,
                contentColor = Color.White,
                modifier = Modifier.testTag("create_test_run_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Test Cycle")
            }
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .testTag("test_runs_screen")
        ) {
            // Run Selector Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Active Test Execution Cycle",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = currentRun?.name ?: "No Run Selected",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = currentRun?.environment ?: "SIT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    MultiSegmentProgressBar(
                        passed = passedCount,
                        failed = failedCount,
                        blocked = blockedCount,
                        untested = untestedCount
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "✔ $passedCount Passed", fontSize = 11.sp, color = StatusPassed, fontWeight = FontWeight.Bold)
                        Text(text = "✖ $failedCount Failed", fontSize = 11.sp, color = StatusFailed, fontWeight = FontWeight.Bold)
                        Text(text = "⊘ $blockedCount Blocked", fontSize = 11.sp, color = StatusBlocked, fontWeight = FontWeight.Bold)
                        Text(text = "◌ $untestedCount Untested", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            // Status Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { statusFilter = null },
                    label = { Text("All (${runExecs.size})", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = statusFilter == ExecutionStatus.UNTESTED,
                    onClick = { statusFilter = if (statusFilter == ExecutionStatus.UNTESTED) null else ExecutionStatus.UNTESTED },
                    label = { Text("Untested ($untestedCount)", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = statusFilter == ExecutionStatus.FAILED,
                    onClick = { statusFilter = if (statusFilter == ExecutionStatus.FAILED) null else ExecutionStatus.FAILED },
                    label = { Text("Failed ($failedCount)", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = statusFilter == ExecutionStatus.PASSED,
                    onClick = { statusFilter = if (statusFilter == ExecutionStatus.PASSED) null else ExecutionStatus.PASSED },
                    label = { Text("Passed ($passedCount)", fontSize = 11.sp) }
                )
            }

            // Executions List
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredExecs, key = { it.id }) { execution ->
                    val tc = caseMap[execution.testCaseId]
                    ExecutionItemCard(
                        execution = execution,
                        testCase = tc,
                        onQuickStatus = { newStatus ->
                            viewModel.recordExecution(
                                execution = execution,
                                newStatus = newStatus,
                                actualResult = "Quick verified in run: ${newStatus.label}"
                            )
                        },
                        onOpenExecuteModal = {
                            executingItem = Pair(execution, tc)
                        }
                    )
                }
            }
        }
    }

    // Interactive Execute Dialog
    executingItem?.let { (exec, tc) ->
        ExecuteTestCaseDialog(
            execution = exec,
            testCase = tc,
            onDismiss = { executingItem = null },
            onSave = { status, notes, duration ->
                viewModel.recordExecution(exec, status, notes, duration)
                executingItem = null
            },
            onLogBug = {
                onNavigateToDefectCreation(
                    tc?.id,
                    exec.runId,
                    "Failure in ${tc?.customId}: ${tc?.title}",
                    exec.executedChannel
                )
                executingItem = null
            }
        )
    }

    // Create New Run Dialog
    if (showCreateRunDialog) {
        CreateTestRunDialog(
            onDismiss = { showCreateRunDialog = false },
            onConfirm = { name, env, channel ->
                viewModel.createTestRun(name, env, channel)
                showCreateRunDialog = false
            }
        )
    }
}

@Composable
fun ExecutionItemCard(
    execution: TestExecutionEntity,
    testCase: TestCaseEntity?,
    onQuickStatus: (ExecutionStatus) -> Unit,
    onOpenExecuteModal: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exec_card_${execution.id}"),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = testCase?.customId ?: "TC-${execution.testCaseId}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MpesaGreen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(status = execution.status)
                }
                ChannelBadge(channel = execution.executedChannel)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = testCase?.title ?: "Manual Test Case",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            if (execution.actualResult.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Result: ${execution.actualResult}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }

            if (execution.linkedDefectIds.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BugReport, contentDescription = null, tint = StatusFailed, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Linked Defects: ${execution.linkedDefectIds}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusFailed
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (execution.executedBy.isNotBlank()) "Tester: ${execution.executedBy}" else "Untested",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                // Quick Action Buttons: Pass, Fail, Block, or Detailed Execute
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { onQuickStatus(ExecutionStatus.PASSED) },
                        modifier = Modifier
                            .size(32.dp)
                            .background(StatusPassed.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Pass", tint = StatusPassed, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = { onQuickStatus(ExecutionStatus.FAILED) },
                        modifier = Modifier
                            .size(32.dp)
                            .background(StatusFailed.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Fail", tint = StatusFailed, modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(
                        onClick = onOpenExecuteModal,
                        modifier = Modifier.height(32.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("Execute...", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ExecuteTestCaseDialog(
    execution: TestExecutionEntity,
    testCase: TestCaseEntity?,
    onDismiss: () -> Unit,
    onSave: (ExecutionStatus, String, Int) -> Unit,
    onLogBug: () -> Unit
) {
    var selectedStatus by remember { mutableStateOf(execution.status) }
    var actualResultNotes by remember { mutableStateOf(execution.actualResult) }
    var durationText by remember { mutableStateOf(if (execution.durationSeconds > 0) execution.durationSeconds.toString() else "30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text = "Execute: ${testCase?.customId ?: ""}", fontSize = 12.sp, color = MpesaGreen, fontWeight = FontWeight.Bold)
                Text(text = testCase?.title ?: "Test Case", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                ChannelBadge(channel = execution.executedChannel)
                Spacer(modifier = Modifier.height(10.dp))

                Text(text = "Record Test Result:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        ExecutionStatus.PASSED,
                        ExecutionStatus.FAILED,
                        ExecutionStatus.BLOCKED,
                        ExecutionStatus.RETEST
                    ).forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label, fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = actualResultNotes,
                    onValueChange = { actualResultNotes = it },
                    label = { Text("Actual Result / Verification Notes") },
                    placeholder = { Text("e.g. Hakikisha name confirmed in 1.4s over *334#") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("actual_result_input")
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Execution Time (Seconds)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedStatus == ExecutionStatus.FAILED || selectedStatus == ExecutionStatus.BLOCKED) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onLogBug,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusFailed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("log_bug_from_exec_button")
                    ) {
                        Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Log Defect For This Test")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val duration = durationText.toIntOrNull() ?: 30
                    onSave(selectedStatus, actualResultNotes, duration)
                },
                modifier = Modifier.testTag("save_execution_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
            ) {
                Text("Save Execution")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CreateTestRunDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, environment: String, targetChannel: String) -> Unit
) {
    var runName by remember { mutableStateOf("Sprint Cycle ${System.currentTimeMillis() % 1000}") }
    var environment by remember { mutableStateOf("SIT-Telecom-PreProd") }
    var selectedChannel by remember { mutableStateOf("ALL") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start New Test Run Cycle", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = runName,
                    onValueChange = { runName = it },
                    label = { Text("Test Run Cycle Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = environment,
                    onValueChange = { environment = it },
                    label = { Text("Target Environment (SIT, Sandbox, Staging)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "Channel Scope:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedChannel = "ALL" },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selectedChannel == "ALL", onClick = { selectedChannel = "ALL" })
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("All 4 Channels (Consumer & Merchant)", fontSize = 12.sp)
                }
                ChannelType.entries.forEach { ch ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedChannel = ch.name },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedChannel == ch.name, onClick = { selectedChannel = ch.name })
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${ch.displayName} (${ch.shortCode})", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (runName.isNotBlank()) {
                        onConfirm(runName, environment, selectedChannel)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
            ) {
                Text("Create Cycle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
