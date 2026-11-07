package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.PlatformType
import com.example.ui.ChannelMetric
import com.example.ui.DashboardSummary
import com.example.ui.ReadinessStatus
import com.example.ui.TestTrackViewModel
import com.example.ui.components.ChannelBadge
import com.example.ui.components.MultiSegmentProgressBar
import com.example.ui.theme.ChannelConsumerApp
import com.example.ui.theme.ChannelConsumerUssd
import com.example.ui.theme.ChannelMerchantApp
import com.example.ui.theme.ChannelMerchantUssd
import com.example.ui.theme.MpesaGreen
import com.example.ui.theme.StatusBlocked
import com.example.ui.theme.StatusFailed
import com.example.ui.theme.StatusPassed

@Composable
fun DashboardScreen(
    viewModel: TestTrackViewModel,
    onNavigateToTestCases: (String?) -> Unit,
    onNavigateToRuns: () -> Unit,
    onNavigateToDefects: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val testRuns by viewModel.testRuns.collectAsStateWithLifecycle()
    val selectedProjectId by viewModel.selectedProjectId.collectAsStateWithLifecycle()
    val selectedRunId by viewModel.selectedRunId.collectAsStateWithLifecycle()

    val currentProject = projects.firstOrNull { it.id == selectedProjectId }
    val currentRun = testRuns.firstOrNull { it.id == selectedRunId }
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome & Quick Action Bar
        item {
            ElevatedCard(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Welcome, ${activeUser?.name ?: "QA Engineer"}! 👋",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${activeUser?.role?.label ?: "QA Tester"} • ${activeUser?.department ?: "Channels QA"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MpesaGreen.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Sprint Active",
                                color = MpesaGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Quick Actions:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MpesaGreen.copy(alpha = 0.3f)),
                            modifier = Modifier.clickable { onNavigateToTestCases(null) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = MpesaGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Upload Journey BRD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MpesaGreen)
                            }
                        }

                        Surface(
                            color = Color(0xFFEFF6FF),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.3f)),
                            modifier = Modifier.clickable { onNavigateToRuns() }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Execute Test Runs", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                            }
                        }

                        Surface(
                            color = Color(0xFFFFF1F2),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusFailed.copy(alpha = 0.3f)),
                            modifier = Modifier.clickable { onNavigateToDefects(null) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.BugReport, contentDescription = null, tint = StatusFailed, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Triage Defects", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = StatusFailed)
                            }
                        }
                    }
                }
            }
        }

        // 1. Release Readiness Banner
        item {
            ReleaseReadinessCard(summary.readiness, currentProject?.targetRelease ?: "v4.14.0")
        }

        // 2. Project & Test Run Selectors
        item {
            ProjectAndRunSelector(
                projects = projects,
                selectedProjectId = selectedProjectId,
                testRuns = testRuns,
                selectedRunId = selectedRunId,
                onSelectProject = { viewModel.selectProject(it) },
                onSelectRun = { viewModel.selectRun(it) }
            )
        }

        // 3. Top KPI Metric Cards Grid
        item {
            KpiOverviewCards(summary = summary)
        }

        // 4. Consumer vs Merchant Head-to-Head Comparison Card
        item {
            PlatformComparisonCard(summary = summary)
        }

        // 5. Section Header for Channels
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "M-Pesa 4-Channel Matrix",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Consumer (USSD & App) vs Merchant (USSD & App)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = { onNavigateToTestCases(null) }) {
                    Text("All Tests", fontSize = 12.sp)
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }

        // 6. The 4 Channels Cards
        item {
            ChannelCardsGrid(
                channelMetrics = summary.channelMetrics,
                onSelectChannel = { channel ->
                    onNavigateToTestCases(channel.name)
                }
            )
        }

        // 7. Defect Density & Actionable Alerts
        item {
            DefectSummaryCard(
                summary = summary,
                onViewBugs = { onNavigateToDefects(null) }
            )
        }
    }
}

@Composable
fun ReleaseReadinessCard(readiness: ReadinessStatus, releaseTag: String) {
    val (bgColor, borderColor, icon, statusText, subText) = when (readiness) {
        ReadinessStatus.APPROVED_FOR_RELEASE -> Quintuple(
            Color(0xFFE8F5E9),
            MpesaGreen,
            Icons.Default.ThumbUp,
            "Release Sign-Off: READY FOR DEPLOYMENT",
            "Target $releaseTag meets quality gates across all Consumer & Merchant channels."
        )
        ReadinessStatus.AT_RISK_DEFECTS_PENDING -> Quintuple(
            Color(0xFFFFF8E1),
            Color(0xFFFFA000),
            Icons.Default.Warning,
            "Release Sign-Off: AT RISK - TEST CYCLE ACTIVE",
            "Pass threshold < 90% or open non-critical defects pending verification for $releaseTag."
        )
        ReadinessStatus.BLOCKED_CRITICAL_FAILURES -> Quintuple(
            Color(0xFFFFEBEE),
            StatusFailed,
            Icons.Default.Error,
            "Release Sign-Off: BLOCKED BY CRITICAL DEFECTS",
            "Urgent: P1/P2 failures active on M-Pesa USSD/App channel gateways. Do not ship $releaseTag."
        )
        ReadinessStatus.INSUFFICIENT_EXECUTION -> Quintuple(
            Color(0xFFE0F2F1),
            Color(0xFF00796B),
            Icons.Default.Info,
            "Testing Cycle In Progress",
            "Test cases currently being executed for release $releaseTag."
        )
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(borderColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = borderColor, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = statusText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = borderColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subText,
                    fontSize = 12.sp,
                    color = Color(0xFF37474F)
                )
            }
        }
    }
}

@Composable
fun ProjectAndRunSelector(
    projects: List<com.example.data.model.ProjectEntity>,
    selectedProjectId: Long?,
    testRuns: List<com.example.data.model.TestRunEntity>,
    selectedRunId: Long?,
    onSelectProject: (Long) -> Unit,
    onSelectRun: (Long?) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Target Project Scope:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                projects.forEach { proj ->
                    val isSelected = proj.id == selectedProjectId
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectProject(proj.id) },
                        label = {
                            Text(
                                text = "${proj.code} (${proj.targetRelease})",
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MpesaGreen.copy(alpha = 0.15f),
                            selectedLabelColor = MpesaGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Test Run Cycle:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (selectedRunId != null) {
                    Text(
                        text = "Filtered by Run",
                        fontSize = 11.sp,
                        color = MpesaGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedRunId == null,
                    onClick = { onSelectRun(null) },
                    label = { Text("All Test Cycles", fontSize = 11.sp) }
                )
                testRuns.forEach { run ->
                    val isSelected = run.id == selectedRunId
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectRun(run.id) },
                        label = {
                            Text(
                                text = run.name.take(24) + if (run.name.length > 24) "..." else "",
                                fontSize = 11.sp
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun KpiOverviewCards(summary: DashboardSummary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Overall Pass Rate
        ElevatedCard(
            modifier = Modifier
                .weight(1f)
                .testTag("metric_pass_rate"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Pass Rate", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${summary.overallPassRate}%",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (summary.overallPassRate >= 80) StatusPassed else StatusFailed
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { summary.overallPassRate / 100f },
                    color = if (summary.overallPassRate >= 80) StatusPassed else StatusFailed,
                    trackColor = Color(0xFFE0E0E0),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${summary.passed} passed of ${summary.passed + summary.failed + summary.blocked}",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }

        // Executed / Total Tests
        ElevatedCard(
            modifier = Modifier
                .weight(1f)
                .testTag("metric_total_tests"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Total Tests", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${summary.totalCases}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                MultiSegmentProgressBar(
                    passed = summary.passed,
                    failed = summary.failed,
                    blocked = summary.blocked,
                    untested = summary.untested,
                    modifier = Modifier.height(6.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${summary.failed} failed • ${summary.blocked} blocked",
                    fontSize = 10.sp,
                    color = StatusFailed
                )
            }
        }

        // Open Defects
        ElevatedCard(
            modifier = Modifier
                .weight(1f)
                .testTag("metric_open_bugs"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Open Defects", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${summary.openDefectsCount}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (summary.criticalDefectsCount > 0) StatusFailed else Color(0xFFE65100)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = if (summary.criticalDefectsCount > 0) Color(0xFFFFEBEE) else Color(0xFFFFF3E0),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "${summary.criticalDefectsCount} Critical/P1",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (summary.criticalDefectsCount > 0) StatusFailed else Color(0xFFE65100),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PlatformComparisonCard(summary: DashboardSummary) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("platform_comparison_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.CompareArrows,
                    contentDescription = null,
                    tint = MpesaGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Consumer vs Merchant Platform Breakdown",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Consumer Platform Side
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = ChannelConsumerApp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Consumer Platform",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChannelConsumerApp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${summary.consumerPlatform.passRatePercentage}%",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChannelConsumerApp
                            )
                            Text(
                                text = "${summary.consumerPlatform.passed}/${summary.consumerPlatform.totalExecutions} passed",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { summary.consumerPlatform.passRatePercentage / 100f },
                            color = ChannelConsumerApp,
                            trackColor = Color(0xFFDCFCE7),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${summary.consumerPlatform.failed} failed • ${summary.consumerPlatform.openDefectsCount} open bugs",
                            fontSize = 10.sp,
                            color = if (summary.consumerPlatform.failed > 0) StatusFailed else Color.Gray
                        )
                    }
                }

                // Merchant Platform Side
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF5FF)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Store,
                                contentDescription = null,
                                tint = ChannelMerchantApp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Merchant Platform",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChannelMerchantApp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${summary.merchantPlatform.passRatePercentage}%",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChannelMerchantApp
                            )
                            Text(
                                text = "${summary.merchantPlatform.passed}/${summary.merchantPlatform.totalExecutions} passed",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { summary.merchantPlatform.passRatePercentage / 100f },
                            color = ChannelMerchantApp,
                            trackColor = Color(0xFFF3E8FF),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${summary.merchantPlatform.failed} failed • ${summary.merchantPlatform.openDefectsCount} open bugs",
                            fontSize = 10.sp,
                            color = if (summary.merchantPlatform.failed > 0) StatusFailed else Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChannelCardsGrid(
    channelMetrics: Map<ChannelType, ChannelMetric>,
    onSelectChannel: (ChannelType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ChannelType.entries.forEach { channel ->
            val metric = channelMetrics[channel]
            ChannelMetricCard(
                channel = channel,
                metric = metric,
                onClick = { onSelectChannel(channel) }
            )
        }
    }
}

@Composable
fun ChannelMetricCard(
    channel: ChannelType,
    metric: ChannelMetric?,
    onClick: () -> Unit
) {
    val passed = metric?.passed ?: 0
    val failed = metric?.failed ?: 0
    val blocked = metric?.blocked ?: 0
    val untested = metric?.untested ?: 0
    val passRate = metric?.passRatePercentage ?: 0
    val openDefects = metric?.openDefectsCount ?: 0
    val criticalDefects = metric?.criticalDefectsCount ?: 0

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("channel_card_${channel.name}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChannelBadge(channel = channel)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$passRate%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            passRate >= 90 -> StatusPassed
                            passRate >= 70 -> Color(0xFFE65100)
                            else -> StatusFailed
                        }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "pass",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = channel.description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
            MultiSegmentProgressBar(
                passed = passed,
                failed = failed,
                blocked = blocked,
                untested = untested
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "✔ $passed", fontSize = 11.sp, color = StatusPassed, fontWeight = FontWeight.SemiBold)
                    Text(text = "✖ $failed", fontSize = 11.sp, color = StatusFailed, fontWeight = FontWeight.SemiBold)
                    Text(text = "⊘ $blocked", fontSize = 11.sp, color = StatusBlocked, fontWeight = FontWeight.SemiBold)
                    Text(text = "◌ $untested", fontSize = 11.sp, color = Color.Gray)
                }

                if (openDefects > 0) {
                    Surface(
                        color = if (criticalDefects > 0) Color(0xFFFFEBEE) else Color(0xFFFFF3E0),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "$openDefects Bug${if (openDefects > 1) "s" else ""}" +
                                    if (criticalDefects > 0) " ($criticalDefects Critical)" else "",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (criticalDefects > 0) StatusFailed else Color(0xFFE65100),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Text(
                        text = "Zero Bugs",
                        fontSize = 10.sp,
                        color = StatusPassed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun DefectSummaryCard(summary: DashboardSummary, onViewBugs: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("defect_summary_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.BugReport,
                        contentDescription = null,
                        tint = StatusFailed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Defect Lifecycle & Triage",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = onViewBugs) {
                    Text("View Defect Hub", fontSize = 12.sp)
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DefectTriagePill(title = "Total Open", count = summary.openDefectsCount, color = Color(0xFF1E293B))
                DefectTriagePill(title = "P1 Critical", count = summary.criticalDefectsCount, color = StatusFailed)
                DefectTriagePill(title = "Consumer Bugs", count = summary.consumerPlatform.openDefectsCount, color = ChannelConsumerApp)
                DefectTriagePill(title = "Merchant Bugs", count = summary.merchantPlatform.openDefectsCount, color = ChannelMerchantApp)
            }
        }
    }
}

@Composable
fun DefectTriagePill(title: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$count", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

data class Quintuple<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
