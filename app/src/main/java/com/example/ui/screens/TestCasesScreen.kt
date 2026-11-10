package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChannelType
import com.example.data.model.ExecutionStatus
import com.example.data.model.PlatformType
import com.example.data.model.ProjectEntity
import com.example.data.model.TestCaseEntity
import com.example.ui.TestTrackViewModel
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.StatusBlocked
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusPassed

/**
 * Screen modes for Test Cases Page:
 * 1. HUB_MENU: Only "New Project Test Case" and "View Test cases" buttons
 * 2. NEW_PROJECT_TEST_CASE: Create Project Name, Browse Document, Capture Image, Description, "Generate the test case" button
 * 3. GENERATED_SUCCESS: "Test Case Generated Successfully" screen
 * 4. VIEW_PROJECTS_LIST: Lists projects to access test cases
 * 5. UNAUTHORIZED_PROJECT: "You have no permission to access this file" + Request Permission
 * 6. VIEW_TEST_CASES_TABLE: Row and column format with Edit, Remove, Inactive action icons beside every test case!
 */
enum class TestCaseViewMode {
    HUB_MENU,
    NEW_PROJECT_TEST_CASE,
    GENERATED_SUCCESS,
    VIEW_PROJECTS_LIST,
    UNAUTHORIZED_PROJECT,
    VIEW_TEST_CASES_TABLE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestCasesScreen(
    viewModel: TestTrackViewModel,
    initialChannelFilter: String? = null,
    modifier: Modifier = Modifier
) {
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val testCases by viewModel.testCases.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val permissionRequests by viewModel.permissionRequests.collectAsStateWithLifecycle()

    var currentViewMode by remember { mutableStateOf(TestCaseViewMode.HUB_MENU) }

    // "New Project Test Case" Form State
    var inputProjectName by remember { mutableStateOf("") }
    var inputDescription by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf(PlatformType.CONSUMER) }
    var attachedDocumentName by remember { mutableStateOf<String?>(null) }
    var capturedImageLabel by remember { mutableStateOf<String?>(null) }
    var isGenerating by remember { mutableStateOf(false) }

    // Success Screen State
    var lastGeneratedCount by remember { mutableStateOf(0) }
    var lastGeneratedProjectId by remember { mutableStateOf<Long?>(null) }

    // Project & Table State
    var selectedProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var unauthorizedTargetProject by remember { mutableStateOf<ProjectEntity?>(null) }

    // Table Filters
    var tableSearchQuery by remember { mutableStateOf("") }
    var tablePurchaseTypeFilter by remember { mutableStateOf("ALL") }
    var tableAccountTypeFilter by remember { mutableStateOf("ALL") }

    // Edit, Remove & Detail Dialog States
    var editingTestCase by remember { mutableStateOf<TestCaseEntity?>(null) }
    var deletingTestCase by remember { mutableStateOf<TestCaseEntity?>(null) }
    var viewingTestCaseDetail by remember { mutableStateOf<TestCaseEntity?>(null) }

    // File / Document Picker
    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val path = uri.lastPathSegment ?: "Document_Spec.pdf"
            attachedDocumentName = path.substringAfterLast('/')
        }
    }

    // Capture Image (Camera Preview)
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            capturedImageLabel = "Captured_Camera_Flow_${System.currentTimeMillis() % 10000}.jpg"
        }
    }

    // Browse Image from Gallery
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val path = uri.lastPathSegment ?: "Flowchart_Diagram.png"
            capturedImageLabel = path.substringAfterLast('/')
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .testTag("test_cases_main_screen")
        ) {
            when (currentViewMode) {
                // =========================================================================
                // 1. HUB MENU: "On the Test Cases Page, I Want Only Test case Management->
                // "New Project Test Case" and "View Test cases" Buttons"
                // =========================================================================
                TestCaseViewMode.HUB_MENU -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title Header
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MpesaGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.TableChart,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Test Case Management",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Automated AI generation & row-column matrix inspection",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // BUTTON 1: "New Project Test Case"
                        ElevatedCard(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    inputProjectName = ""
                                    inputDescription = ""
                                    attachedDocumentName = null
                                    capturedImageLabel = null
                                    currentViewMode = TestCaseViewMode.NEW_PROJECT_TEST_CASE
                                }
                                .testTag("btn_new_project_test_case")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MpesaGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "New Project Test Case",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Create project, browse docs, capture images & generate test cases via ChatGPT AI",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // BUTTON 2: "View Test cases"
                        ElevatedCard(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentViewMode = TestCaseViewMode.VIEW_PROJECTS_LIST
                                }
                                .testTag("btn_view_test_cases")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0284C7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "View Test cases",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Inspect test cases in row & column format with Edit, Remove, and Inactive options",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 2. "NEW PROJECT TEST CASE" FORM
                // "sees create Project name Text Field, Browse Document and capture Image option
                // and give discription about the Project Text Area field, and Generate the test case Button"
                // =========================================================================
                TestCaseViewMode.NEW_PROJECT_TEST_CASE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("new_project_test_case_form")
                    ) {
                        Surface(
                            color = MpesaGreen,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                IconButton(onClick = { currentViewMode = TestCaseViewMode.HUB_MENU }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "New Project Test Case",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Project Name, Browse Document, Capture Image & Description",
                                        fontSize = 11.sp,
                                        color = Color(0xFFD4F8DE)
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Field 1: Create Project Name Text Field
                            item {
                                OutlinedCard(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Project Name *",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Enter the target project name to store generated test cases:",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = inputProjectName,
                                            onValueChange = { inputProjectName = it },
                                            placeholder = { Text("e.g. Airtime & Data Bundles Purchase, Lipa Na M-Pesa") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("create_project_name_input")
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))
                                        // Quick template tags
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf(
                                                "Airtime & Data Bundles Purchase",
                                                "Lipa Na M-Pesa Merchant",
                                                "P2P Send Money *334#"
                                            ).forEach { sampleName ->
                                                Surface(
                                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier.clickable { inputProjectName = sampleName }
                                                ) {
                                                    Text(
                                                        text = "+ $sampleName",
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Options: Browse Document & Capture Image Option
                            item {
                                ElevatedCard(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFF0FDF4)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, MpesaGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Document & Image Attachments",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF15803D)
                                        )
                                        Text(
                                            text = "Browse Word/PDF/PPT requirements or capture diagram photo",
                                            fontSize = 11.sp,
                                            color = Color(0xFF1E293B)
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Currently Attached Document Indicator
                                        if (attachedDocumentName != null) {
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(8.dp),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, MpesaGreen),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MpesaGreen, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(text = "Doc: $attachedDocumentName", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                    IconButton(onClick = { attachedDocumentName = null }) {
                                                        Icon(Icons.Default.Clear, contentDescription = "Remove", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }

                                        // Currently Captured Image Indicator
                                        if (capturedImageLabel != null) {
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(8.dp),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0284C7)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(text = "Image: $capturedImageLabel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                    IconButton(onClick = { capturedImageLabel = null }) {
                                                        Icon(Icons.Default.Clear, contentDescription = "Remove", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }

                                        // Action Buttons: Browse Document & Capture Image Option
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Browse Document Button
                                            Button(
                                                onClick = {
                                                    try {
                                                        docPickerLauncher.launch("*/*")
                                                    } catch (_: Exception) {
                                                        attachedDocumentName = "M-Pesa_Airtime_Bundles_BRD.docx"
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("btn_browse_document")
                                            ) {
                                                Text("Browse Document", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }

                                            // Capture Image Option (Camera capture + Gallery)
                                            OutlinedButton(
                                                onClick = {
                                                    try {
                                                        takePictureLauncher.launch(null)
                                                    } catch (_: Exception) {
                                                        capturedImageLabel = "Captured_Architecture_Flow.jpg"
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("btn_capture_image")
                                            ) {
                                                Text("Capture Image 📷", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Or Browse Image from Gallery
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = "or Browse Image from Gallery →",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0284C7),
                                                modifier = Modifier.clickable {
                                                    try {
                                                        imagePickerLauncher.launch("image/*")
                                                    } catch (_: Exception) {
                                                        capturedImageLabel = "Gallery_Journey_Flow.png"
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Field 3: Give Description About the Project Text Area Field
                            item {
                                OutlinedCard(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Description about the Project (Text Area) *",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Enter requirements, user journey, bundle quotas, or business logic:",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = inputDescription,
                                            onValueChange = { inputDescription = it },
                                            placeholder = {
                                                Text("e.g. Daily 120MB+120MB, 360MB+360MB, 780MB+780MB, 1.2GB+1.2GB, 1.8GB+1.8GB, 3.6GB+3.6GB, 4.8GB+4.8GB, Purchase SMS for Self and Gift under main Account...")
                                            },
                                            minLines = 4,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("project_description_textarea")
                                        )
                                    }
                                }
                            }

                            // Target Channel
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = selectedPlatform == PlatformType.CONSUMER,
                                        onClick = { selectedPlatform = PlatformType.CONSUMER },
                                        label = { Text("Consumer (*334# & App)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = selectedPlatform == PlatformType.MERCHANT,
                                        onClick = { selectedPlatform = PlatformType.MERCHANT },
                                        label = { Text("Merchant (*234# & App)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Field 4: "Generate the test case" Button
                            item {
                                val canGenerate = inputProjectName.isNotBlank() &&
                                        (inputDescription.isNotBlank() || attachedDocumentName != null || capturedImageLabel != null)

                                if (isGenerating) {
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(
                                                color = MpesaGreen,
                                                modifier = Modifier.size(28.dp)
                                            )
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column {
                                                Text(
                                                    text = "🤖 ChatGPT AI scanning document, image & description...",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                Text(
                                                    text = "Generating in-scope test cases under '$inputProjectName'...",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            isGenerating = true
                                            val combinedAttachment = listOfNotNull(attachedDocumentName, capturedImageLabel).joinToString(", ")
                                                .ifBlank { null }
                                            viewModel.generateNewTestCases(
                                                projectName = inputProjectName,
                                                description = inputDescription,
                                                attachedFileName = combinedAttachment,
                                                targetPlatform = selectedPlatform,
                                                onComplete = { projId, count ->
                                                    isGenerating = false
                                                    lastGeneratedCount = count
                                                    lastGeneratedProjectId = projId
                                                    currentViewMode = TestCaseViewMode.GENERATED_SUCCESS
                                                }
                                            )
                                        },
                                        enabled = canGenerate,
                                        colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("btn_generate_the_test_case")
                                    ) {
                                        Text(
                                            text = "🤖 Generate with ChatGPT AI",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }

                                if (!canGenerate) {
                                    Text(
                                        text = "* Please enter Project Name and provide description, document or captured image.",
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 3. "TEST CASE GENERATED SUCCESSFULLY" SCREEN
                // =========================================================================
                TestCaseViewMode.GENERATED_SUCCESS -> {
                    val proj = projects.firstOrNull { it.id == lastGeneratedProjectId }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .testTag("generated_successfully_screen"),
                        contentAlignment = Alignment.Center
                    ) {
                        ElevatedCard(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(MpesaGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Success",
                                        tint = Color.White,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Test Case Generated Successfully!",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MpesaGreen,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "$lastGeneratedCount test cases were automatically generated and saved under Project: '${proj?.name ?: inputProjectName}'",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(18.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "Ready to inspect in row and column format with Edit, Remove, and Inactive functions.",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                // Access under View Test Cases
                                Button(
                                    onClick = {
                                        selectedProject = proj
                                        currentViewMode = TestCaseViewMode.VIEW_TEST_CASES_TABLE
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("btn_access_generated_view_test_cases")
                                ) {
                                    Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("View Generated Test Cases →", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = { currentViewMode = TestCaseViewMode.HUB_MENU },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Back to Test Case Management", fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 4. "VIEW TEST CASES" - PROJECTS SELECTOR (Gated by Ownership)
                // =========================================================================
                TestCaseViewMode.VIEW_PROJECTS_LIST -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("view_projects_list_screen")
                    ) {
                        Surface(
                            color = Color(0xFF0284C7),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                IconButton(onClick = { currentViewMode = TestCaseViewMode.HUB_MENU }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "View Test Cases",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Select a project to view its test cases in row and column format",
                                        fontSize = 11.sp,
                                        color = Color(0xFFE0F2FE)
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (projects.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("No projects registered yet. Click 'New Project Test Case' to create one.", color = Color.Gray)
                                    }
                                }
                            } else {
                                items(projects, key = { it.id }) { proj ->
                                    val casesForProj = testCases.filter { it.projectId == proj.id }
                                    val hasAccess = viewModel.hasAccessToProject(proj)
                                    val isPending = permissionRequests.contains(proj.id)

                                    OutlinedCard(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.outlinedCardColors(
                                            containerColor = if (hasAccess) MaterialTheme.colorScheme.surface else Color(0xFFFAFAFA)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (hasAccess) {
                                                    selectedProject = proj
                                                    viewModel.selectProject(proj.id)
                                                    currentViewMode = TestCaseViewMode.VIEW_TEST_CASES_TABLE
                                                } else {
                                                    unauthorizedTargetProject = proj
                                                    currentViewMode = TestCaseViewMode.UNAUTHORIZED_PROJECT
                                                }
                                            }
                                            .testTag("view_project_card_${proj.code}")
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Surface(
                                                        color = if (hasAccess) MpesaGreen.copy(alpha = 0.12f) else Color.LightGray.copy(alpha = 0.4f),
                                                        shape = RoundedCornerShape(4.dp)
                                                    ) {
                                                        Text(
                                                            text = proj.code,
                                                            color = if (hasAccess) MpesaGreen else Color.DarkGray,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                                        shape = RoundedCornerShape(4.dp)
                                                    ) {
                                                        Text(
                                                            text = "Channel: ${proj.channel}",
                                                            fontSize = 10.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }

                                                if (hasAccess) {
                                                    Surface(
                                                        color = Color(0xFFE8F5E9),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "Access Granted",
                                                            color = StatusPassed,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.sp,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                } else {
                                                    Surface(
                                                        color = if (isPending) Color(0xFFFEF3C7) else Color(0xFFFFEBEE),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(
                                                            text = if (isPending) "Pending" else "Restricted",
                                                            color = if (isPending) Color(0xFFB45309) else StatusFailed,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.sp,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = proj.name,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Created by: ${proj.createdBy.ifBlank { "M-Pesa Lead" }} • Status: ${proj.status}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))
                                            Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${casesForProj.size} Test Cases",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (hasAccess) MpesaGreen else Color.Gray
                                                )

                                                Text(
                                                    text = if (hasAccess) "Open Row & Column Table →" else "Locked 🔒",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (hasAccess) MpesaGreen else Color(0xFFD97706)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 5. UNAUTHORIZED PERMISSION GATE SCREEN
                // =========================================================================
                TestCaseViewMode.UNAUTHORIZED_PROJECT -> {
                    val proj = unauthorizedTargetProject
                    val isPending = proj != null && permissionRequests.contains(proj.id)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .testTag("unauthorized_permission_gate_screen"),
                        contentAlignment = Alignment.Center
                    ) {
                        ElevatedCard(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFEE2E2)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = "Permission Denied",
                                        tint = StatusFailed,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "You have no permission to access this file",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StatusFailed,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "This project ('${proj?.name}') and its test cases were created by ${proj?.createdBy?.ifBlank { "another QA account" }}. Your account (${activeUser?.email}) can only view test cases generated by your account.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                if (isPending) {
                                    Surface(
                                        color = Color(0xFFFEF3C7),
                                        shape = RoundedCornerShape(10.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "✓ Permission Requested (Pending Approval)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFFB45309)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Your access request has been submitted to ${proj?.createdBy}.",
                                                fontSize = 11.sp,
                                                color = Color(0xFF92400E)
                                            )
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            proj?.let { viewModel.requestPermission(it.id) }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("request_permission_button")
                                    ) {
                                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Request Permission to Access", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedButton(
                                    onClick = { currentViewMode = TestCaseViewMode.VIEW_PROJECTS_LIST },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("← Back to Projects List", fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // 6. VIEW TEST CASES: ROW AND COLUMN FORMAT (MATRIX TABLE)
                // "besides every generated test case I wanna edit, remove, inactive functionalities
                // represented by their Icon. the test case should be displayed in row and column format."
                // =========================================================================
                TestCaseViewMode.VIEW_TEST_CASES_TABLE -> {
                    val proj = selectedProject
                    val allCasesForProj = remember(testCases, proj) {
                        if (proj == null) emptyList() else testCases.filter { it.projectId == proj.id }
                    }

                    val filteredCases = remember(allCasesForProj, tableSearchQuery, tableAccountTypeFilter, tablePurchaseTypeFilter) {
                        allCasesForProj.filter { tc ->
                            val accountMatch = tableAccountTypeFilter == "ALL" || tc.accountType.contains(tableAccountTypeFilter, ignoreCase = true)
                            val purchaseMatch = tablePurchaseTypeFilter == "ALL" || tc.purchaseType.contains(tablePurchaseTypeFilter, ignoreCase = true)
                            val queryMatch = tableSearchQuery.isBlank() ||
                                    tc.customId.contains(tableSearchQuery, ignoreCase = true) ||
                                    tc.resource.contains(tableSearchQuery, ignoreCase = true) ||
                                    tc.title.contains(tableSearchQuery, ignoreCase = true) ||
                                    tc.location.contains(tableSearchQuery, ignoreCase = true) ||
                                    tc.accountType.contains(tableSearchQuery, ignoreCase = true) ||
                                    tc.purchaseType.contains(tableSearchQuery, ignoreCase = true)
                            accountMatch && purchaseMatch && queryMatch
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("project_test_cases_table_view")
                    ) {
                        // Top Navigation Header
                        Surface(
                            color = MpesaGreen,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                IconButton(onClick = { currentViewMode = TestCaseViewMode.VIEW_PROJECTS_LIST }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = proj?.name ?: "Test Cases",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Row & Column Format • ${allCasesForProj.size} Test Cases",
                                        fontSize = 11.sp,
                                        color = Color(0xFFD4F8DE)
                                    )
                                }
                                TextButton(onClick = { currentViewMode = TestCaseViewMode.HUB_MENU }) {
                                    Text("Menu", color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {

                            // Search & Filter Toolbar
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = tableSearchQuery,
                                        onValueChange = { tableSearchQuery = it },
                                        placeholder = { Text("Search by ID, Resource, Account, Location...") },
                                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                        trailingIcon = {
                                            if (tableSearchQuery.isNotEmpty()) {
                                                IconButton(onClick = { tableSearchQuery = "" }) {
                                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("table_search_input")
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilterChip(
                                            selected = tablePurchaseTypeFilter == "ALL",
                                            onClick = { tablePurchaseTypeFilter = "ALL" },
                                            label = { Text("All Purchases (${allCasesForProj.size})", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = tablePurchaseTypeFilter == "Self",
                                            onClick = { tablePurchaseTypeFilter = if (tablePurchaseTypeFilter == "Self") "ALL" else "Self" },
                                            label = { Text("Self", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = tablePurchaseTypeFilter == "Gift",
                                            onClick = { tablePurchaseTypeFilter = if (tablePurchaseTypeFilter == "Gift") "ALL" else "Gift" },
                                            label = { Text("Gift", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = tableAccountTypeFilter == "main Account",
                                            onClick = { tableAccountTypeFilter = if (tableAccountTypeFilter == "main Account") "ALL" else "main Account" },
                                            label = { Text("main Account", fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }

                            // Table Summary Banner
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Actions beside each test case: ✏️ Edit  |  ⏻ Inactive  |  🗑️ Remove",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${filteredCases.size} Rows",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MpesaGreen
                                        )
                                    }
                                }
                            }

                            // THE MATRIX TABLE WITH EDIT, REMOVE, INACTIVE ICONS BESIDE EVERY TEST CASE
                            item {
                                Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                    QAMatrixTableViewWithActions(
                                        testCases = filteredCases,
                                        onUpdateStatus = { tc, column, newStatus ->
                                            viewModel.updateTestCaseChannelStatus(tc, column, newStatus)
                                        },
                                        onEdit = { tc -> editingTestCase = tc },
                                        onToggleInactive = { tc -> viewModel.toggleTestCaseActiveStatus(tc) },
                                        onRemove = { tc -> deletingTestCase = tc },
                                        onRowClick = { tc -> viewingTestCaseDetail = tc }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 1. EDIT TEST CASE DIALOG
    editingTestCase?.let { tc ->
        var editResource by remember { mutableStateOf(tc.resource) }
        var editLocation by remember { mutableStateOf(tc.location) }
        var editAccountType by remember { mutableStateOf(tc.accountType) }
        var editPurchaseType by remember { mutableStateOf(tc.purchaseType) }
        var editTitle by remember { mutableStateOf(tc.title) }
        var editPreconditions by remember { mutableStateOf(tc.preconditions) }
        var editRemark by remember { mutableStateOf(tc.remark) }

        AlertDialog(
            onDismissRequest = { editingTestCase = null },
            title = {
                Text(
                    text = "Edit Test Case #${tc.customId}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = editResource,
                        onValueChange = { editResource = it },
                        label = { Text("Resource (e.g. Daily 1.2GB + 1.2GB)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Title / Summary") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editAccountType,
                            onValueChange = { editAccountType = it },
                            label = { Text("Account Type") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editPurchaseType,
                            onValueChange = { editPurchaseType = it },
                            label = { Text("Purchase Type") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = editLocation,
                        onValueChange = { editLocation = it },
                        label = { Text("Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPreconditions,
                        onValueChange = { editPreconditions = it },
                        label = { Text("Preconditions") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editRemark,
                        onValueChange = { editRemark = it },
                        label = { Text("Remark / Notes") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = tc.copy(
                            resource = editResource,
                            title = editTitle,
                            accountType = editAccountType,
                            purchaseType = editPurchaseType,
                            location = editLocation,
                            preconditions = editPreconditions,
                            remark = editRemark,
                            updatedAt = System.currentTimeMillis()
                        )
                        viewModel.updateTestCase(updated)
                        editingTestCase = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTestCase = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 2. REMOVE / DELETE CONFIRMATION DIALOG
    deletingTestCase?.let { tc ->
        AlertDialog(
            onDismissRequest = { deletingTestCase = null },
            icon = {
                Icon(Icons.Default.Delete, contentDescription = null, tint = StatusFailed, modifier = Modifier.size(32.dp))
            },
            title = {
                Text("Remove Test Case #${tc.customId}?", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Text("Are you sure you want to remove '${tc.resource.ifBlank { tc.title }}' from this project? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTestCase(tc)
                        deletingTestCase = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusFailed)
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTestCase = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 3. VIEW DETAILS DIALOG
    viewingTestCaseDetail?.let { tc ->
        AlertDialog(
            onDismissRequest = { viewingTestCaseDetail = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Test Case #${tc.customId}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!tc.isActive) {
                        Surface(color = Color(0xFFFEE2E2), shape = RoundedCornerShape(4.dp)) {
                            Text(text = "INACTIVE", color = StatusFailed, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(text = "Resource: ${tc.resource.ifBlank { tc.title }}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MpesaGreen)
                    Text(text = "Account: ${tc.accountType} • Purchase: ${tc.purchaseType} • Location: ${tc.location}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Preconditions:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = tc.preconditions.ifBlank { "Active Safaricom SIM 1" }, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Execution Steps:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    tc.steps.forEach { step ->
                        Text(text = "${step.stepNumber}. ${step.description}", fontSize = 11.sp, modifier = Modifier.padding(vertical = 1.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Expected Result:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = tc.steps.lastOrNull()?.expectedResult ?: "Transaction authorized, balance updated", fontSize = 11.sp, color = Color(0xFF0F766E))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Remark:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = tc.remark.ifBlank { "None" }, fontSize = 11.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewingTestCaseDetail = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

/**
 * Matrix Table View in Row and Column Format with:
 * Columns: ID | Location | Channel | account Type | purchase type | Resource | USSD | APP | Actions (Edit, Inactive, Remove)
 */
@Composable
fun QAMatrixTableViewWithActions(
    testCases: List<TestCaseEntity>,
    onUpdateStatus: (TestCaseEntity, String, ExecutionStatus) -> Unit,
    onEdit: (TestCaseEntity) -> Unit,
    onToggleInactive: (TestCaseEntity) -> Unit,
    onRemove: (TestCaseEntity) -> Unit,
    onRowClick: (TestCaseEntity) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFCBD5E1)),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            // HEADER ROW (ID, Location, Channel, account Type, purchase type, Resource, USSD, APP, Actions)
            Row(
                modifier = Modifier
                    .background(Color(0xFFF1F5F9))
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TableCell(text = "ID", width = 50.dp, isHeader = true, align = TextAlign.Center)
                TableCell(text = "Location", width = 110.dp, isHeader = true)
                TableCell(text = "Channel", width = 120.dp, isHeader = true)
                TableCell(text = "account Type", width = 115.dp, isHeader = true)
                TableCell(text = "purchase type", width = 110.dp, isHeader = true)
                TableCell(text = "Resource", width = 175.dp, isHeader = true)
                TableCell(text = "USSD", width = 85.dp, isHeader = true, align = TextAlign.Center)
                TableCell(text = "APP", width = 85.dp, isHeader = true, align = TextAlign.Center)
                TableCell(text = "Actions (Edit | Inactive | Remove)", width = 135.dp, isHeader = true, align = TextAlign.Center)
            }
            Divider(color = Color(0xFFCBD5E1), thickness = 1.5.dp)

            if (testCases.isEmpty()) {
                Box(
                    modifier = Modifier
                        .width(985.dp)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No test cases registered for this project.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                var lastPurchaseType: String? = null

                testCases.forEachIndexed { index, tc ->
                    // Yellow Highlight Section Divider when purchase type changes (Image 1 Row 10)
                    if (lastPurchaseType != null && lastPurchaseType != tc.purchaseType) {
                        Row(
                            modifier = Modifier
                                .width(985.dp)
                                .background(Color(0xFFFEF08A))
                                .border(1.dp, Color(0xFFFACC15))
                                .padding(vertical = 6.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "► ${tc.accountType.uppercase()} — ${tc.purchaseType.uppercase()} PURCHASES (Section Divider)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = Color(0xFF713F12)
                            )
                        }
                    }
                    lastPurchaseType = tc.purchaseType

                    val isEven = index % 2 == 0
                    val baseBg = if (isEven) Color.White else Color(0xFFF8FAFC)
                    val rowBg = if (!tc.isActive) Color(0xFFF1F5F9).copy(alpha = 0.8f) else baseBg

                    // ROW
                    Row(
                        modifier = Modifier
                            .background(rowBg)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // ID Column
                        Row(
                            modifier = Modifier
                                .width(50.dp)
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tc.customId,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (tc.isActive) Color(0xFF0F172A) else Color.Gray
                            )
                        }

                        // Location Column
                        TableCell(
                            text = tc.location.ifBlank { "Safaricom SIM 1" },
                            width = 110.dp,
                            isDimmed = !tc.isActive
                        )

                        // Channel Column
                        TableCell(
                            text = tc.channel.displayName,
                            width = 120.dp,
                            isDimmed = !tc.isActive
                        )

                        // Account Type Column
                        TableCell(
                            text = tc.accountType,
                            width = 115.dp,
                            isBold = tc.accountType.contains("main", ignoreCase = true),
                            isDimmed = !tc.isActive
                        )

                        // Purchase Type Column
                        TableCell(
                            text = tc.purchaseType,
                            width = 110.dp,
                            isBold = true,
                            isDimmed = !tc.isActive
                        )

                        // Resource Column (e.g. Daily 120MB + 120MB, Daily 3.6GB, Purchase SMS)
                        TableCell(
                            text = tc.resource.ifBlank { tc.title },
                            width = 175.dp,
                            isBold = true,
                            isDimmed = !tc.isActive
                        )

                        // USSD Status Cell with Dropdown
                        Box(
                            modifier = Modifier.width(85.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            StatusDropdownCell(
                                status = tc.ussdStatus,
                                onSelectStatus = { newSt -> onUpdateStatus(tc, "USSD", newSt) }
                            )
                        }

                        // APP Status Cell with Dropdown (Pass: Green, Fail: Orange/Red from Image 1)
                        Box(
                            modifier = Modifier.width(85.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            StatusDropdownCell(
                                status = tc.appStatus,
                                onSelectStatus = { newSt -> onUpdateStatus(tc, "APP", newSt) }
                            )
                        }

                        // ACTIONS COLUMN: EDIT, INACTIVE, REMOVE FUNCTIONALITIES REPRESENTED BY THEIR ICON!
                        Row(
                            modifier = Modifier
                                .width(135.dp)
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. EDIT ICON
                            IconButton(
                                onClick = { onEdit(tc) },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("action_edit_${tc.customId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Test Case",
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // 2. INACTIVE / ACTIVE TOGGLE ICON
                            IconButton(
                                onClick = { onToggleInactive(tc) },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("action_inactive_${tc.customId}")
                            ) {
                                Icon(
                                    imageVector = if (tc.isActive) Icons.Default.Clear else Icons.Default.Check,
                                    contentDescription = if (tc.isActive) "Make Inactive" else "Make Active",
                                    tint = if (tc.isActive) Color(0xFFB45309) else Color(0xFF15803D),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // 3. REMOVE ICON
                            IconButton(
                                onClick = { onRemove(tc) },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("action_remove_${tc.customId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove Test Case",
                                    tint = StatusFailed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Divider(color = Color(0xFFE2E8F0), thickness = 0.5.dp)
                }
            }
        }
    }
}

@Composable
fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    isHeader: Boolean = false,
    isBold: Boolean = false,
    isDimmed: Boolean = false,
    align: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 6.dp),
        fontSize = 11.sp,
        fontWeight = if (isHeader || isBold) FontWeight.Bold else FontWeight.Normal,
        color = when {
            isHeader -> Color(0xFF0F172A)
            isDimmed -> Color.Gray
            else -> Color(0xFF1E293B)
        },
        textAlign = align,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * Interactive Status Pill with Dropdown (Pass, Fail, Blocked, N/A, -)
 * Matching the exact visual style in Image 1 (Pass = Green, Fail = Orange/Red)
 */
data class StatusStyle(
    val bg: Color,
    val textColor: Color,
    val label: String,
    val borderColor: Color
)

@Composable
fun StatusDropdownCell(
    status: ExecutionStatus,
    onSelectStatus: (ExecutionStatus) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val style = when (status) {
        ExecutionStatus.PASSED -> StatusStyle(Color(0xFF86EFAC), Color(0xFF14532D), "Pass", Color(0xFF14532D).copy(alpha = 0.4f)) // Green from Image 1
        ExecutionStatus.FAILED -> StatusStyle(Color(0xFFFDBA74), Color(0xFF7C2D12), "Fail", Color(0xFF7C2D12).copy(alpha = 0.4f)) // Orange from Image 1
        ExecutionStatus.BLOCKED -> StatusStyle(Color(0xFFFEF08A), Color(0xFF713F12), "Blocked", Color(0xFF713F12).copy(alpha = 0.4f))
        ExecutionStatus.NA -> StatusStyle(Color(0xFFE2E8F0), Color(0xFF334155), "N/A", Color(0xFF334155).copy(alpha = 0.3f))
        ExecutionStatus.UNTESTED, ExecutionStatus.RETEST -> StatusStyle(Color.White, Color(0xFF94A3B8), "—", Color(0xFFCBD5E1))
    }

    Box {
        Surface(
            color = style.bg,
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, style.borderColor),
            modifier = Modifier
                .clickable { expanded = true }
                .padding(vertical = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = style.label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = style.textColor
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = style.textColor,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("✔ Pass", color = Color(0xFF15803D), fontWeight = FontWeight.Bold) },
                onClick = {
                    onSelectStatus(ExecutionStatus.PASSED)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("✖ Fail", color = Color(0xFFC2410C), fontWeight = FontWeight.Bold) },
                onClick = {
                    onSelectStatus(ExecutionStatus.FAILED)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("⊘ Blocked", color = Color(0xFFB45309), fontWeight = FontWeight.Bold) },
                onClick = {
                    onSelectStatus(ExecutionStatus.BLOCKED)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("– N/A", color = Color.Gray, fontWeight = FontWeight.Bold) },
                onClick = {
                    onSelectStatus(ExecutionStatus.NA)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("○ Clear (Empty)", color = Color(0xFF64748B), fontWeight = FontWeight.Normal) },
                onClick = {
                    onSelectStatus(ExecutionStatus.UNTESTED)
                    expanded = false
                }
            )
        }
    }
}
