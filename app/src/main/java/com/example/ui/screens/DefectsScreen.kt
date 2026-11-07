package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChannelType
import com.example.data.model.DefectEntity
import com.example.data.model.DefectSeverity
import com.example.data.model.DefectStatus
import com.example.data.model.PlatformType
import com.example.ui.TestTrackViewModel
import com.example.ui.components.ChannelBadge
import com.example.ui.components.DefectStatusBadge
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.StatusFailed

@Composable
fun DefectsScreen(
    viewModel: TestTrackViewModel,
    initialChannelFilter: String? = null,
    prefillTestCaseId: Long? = null,
    prefillRunId: Long? = null,
    prefillTitle: String? = null,
    prefillChannel: ChannelType? = null,
    modifier: Modifier = Modifier
) {
    val defects by viewModel.defects.collectAsStateWithLifecycle()
    val selectedProjectId by viewModel.selectedProjectId.collectAsStateWithLifecycle()

    var selectedStatusTab by remember { mutableStateOf<DefectStatus?>(null) }
    var selectedChannel by remember { mutableStateOf(initialChannelFilter ?: "ALL") }
    var showCreateDialog by remember { mutableStateOf(prefillTitle != null) }
    var viewingDefect by remember { mutableStateOf<DefectEntity?>(null) }

    val filteredDefects = defects.filter { def ->
        val projectMatch = selectedProjectId == null || def.projectId == selectedProjectId
        val statusMatch = selectedStatusTab == null || def.status == selectedStatusTab
        val channelMatch = selectedChannel == "ALL" || def.channel.name == selectedChannel
        projectMatch && statusMatch && channelMatch
    }

    val openBugsCount = defects.count { it.status != DefectStatus.CLOSED && it.status != DefectStatus.RESOLVED }
    val criticalCount = defects.count { it.severity == DefectSeverity.CRITICAL && it.status != DefectStatus.CLOSED }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = StatusFailed,
                contentColor = Color.White,
                modifier = Modifier.testTag("report_defect_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Report Defect")
            }
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .testTag("defects_screen")
        ) {
            // Defect Status Tabs Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedStatusTab == null,
                    onClick = { selectedStatusTab = null },
                    label = { Text("All Defects (${defects.size})", fontSize = 11.sp) }
                )
                DefectStatus.entries.forEach { status ->
                    val count = defects.count { it.status == status }
                    FilterChip(
                        selected = selectedStatusTab == status,
                        onClick = { selectedStatusTab = if (selectedStatusTab == status) null else status },
                        label = { Text("${status.label} ($count)", fontSize = 11.sp) }
                    )
                }
            }

            // Channel Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedChannel == "ALL",
                    onClick = { selectedChannel = "ALL" },
                    label = { Text("All Channels", fontSize = 11.sp) }
                )
                ChannelType.entries.forEach { ch ->
                    val chCount = defects.count { it.channel == ch }
                    FilterChip(
                        selected = selectedChannel == ch.name,
                        onClick = { selectedChannel = ch.name },
                        label = { Text("${ch.displayName} ($chCount)", fontSize = 11.sp) }
                    )
                }
            }

            // Bug Summary Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$openBugsCount Open Defects • $criticalCount Critical",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (criticalCount > 0) StatusFailed else Color.DarkGray
                )
            }

            // Defects List
            if (filteredDefects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.BugReport,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No defects found in this filter", fontWeight = FontWeight.SemiBold, color = Color.Gray)
                        Text("Tap + to log an issue found in test runs", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredDefects, key = { it.id }) { defect ->
                        DefectCard(
                            defect = defect,
                            onClick = { viewingDefect = defect },
                            onTransitionStatus = { newStatus ->
                                viewModel.updateDefectStatus(defect, newStatus)
                            }
                        )
                    }
                }
            }
        }
    }

    // Detail & Lifecycle Dialog
    viewingDefect?.let { def ->
        DefectDetailDialog(
            defect = def,
            onDismiss = { viewingDefect = null },
            onUpdateStatus = { newStatus, notes ->
                viewModel.updateDefectStatus(def, newStatus, notes)
                viewingDefect = null
            },
            onDelete = {
                viewModel.deleteDefect(def)
                viewingDefect = null
            }
        )
    }

    // Create Defect Dialog
    if (showCreateDialog) {
        CreateDefectDialog(
            projectId = selectedProjectId ?: 1L,
            initialTestCaseId = prefillTestCaseId,
            initialRunId = prefillRunId,
            initialTitle = prefillTitle ?: "",
            initialChannel = prefillChannel ?: ChannelType.CONSUMER_USSD,
            onDismiss = { showCreateDialog = false },
            onSave = { customId, pId, tcId, runId, title, desc, platform, channel, severity, steps, exp, act, assignee ->
                viewModel.createDefect(
                    customId = customId,
                    projectId = pId,
                    testCaseId = tcId,
                    testRunId = runId,
                    title = title,
                    description = desc,
                    platform = platform,
                    channel = channel,
                    severity = severity,
                    stepsToReproduce = steps,
                    expectedResult = exp,
                    actualResult = act,
                    assignee = assignee
                )
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun DefectCard(
    defect: DefectEntity,
    onClick: () -> Unit,
    onTransitionStatus: (DefectStatus) -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("defect_card_${defect.customId}"),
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
                        text = defect.customId,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = StatusFailed
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    SeverityBadge(severity = defect.severity)
                }
                ChannelBadge(channel = defect.channel)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = defect.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            if (defect.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = defect.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DefectStatusBadge(status = defect.status)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Assignee: ${defect.assignee}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                when (defect.status) {
                    DefectStatus.NEW -> {
                        Surface(
                            color = Color(0xFFE0F2FE),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.clickable { onTransitionStatus(DefectStatus.IN_PROGRESS) }
                        ) {
                            Text("▶ Start", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    DefectStatus.IN_PROGRESS -> {
                        Surface(
                            color = Color(0xFFDCFCE7),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.clickable { onTransitionStatus(DefectStatus.RESOLVED) }
                        ) {
                            Text("✔ Resolve", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    DefectStatus.RESOLVED -> {
                        Surface(
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.clickable { onTransitionStatus(DefectStatus.CLOSED) }
                        ) {
                            Text("✓ Close", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    DefectStatus.CLOSED -> {
                        Surface(
                            color = Color(0xFFFFEDD5),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.clickable { onTransitionStatus(DefectStatus.REOPENED) }
                        ) {
                            Text("↺ Reopen", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2410C), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
fun DefectDetailDialog(
    defect: DefectEntity,
    onDismiss: () -> Unit,
    onUpdateStatus: (DefectStatus, String) -> Unit,
    onDelete: () -> Unit
) {
    var selectedStatus by remember { mutableStateOf(defect.status) }
    var resolutionNotes by remember { mutableStateOf(defect.resolutionNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = defect.customId, fontSize = 12.sp, color = StatusFailed, fontWeight = FontWeight.Bold)
                    Text(text = defect.title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Bug", tint = Color.Red)
                }
            }
        },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChannelBadge(channel = defect.channel)
                        SeverityBadge(severity = defect.severity)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Reproduction Steps:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = defect.stepsToReproduce, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Expected Behavior:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = defect.expectedResult, fontSize = 12.sp, color = MpesaGreen)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Actual Behavior:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = defect.actualResult, fontSize = 12.sp, color = StatusFailed)

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Transition Defect Lifecycle Status:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                }

                items(DefectStatus.entries) { st ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStatus = st }
                            .padding(vertical = 2.dp)
                    ) {
                        RadioButton(selected = selectedStatus == st, onClick = { selectedStatus = st })
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = st.label, fontSize = 12.sp)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = resolutionNotes,
                        onValueChange = { resolutionNotes = it },
                        label = { Text("Resolution / Triage Notes") },
                        placeholder = { Text("e.g. Patch deployed to SIT switch; radio timeout lowered to 20s") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Reported by ${defect.reportedBy} • Assigned to ${defect.assignee}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onUpdateStatus(selectedStatus, resolutionNotes) },
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
            ) {
                Text("Update Lifecycle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun CreateDefectDialog(
    projectId: Long,
    initialTestCaseId: Long?,
    initialRunId: Long?,
    initialTitle: String,
    initialChannel: ChannelType,
    onDismiss: () -> Unit,
    onSave: (
        customId: String,
        projectId: Long,
        testCaseId: Long?,
        testRunId: Long?,
        title: String,
        desc: String,
        platform: PlatformType,
        channel: ChannelType,
        severity: DefectSeverity,
        steps: String,
        expected: String,
        actual: String,
        assignee: String
    ) -> Unit
) {
    var customId by remember { mutableStateOf("BUG-MP-${System.currentTimeMillis() % 1000}") }
    var title by remember { mutableStateOf(initialTitle) }
    var description by remember { mutableStateOf("") }
    var selectedChannel by remember { mutableStateOf(initialChannel) }
    var selectedSeverity by remember { mutableStateOf(DefectSeverity.MAJOR) }
    var stepsToReproduce by remember { mutableStateOf("1. Dial channel endpoint\n2. Perform transaction\n3. Observe error") }
    var expectedResult by remember { mutableStateOf("Transaction processes successfully with valid receipt") }
    var actualResult by remember { mutableStateOf("Session terminates unexpectedly with error code") }
    var assignee by remember { mutableStateOf("M-Pesa Core Switch Team") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log New Defect / Bug", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                item {
                    OutlinedTextField(
                        value = customId,
                        onValueChange = { customId = it },
                        label = { Text("Defect ID (e.g. BUG-MP-105)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Defect Summary") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bug_title_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = "Channel Impacted:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    ChannelType.entries.forEach { ch ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedChannel = ch }
                                .padding(vertical = 2.dp)
                        ) {
                            RadioButton(selected = selectedChannel == ch, onClick = { selectedChannel = ch })
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "${ch.displayName} (${ch.shortCode})", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Severity:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DefectSeverity.entries.forEach { sev ->
                            FilterChip(
                                selected = selectedSeverity == sev,
                                onClick = { selectedSeverity = sev },
                                label = { Text(sev.label, fontSize = 10.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = stepsToReproduce,
                        onValueChange = { stepsToReproduce = it },
                        label = { Text("Steps to Reproduce") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = expectedResult,
                        onValueChange = { expectedResult = it },
                        label = { Text("Expected Result") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = actualResult,
                        onValueChange = { actualResult = it },
                        label = { Text("Actual Result") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = assignee,
                        onValueChange = { assignee = it },
                        label = { Text("Assignee Team / Developer") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            customId,
                            projectId,
                            initialTestCaseId,
                            initialRunId,
                            title,
                            description,
                            selectedChannel.platform,
                            selectedChannel,
                            selectedSeverity,
                            stepsToReproduce,
                            expectedResult,
                            actualResult,
                            assignee
                        )
                    }
                },
                modifier = Modifier.testTag("save_defect_button"),
                colors = ButtonDefaults.buttonColors(containerColor = StatusFailed)
            ) {
                Text("Log Defect")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
