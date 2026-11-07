package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChannelType
import com.example.ui.TestTrackViewModel
import com.example.ui.components.AuthProfileDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DefectsScreen
import com.example.ui.screens.ReportsExportScreen
import com.example.ui.screens.TestCasesScreen
import com.example.ui.screens.TestRunsScreen
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.MyApplicationTheme

import androidx.compose.material.icons.filled.ExitToApp
import com.example.ui.screens.AuthScreen

enum class NavScreen(val label: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.Dashboard),
    TEST_CASES("Test Cases", Icons.Default.FormatListBulleted),
    TEST_RUNS("Test Runs", Icons.Default.PlayCircleOutline),
    DEFECTS("Defects", Icons.Default.BugReport),
    REPORTS("Reports", Icons.Default.Assessment)
}

class MainActivity : ComponentActivity() {

    private val viewModel: TestTrackViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val isAuthenticated by viewModel.isAuthenticated.collectAsStateWithLifecycle()
                val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
                val users by viewModel.users.collectAsStateWithLifecycle()

                var currentScreen by remember { mutableStateOf(NavScreen.DASHBOARD) }
                var showAuthDialog by remember { mutableStateOf(false) }

                // Navigation arguments
                var channelFilterForCases by remember { mutableStateOf<String?>(null) }
                var defectPrefillCaseId by remember { mutableStateOf<Long?>(null) }
                var defectPrefillRunId by remember { mutableStateOf<Long?>(null) }
                var defectPrefillTitle by remember { mutableStateOf<String?>(null) }
                var defectPrefillChannel by remember { mutableStateOf<ChannelType?>(null) }

                if (!isAuthenticated) {
                    AuthScreen(viewModel = viewModel)
                } else {
                    // Back navigation: return to Dashboard if on another screen
                    BackHandler(enabled = currentScreen != NavScreen.DASHBOARD) {
                        currentScreen = NavScreen.DASHBOARD
                    }

                    Scaffold(
                        topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "TestTrack",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                color = Color(0xFF00A859),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "M-PESA QA",
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Consumer & Merchant Channel Testing",
                                            fontSize = 11.sp,
                                            color = Color(0xFFB9F6CA)
                                        )
                                    }
                                }
                            },
                            actions = {
                                // Active QA User Profile chip button
                                activeUser?.let { user ->
                                    Surface(
                                        color = Color.White.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { showAuthDialog = true }
                                            .testTag("user_profile_chip")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = user.name.take(1).uppercase(),
                                                    color = MpesaGreen,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column {
                                                Text(
                                                    text = user.name.split(" ").firstOrNull() ?: user.name,
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = user.role.label,
                                                    color = Color(0xFFD4F8DE),
                                                    fontSize = 9.sp
                                                )
                                            }
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.logout() },
                                        modifier = Modifier.testTag("logout_button")
                                    ) {
                                        Icon(Icons.Default.ExitToApp, contentDescription = "Log Out", tint = Color.White)
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MpesaGreen,
                                titleContentColor = Color.White
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp,
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("bottom_nav_bar")
                        ) {
                            NavScreen.entries.forEach { screen ->
                                val isSelected = currentScreen == screen
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { currentScreen = screen },
                                    icon = {
                                        Icon(
                                            imageVector = screen.icon,
                                            contentDescription = screen.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = screen.label,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MpesaGreen,
                                        selectedTextColor = MpesaGreen,
                                        indicatorColor = MpesaGreen.copy(alpha = 0.15f)
                                    ),
                                    modifier = Modifier.testTag("nav_item_${screen.name.lowercase()}")
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            NavScreen.DASHBOARD -> DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToTestCases = { chFilter ->
                                    channelFilterForCases = chFilter
                                    currentScreen = NavScreen.TEST_CASES
                                },
                                onNavigateToRuns = {
                                    currentScreen = NavScreen.TEST_RUNS
                                },
                                onNavigateToDefects = {
                                    currentScreen = NavScreen.DEFECTS
                                }
                            )
                            NavScreen.TEST_CASES -> TestCasesScreen(
                                viewModel = viewModel,
                                initialChannelFilter = channelFilterForCases
                            )
                            NavScreen.TEST_RUNS -> TestRunsScreen(
                                viewModel = viewModel,
                                onNavigateToDefectCreation = { tcId, runId, title, ch ->
                                    defectPrefillCaseId = tcId
                                    defectPrefillRunId = runId
                                    defectPrefillTitle = title
                                    defectPrefillChannel = ch
                                    currentScreen = NavScreen.DEFECTS
                                }
                            )
                            NavScreen.DEFECTS -> DefectsScreen(
                                viewModel = viewModel,
                                prefillTestCaseId = defectPrefillCaseId,
                                prefillRunId = defectPrefillRunId,
                                prefillTitle = defectPrefillTitle,
                                prefillChannel = defectPrefillChannel
                            )
                            NavScreen.REPORTS -> ReportsExportScreen(
                                viewModel = viewModel
                            )
                        }
                    }
                }

                // Auth / User Switcher Dialog
                if (showAuthDialog) {
                    AuthProfileDialog(
                        users = users,
                        currentUser = activeUser,
                        onSelectUser = {
                            viewModel.setActiveUser(it)
                            showAuthDialog = false
                        },
                        onRegisterUser = { name, email, role, dept ->
                            viewModel.registerUser(name, email, role, dept)
                            showAuthDialog = false
                        },
                        onDismiss = { showAuthDialog = false }
                    )
                }
                    }
            }
        }
    }
}
