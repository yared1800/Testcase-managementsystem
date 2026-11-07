package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.ExecutionStatus
import com.example.data.model.PlatformType
import com.example.data.model.Priority
import com.example.data.model.ProjectEntity
import com.example.data.model.TestCaseEntity
import com.example.data.model.TestStep
import com.example.data.model.TestType
import com.example.ui.TestTrackViewModel
import com.example.ui.components.ChannelBadge
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.StatusBlocked
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusPassed
import com.example.ui.theme.StatusUntested

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestCasesScreen(
    viewModel: TestTrackViewModel,
    initialChannelFilter: String? = null,
    modifier: Modifier = Modifier
) {
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val testCases by viewModel.testCases.collectAsStateWithLifecycle()
    val suites by viewModel.suites.collectAsStateWithLifecycle()
    val selectedProjectId by viewModel.selectedProjectId.collectAsStateWithLifecycle()

    var activeProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedChannel by remember { mutableStateOf(initialChannelFilter ?: "ALL") }
    var selectedAccountType by remember { mutableStateOf("ALL") }
    var docSampleTitle by remember { mutableStateOf<String?>(null) }
    var docSampleContent by remember { mutableStateOf<String?>(null) }
    var docSamplePlatform by remember { mutableStateOf(PlatformType.CONSUMER) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showDocAnalyzer by remember { mutableStateOf(false) }
    var showCreateProjectDialog by remember { mutableStateOf(false) }
    var viewingTestCase by remember { mutableStateOf<TestCaseEntity?>(null) }
    var editingRemarkTestCase by remember { mutableStateOf<TestCaseEntity?>(null) }

    // If activeProject is null and we have a selectedProjectId, match it
    val currentProject = activeProject ?: projects.firstOrNull { it.id == selectedProjectId }

    // Filtered test cases for the active project
    val projectTestCases = remember(testCases, currentProject, searchQuery, selectedChannel, selectedAccountType) {
        if (currentProject == null) emptyList()
        else {
            testCases.filter { tc ->
                val projectMatch = tc.projectId == currentProject.id
                val channelMatch = selectedChannel == "ALL" || tc.channel.name == selectedChannel
                val accountMatch = selectedAccountType == "ALL" || tc.accountType.contains(selectedAccountType, ignoreCase = true)
                val searchMatch = searchQuery.isBlank() ||
                        tc.title.contains(searchQuery, ignoreCase = true) ||
                        tc.customId.contains(searchQuery, ignoreCase = true) ||
                        tc.description.contains(searchQuery, ignoreCase = true) ||
                        tc.accountType.contains(searchQuery, ignoreCase = true) ||
                        tc.purchaseType.contains(searchQuery, ignoreCase = true) ||
                        tc.remark.contains(searchQuery, ignoreCase = true)
                projectMatch && channelMatch && accountMatch && searchMatch
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .testTag("test_cases_screen")
        ) {
            if (activeProject == null) {
                // ============================================================
                // VIEW 1: PROJECTS LIST & TOP GENERATION BANNER
                // ============================================================
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Feature 1: GENERATE NEW TEST CASE (Upload document option is directly visible!)
                    item {
                        ElevatedCard(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_test_case_banner")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "1. Generate New Test Case",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Upload requirement documents, journey specs, or add manually",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = MpesaGreen.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "AI Powered",
                                            color = MpesaGreen,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // VISIBLE UPLOAD DOCUMENT OPTION (Requirement 1.a)
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, MpesaGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                        .clickable {
                                            docSampleTitle = null
                                            docSampleContent = null
                                            showDocAnalyzer = true
                                        }
                                        .testTag("visible_upload_doc_option")
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(CircleShape)
                                                    .background(MpesaGreen),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.PhoneAndroid,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Upload Document (PDF, Word, PPT, or Journey Image)",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = MpesaGreen
                                                )
                                                Text(
                                                    text = "Extracts journey & BRD requirements to auto-generate test cases",
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF1E293B)
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    docSampleTitle = null
                                                    docSampleContent = null
                                                    showDocAnalyzer = true
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Text("Upload", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // File format support pills
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "Formats:", fontSize = 10.sp, color = Color(0xFF047857), fontWeight = FontWeight.SemiBold)
                                            listOf(".PDF", ".DOCX (Word)", ".PPTX (Slides)", ".PNG / .JPG (Flowchart)").forEach { fmt ->
                                                Surface(
                                                    color = MpesaGreen.copy(alpha = 0.1f),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = fmt,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MpesaGreen,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Divider(color = MpesaGreen.copy(alpha = 0.2f))
                                        Spacer(modifier = Modifier.height(8.dp))

                                        // 1-Tap Quick Sample Journey Test
                                        Text(
                                            text = "⚡ Instant Test: Tap to generate test cases from sample journeys:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF15803D)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(12.dp),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, MpesaGreen.copy(alpha = 0.3f)),
                                                modifier = Modifier.clickable {
                                                    docSampleTitle = "M-Pesa_LipaNaMpesa_Journey_BRD.pdf"
                                                    docSamplePlatform = PlatformType.CONSUMER
                                                    docSampleContent = "BUSINESS REQUIREMENT & USER JOURNEY SPECIFICATION:\n" +
                                                            "1. Consumer dials *334# to pay merchant via Buy Goods or Paybill. System prompts for Till Number.\n" +
                                                            "2. Hakikisha name confirmation pops up on USSD session. If subscriber pauses for > 20s, session cleanly times out.\n" +
                                                            "3. Consumer mobile app alternative: User scans store dynamic QR code, balance is verified, biometric touch signs transaction.\n" +
                                                            "4. Merchant Platform: Store cashier receives instant push alert on M-Pesa for Business App, and owner can dial *234# to check Till float."
                                                    showDocAnalyzer = true
                                                }
                                            ) {
                                                Text(
                                                    text = "⚡ Lipa na M-Pesa (BRD)",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MpesaGreen,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }

                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(12.dp),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f)),
                                                modifier = Modifier.clickable {
                                                    docSampleTitle = "Airtime_Bundle_Purchase_Specs.docx"
                                                    docSamplePlatform = PlatformType.CONSUMER
                                                    docSampleContent = "REQUIREMENT SPEC: AIRTIME & INTERNET BUNDLE PURCHASE:\n" +
                                                            "1. Main Account Purchase: User selects Tunukiwa 5GB data @ KES 500 for Self using M-Pesa Main Account balance.\n" +
                                                            "2. Reward Account Purchase (Bonga Points): User redeems 2,000 Bonga Points from Reward Account to Gift a 2GB bundle to another phone number.\n" +
                                                            "3. Consumer App Flow: Quick checkout with biometric verification, SMS confirmation within 3s."
                                                    showDocAnalyzer = true
                                                }
                                            ) {
                                                Text(
                                                    text = "⚡ Airtime & Bundles (Word)",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFB45309),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }

                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(12.dp),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF9333EA).copy(alpha = 0.4f)),
                                                modifier = Modifier.clickable {
                                                    docSampleTitle = "Merchant_Float_Settlement_Diagram.pptx"
                                                    docSamplePlatform = PlatformType.MERCHANT
                                                    docSampleContent = "MERCHANT PLATFORM USER JOURNEY SPECIFICATION:\n" +
                                                            "1. Till Float Inquiry: Store owner dials *234# to view Till balance with 4-digit Store PIN.\n" +
                                                            "2. Reversals: Store owner initiates transaction rollback for mistaken payment via *234# within 120 minutes.\n" +
                                                            "3. Business App Statements: Manager exports 30-day PDF ledger without app memory crash."
                                                    showDocAnalyzer = true
                                                }
                                            ) {
                                                Text(
                                                    text = "⚡ Merchant Float (PPT)",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF7E22CE),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showCreateDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Manual Case Entry", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { showCreateProjectDialog = true },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("+ Add Project", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Feature 2: VIEW EXISTING PROJECT (Lists project names)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "2. View Existing Projects (${projects.size})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Click a project to view test cases",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // List of Projects
                    items(projects, key = { it.id }) { project ->
                        val casesForProj = testCases.filter { it.projectId == project.id }
                        val passedCount = casesForProj.count { it.status == ExecutionStatus.PASSED }
                        val failedCount = casesForProj.count { it.status == ExecutionStatus.FAILED }
                        val blockedCount = casesForProj.count { it.status == ExecutionStatus.BLOCKED }
                        val untestedCount = casesForProj.count { it.status == ExecutionStatus.UNTESTED }

                        OutlinedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeProject = project
                                    viewModel.selectProject(project.id)
                                }
                                .testTag("project_item_${project.code}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = MpesaGreen.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = project.code,
                                                color = MpesaGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = project.targetRelease,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${casesForProj.size} Test Cases",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = MpesaGreen
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            Icons.Default.ArrowForward,
                                            contentDescription = "View",
                                            tint = MpesaGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = project.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (project.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = project.description,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(text = "✔ $passedCount Pass", fontSize = 11.sp, color = StatusPassed, fontWeight = FontWeight.SemiBold)
                                        Text(text = "✖ $failedCount Fail", fontSize = 11.sp, color = StatusFailed, fontWeight = FontWeight.SemiBold)
                                        Text(text = "⊘ $blockedCount Block", fontSize = 11.sp, color = StatusBlocked, fontWeight = FontWeight.SemiBold)
                                        Text(text = "◌ $untestedCount Untested", fontSize = 11.sp, color = Color.Gray)
                                    }

                                    Text(
                                        text = "Click to View Details →",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MpesaGreen
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // ============================================================
                // VIEW 2: PROJECT TEST CASES VIEW (EXACT COLUMNS REQUESTED)
                // ID, Name, Description, Precondition, Steps, Expected Result, Status, Remark
                // + Account Type & Purchase Type
                // ============================================================
                Column(modifier = Modifier.fillMaxSize()) {
                    // Project Breadcrumb & Back Header
                    Surface(
                        color = MpesaGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            IconButton(onClick = { activeProject = null }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Projects",
                                    tint = Color.White
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeProject?.name ?: "Project",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Code: ${activeProject?.code} • Release: ${activeProject?.targetRelease}",
                                    fontSize = 11.sp,
                                    color = Color(0xFFD4F8DE)
                                )
                            }
                            TextButton(onClick = { activeProject = null }) {
                                Text("All Projects", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }

                    // Visible Upload & New Case Actions
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showDocAnalyzer = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Upload Document", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showCreateDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ Manual Case", fontSize = 11.sp)
                        }
                    }

                    // Search & Channel Filter Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by ID, name, account type, purchase type...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    )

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
                            val chCount = testCases.count { it.projectId == (currentProject?.id ?: 0L) && it.channel == ch }
                            FilterChip(
                                selected = selectedChannel == ch.name,
                                onClick = { selectedChannel = ch.name },
                                label = { Text("${ch.displayName} ($chCount)", fontSize = 11.sp) }
                            )
                        }
                    }

                    // Account Type Filter Chips (Main Account vs Reward Account)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedAccountType == "ALL",
                            onClick = { selectedAccountType = "ALL" },
                            label = { Text("All Accounts", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedAccountType == "Main Account",
                            onClick = { selectedAccountType = if (selectedAccountType == "Main Account") "ALL" else "Main Account" },
                            label = { Text("💳 Main Account", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedAccountType == "Reward Account",
                            onClick = { selectedAccountType = if (selectedAccountType == "Reward Account") "ALL" else "Reward Account" },
                            label = { Text("🎁 Reward Account (Bonga)", fontSize = 11.sp) }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Columns: ID, Name, Description, Precondition, Steps, Expected, Status, Remark",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${projectTestCases.size} Cases",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MpesaGreen
                        )
                    }

                    // Test Cases List with Detailed Columns
                    if (projectTestCases.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.FormatListNumbered, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No test cases match filter criteria", fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text("Try selecting 'All Channels' or tap 'Upload Document'", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(projectTestCases, key = { it.id }) { tc ->
                                ProjectTestCaseRowCard(
                                    testCase = tc,
                                    onClick = { viewingTestCase = tc },
                                    onEditStatusAndRemark = { editingRemarkTestCase = tc },
                                    onQuickStatusChange = { newStatus ->
                                        viewModel.updateTestCaseStatusAndRemark(tc, newStatus, tc.remark)
                                    },
                                    onQuickRemarkAppend = { snippet ->
                                        val updated = if (tc.remark.isBlank()) snippet else "${tc.remark}; $snippet"
                                        viewModel.updateTestCaseStatusAndRemark(tc, tc.status, updated)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Detail Dialog
    viewingTestCase?.let { tc ->
        TestCaseDetailDialog(
            testCase = tc,
            onDismiss = { viewingTestCase = null },
            onDelete = {
                viewModel.deleteTestCase(tc)
                viewingTestCase = null
            }
        )
    }

    // Edit Remark & Status Dialog
    editingRemarkTestCase?.let { tc ->
        EditRemarkAndStatusDialog(
            testCase = tc,
            onDismiss = { editingRemarkTestCase = null },
            onSave = { newStatus, newRemark ->
                viewModel.updateTestCaseStatusAndRemark(tc, newStatus, newRemark)
                editingRemarkTestCase = null
            }
        )
    }

    // Create Test Case Dialog (Manual)
    if (showCreateDialog) {
        CreateTestCaseDialog(
            projectId = currentProject?.id ?: selectedProjectId ?: 1L,
            suites = suites,
            onDismiss = { showCreateDialog = false },
            onSave = { customId, suiteId, title, desc, pre, platform, channel, priority, type, steps, accType, purType, stat, rem ->
                viewModel.createTestCase(
                    customId = customId,
                    projectId = currentProject?.id ?: selectedProjectId ?: 1L,
                    suiteId = suiteId,
                    title = title,
                    description = desc,
                    preconditions = pre,
                    platform = platform,
                    channel = channel,
                    priority = priority,
                    testType = type,
                    steps = steps,
                    accountType = accType,
                    purchaseType = purType,
                    status = stat,
                    remark = rem
                )
                showCreateDialog = false
            }
        )
    }

    // Document & Journey AI Analyzer Dialog (Upload document option)
    if (showDocAnalyzer) {
        DocumentAnalyzerDialog(
            initialDocTitle = docSampleTitle,
            initialDocContent = docSampleContent,
            initialPlatform = docSamplePlatform,
            onDismiss = {
                showDocAnalyzer = false
                docSampleTitle = null
                docSampleContent = null
            },
            onGenerate = { docTitle, contentText, platform ->
                viewModel.generateTestCasesFromDocument(docTitle, contentText, platform)
                showDocAnalyzer = false
                docSampleTitle = null
                docSampleContent = null
            }
        )
    }

    // Create New Project Dialog
    if (showCreateProjectDialog) {
        CreateProjectDialog(
            onDismiss = { showCreateProjectDialog = false },
            onSave = { name, code, desc, release ->
                viewModel.createProject(name, code, desc, release)
                showCreateProjectDialog = false
            }
        )
    }
}

/**
 * Card displaying the testcase as requested:
 * ID, test case name, testcase description, Precondition, Steps, Expected result, Status, Remark columns,
 * plus Account Type (Main & Reward Account) and Purchase Type (Self, Gift, Bundle).
 */
@Composable
fun ProjectTestCaseRowCard(
    testCase: TestCaseEntity,
    onClick: () -> Unit,
    onEditStatusAndRemark: () -> Unit,
    onQuickStatusChange: (ExecutionStatus) -> Unit,
    onQuickRemarkAppend: (String) -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("test_case_row_${testCase.customId}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Row 1: ID, Channel, Priority, and Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MpesaGreen.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = testCase.customId,
                            color = MpesaGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    PriorityBadge(priority = testCase.priority)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChannelBadge(channel = testCase.channel)
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusBadge(status = testCase.status)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 2: Test Case Name
            Text(
                text = testCase.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Row 3: Test Case Description
            if (testCase.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Description: ${testCase.description}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 4: Precondition Column
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "Precondition:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (testCase.preconditions.isNotBlank()) testCase.preconditions else "None required",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 5: Steps & Expected Result Columns
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Steps (${testCase.steps.size}):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155)
                    )
                    testCase.steps.forEach { step ->
                        Text(
                            text = "${step.stepNumber}. ${step.description}",
                            fontSize = 11.sp,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "   ➜ Expected: ${step.expectedResult}",
                            fontSize = 10.sp,
                            color = MpesaGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 6: Consumer / Merchant Specific Columns: Account Type & Purchase Type
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Color(0xFFE0F2FE),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(7.dp)) {
                        Text(text = "Account Type:", fontSize = 9.sp, color = Color(0xFF0369A1), fontWeight = FontWeight.Bold)
                        Text(text = testCase.accountType, fontSize = 11.sp, color = Color(0xFF0C4A6E), fontWeight = FontWeight.SemiBold)
                    }
                }

                Surface(
                    color = Color(0xFFFEF3C7),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(7.dp)) {
                        Text(text = "Purchase Type:", fontSize = 9.sp, color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                        Text(text = testCase.purchaseType, fontSize = 11.sp, color = Color(0xFF78350F), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Quick Status Buttons Row (Direct 1-tap execution)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Status:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(
                        Triple(ExecutionStatus.PASSED, "✔ Pass", StatusPassed),
                        Triple(ExecutionStatus.FAILED, "✖ Fail", StatusFailed),
                        Triple(ExecutionStatus.BLOCKED, "⊘ Block", StatusBlocked),
                        Triple(ExecutionStatus.UNTESTED, "◌ Untested", Color.Gray)
                    ).forEach { (st, label, color) ->
                        val isActive = testCase.status == st
                        Surface(
                            color = if (isActive) color else color.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(6.dp),
                            border = if (isActive) null else androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clickable { onQuickStatusChange(st) }
                                .testTag("quick_status_${st.name}_${testCase.customId}")
                        ) {
                            Text(
                                text = label,
                                color = if (isActive) Color.White else color,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Row 7: Remark Column with Quick Suggestion Chips
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = if (testCase.remark.isNotBlank()) Color(0xFFFFFBEB) else Color(0xFFF1F5F9),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (testCase.remark.isNotBlank()) Color(0xFFFDE68A) else Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditStatusAndRemark() }
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Remark / Execution Observation:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Tap to edit", fontSize = 10.sp, color = MpesaGreen, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit Remark",
                                tint = MpesaGreen,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (testCase.remark.isNotBlank()) testCase.remark else "No remark entered yet (tap to add)",
                        fontSize = 11.sp,
                        color = if (testCase.remark.isNotBlank()) Color(0xFF92400E) else Color.Gray
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 1-Tap Quick Observation Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "+ Hakikisha OK",
                            "+ 20s Timeout OK",
                            "+ Balance Debited",
                            "+ SMS Receipt OK",
                            "+ Gateway 503 Error"
                        ).forEach { snippet ->
                            Surface(
                                color = Color.White.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(4.dp),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.Gray.copy(alpha = 0.5f)),
                                modifier = Modifier.clickable { onQuickRemarkAppend(snippet) }
                            ) {
                                Text(
                                    text = snippet,
                                    fontSize = 9.sp,
                                    color = Color(0xFF334155),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditRemarkAndStatusDialog(
    testCase: TestCaseEntity,
    onDismiss: () -> Unit,
    onSave: (ExecutionStatus, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(testCase.status) }
    var remarkText by remember { mutableStateOf(testCase.remark) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Update Status & Remark: ${testCase.customId}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Status:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExecutionStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label, fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Quick Presets:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "Hakikisha pop-up confirmed in 1.4s",
                        "Timeout verified at 20 seconds",
                        "Main Account funds deducted correctly",
                        "Bonga reward points redeemed successfully",
                        "Gateway 503 Service Unavailable"
                    ).forEach { preset ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.clickable {
                                remarkText = if (remarkText.isBlank()) preset else "$remarkText; $preset"
                            }
                        ) {
                            Text(
                                text = preset,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = remarkText,
                    onValueChange = { remarkText = it },
                    label = { Text("Remark Column Notes") },
                    placeholder = { Text("e.g. Hakikisha pop-up confirmed; timeout verified at 20s") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedStatus, remarkText) },
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, code: String, desc: String, release: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("MPESA-PROJ") }
    var description by remember { mutableStateOf("") }
    var targetRelease by remember { mutableStateOf("v1.0.0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Testing Project", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Project Name (e.g. Airtime & Data Bundles)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Project Code (e.g. BUNDLE-AIRTIME)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = targetRelease,
                    onValueChange = { targetRelease = it },
                    label = { Text("Target Release Version") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, code, description, targetRelease)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
            ) {
                Text("Create Project")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun TestCaseDetailDialog(
    testCase: TestCaseEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = testCase.customId, fontSize = 12.sp, color = MpesaGreen, fontWeight = FontWeight.Bold)
                    Text(text = testCase.title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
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
                        ChannelBadge(channel = testCase.channel)
                        PriorityBadge(priority = testCase.priority)
                        StatusBadge(status = testCase.status)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Precondition:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        text = if (testCase.preconditions.isNotBlank()) testCase.preconditions else "None specified",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = "Account: ${testCase.accountType}", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color(0xFF0369A1))
                        Text(text = "Purchase: ${testCase.purchaseType}", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color(0xFFB45309))
                    }
                    if (testCase.remark.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Remark: ${testCase.remark}", fontSize = 11.sp, color = Color(0xFF92400E))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Execution Steps (${testCase.steps.size}):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                }

                items(testCase.steps) { step ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = "Step ${step.stepNumber}: ${step.description}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Expected: ${step.expectedResult}",
                                fontSize = 11.sp,
                                color = MpesaGreen
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
            ) {
                Text("Close")
            }
        }
    )
}

@Composable
fun CreateTestCaseDialog(
    projectId: Long,
    suites: List<com.example.data.model.TestSuiteEntity>,
    onDismiss: () -> Unit,
    onSave: (
        customId: String,
        suiteId: Long,
        title: String,
        desc: String,
        pre: String,
        platform: PlatformType,
        channel: ChannelType,
        priority: Priority,
        type: TestType,
        steps: List<TestStep>,
        accountType: String,
        purchaseType: String,
        status: ExecutionStatus,
        remark: String
    ) -> Unit
) {
    var customId by remember { mutableStateOf("TC-${System.currentTimeMillis() % 10000}") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var preconditions by remember { mutableStateOf("") }
    var selectedChannel by remember { mutableStateOf(ChannelType.CONSUMER_USSD) }
    var selectedPriority by remember { mutableStateOf(Priority.HIGH) }
    var selectedType by remember { mutableStateOf(TestType.FUNCTIONAL) }
    var selectedSuiteId by remember { mutableStateOf(suites.firstOrNull()?.id ?: 1L) }
    var accountType by remember { mutableStateOf("Main Account") }
    var purchaseType by remember { mutableStateOf("Self") }
    var status by remember { mutableStateOf(ExecutionStatus.UNTESTED) }
    var remark by remember { mutableStateOf("") }

    val steps = remember {
        mutableStateListOf(
            TestStep(1, "Dial *334# or launch application", "Menu renders cleanly"),
            TestStep(2, "Enter input and confirm with PIN", "Transaction succeeds and confirmation received")
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Write New Manual Test Case", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                item {
                    OutlinedTextField(
                        value = customId,
                        onValueChange = { customId = it },
                        label = { Text("Test Case ID (e.g. TC-C-USSD-03)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Test Case Title / Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Test Case Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = preconditions,
                        onValueChange = { preconditions = it },
                        label = { Text("Preconditions") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = "Target Channel:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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

                    // Account Type selection
                    Text(text = "Account Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Main Account", "Reward Account (Bonga)", "Merchant Float", "Overdraft / Fuliza").forEach { acc ->
                            FilterChip(
                                selected = accountType == acc,
                                onClick = { accountType = acc },
                                label = { Text(acc, fontSize = 10.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Purchase Type selection
                    Text(text = "Purchase Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Self", "Gift to Other", "Bundle Purchase", "Merchant Till Settlement").forEach { pur ->
                            FilterChip(
                                selected = purchaseType == pur,
                                onClick = { purchaseType = pur },
                                label = { Text(pur, fontSize = 10.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = remark,
                        onValueChange = { remark = it },
                        label = { Text("Remark Column") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Execution Steps (${steps.size}):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                items(steps.indices.toList()) { index ->
                    val step = steps[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Step ${index + 1}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                if (steps.size > 1) {
                                    IconButton(
                                        onClick = { steps.removeAt(index) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Remove", tint = Color.Red, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = step.description,
                                onValueChange = { newDesc ->
                                    steps[index] = step.copy(description = newDesc)
                                },
                                label = { Text("Step action") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = step.expectedResult,
                                onValueChange = { newExp ->
                                    steps[index] = step.copy(expectedResult = newExp)
                                },
                                label = { Text("Expected result") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = {
                            steps.add(
                                TestStep(
                                    stepNumber = steps.size + 1,
                                    description = "",
                                    expectedResult = ""
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Next Step")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            customId,
                            selectedSuiteId,
                            title,
                            description,
                            preconditions,
                            selectedChannel.platform,
                            selectedChannel,
                            selectedPriority,
                            selectedType,
                            steps.mapIndexed { idx, s -> s.copy(stepNumber = idx + 1) },
                            accountType,
                            purchaseType,
                            status,
                            remark
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
            ) {
                Text("Save Test Case")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
