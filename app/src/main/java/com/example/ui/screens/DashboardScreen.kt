package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ProjectEntity
import com.example.ui.TestTrackViewModel
import com.example.ui.theme.ChannelConsumerApp
import com.example.ui.theme.ChannelMerchantApp
import com.example.ui.theme.MpesaGreen

/**
 * Three Project Status Categories requested for the Dashboard statistics diagram:
 * 1. Ongoing Project (Active, In Testing, In Progress)
 * 2. Completed Project (Completed, QA Signed-off, Released)
 * 3. Onhold Project (On Hold, Blocked, Paused, Pending)
 */
enum class ProjectCategoryType(
    val title: String,
    val color: Color,
    val lightBgColor: Color,
    val description: String
) {
    ONGOING(
        title = "Ongoing Project",
        color = Color(0xFF0284C7),         // Sky Blue
        lightBgColor = Color(0xFFE0F2FE),  // Very light blue
        description = "Active testing & test run cycles"
    ),
    COMPLETED(
        title = "Completed Project",
        color = Color(0xFF10B981),         // M-Pesa Emerald
        lightBgColor = Color(0xFFD1FAE5),  // Very light green
        description = "QA signed-off & release ready"
    ),
    ONHOLD(
        title = "Onhold Project",
        color = Color(0xFFF59E0B),         // Warm Amber
        lightBgColor = Color(0xFFFEF3C7),  // Very light amber
        description = "Blocked or awaiting dependencies"
    );

    companion object {
        fun fromProjectStatus(status: String): ProjectCategoryType {
            val s = status.trim().lowercase()
            return when {
                s == "completed" || s == "released" || s == "done" || s == "closed" -> COMPLETED
                s == "on hold" || s == "onhold" || s == "blocked" || s == "paused" || s == "hold" -> ONHOLD
                else -> ONGOING // "active", "in testing", "in progress", etc.
            }
        }
    }
}

@Composable
fun DashboardScreen(
    viewModel: TestTrackViewModel,
    onNavigateToTestCases: (String?) -> Unit,
    onNavigateToRuns: () -> Unit = {},
    onNavigateToDefects: (String?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val testCases by viewModel.testCases.collectAsStateWithLifecycle()

    // Categorization
    val ongoingProjects = remember(projects) {
        projects.filter { ProjectCategoryType.fromProjectStatus(it.status) == ProjectCategoryType.ONGOING }
    }
    val completedProjects = remember(projects) {
        projects.filter { ProjectCategoryType.fromProjectStatus(it.status) == ProjectCategoryType.COMPLETED }
    }
    val onholdProjects = remember(projects) {
        projects.filter { ProjectCategoryType.fromProjectStatus(it.status) == ProjectCategoryType.ONHOLD }
    }

    val totalProjectsCount = projects.size

    // Selected filter for interactive inspection
    var selectedFilterCategory by remember { mutableStateOf<ProjectCategoryType?>(null) }

    val displayedProjects = remember(projects, selectedFilterCategory) {
        if (selectedFilterCategory == null) {
            projects
        } else {
            projects.filter { ProjectCategoryType.fromProjectStatus(it.status) == selectedFilterCategory }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Dashboard Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Project Statistics",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Ongoing, Completed & Onhold Project Breakdown",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MpesaGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$totalProjectsCount Total Projects",
                        color = MpesaGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // 2. MAIN PROJECT STATISTICS IN DIAGRAM (Circular Donut Chart)
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("project_statistics_diagram_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Status Distribution Diagram",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Live Metrics",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Donut Chart Canvas
                    ProjectStatusDonutDiagram(
                        ongoingCount = ongoingProjects.size,
                        completedCount = completedProjects.size,
                        onholdCount = onholdProjects.size,
                        totalCount = totalProjectsCount,
                        selectedCategory = selectedFilterCategory,
                        onSelectCategory = { cat ->
                            selectedFilterCategory = if (selectedFilterCategory == cat) null else cat
                        }
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Diagram Legend & Quick Taps
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DiagramLegendItem(
                            label = "Ongoing",
                            count = ongoingProjects.size,
                            percent = if (totalProjectsCount > 0) (ongoingProjects.size * 100) / totalProjectsCount else 0,
                            color = ProjectCategoryType.ONGOING.color,
                            isSelected = selectedFilterCategory == ProjectCategoryType.ONGOING,
                            onClick = {
                                selectedFilterCategory = if (selectedFilterCategory == ProjectCategoryType.ONGOING) null else ProjectCategoryType.ONGOING
                            }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        DiagramLegendItem(
                            label = "Completed",
                            count = completedProjects.size,
                            percent = if (totalProjectsCount > 0) (completedProjects.size * 100) / totalProjectsCount else 0,
                            color = ProjectCategoryType.COMPLETED.color,
                            isSelected = selectedFilterCategory == ProjectCategoryType.COMPLETED,
                            onClick = {
                                selectedFilterCategory = if (selectedFilterCategory == ProjectCategoryType.COMPLETED) null else ProjectCategoryType.COMPLETED
                            }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        DiagramLegendItem(
                            label = "Onhold",
                            count = onholdProjects.size,
                            percent = if (totalProjectsCount > 0) (onholdProjects.size * 100) / totalProjectsCount else 0,
                            color = ProjectCategoryType.ONHOLD.color,
                            isSelected = selectedFilterCategory == ProjectCategoryType.ONHOLD,
                            onClick = {
                                selectedFilterCategory = if (selectedFilterCategory == ProjectCategoryType.ONHOLD) null else ProjectCategoryType.ONHOLD
                            }
                        )
                    }
                }
            }
        }

        // 3. THREE DETAILED STATISTIC CARDS (Ongoing, Completed, Onhold)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Ongoing Project Stat Card
                val ongoingPct = if (totalProjectsCount > 0) (ongoingProjects.size * 100) / totalProjectsCount else 0
                ProjectStatMetricCard(
                    category = ProjectCategoryType.ONGOING,
                    count = ongoingProjects.size,
                    percentage = ongoingPct,
                    isSelected = selectedFilterCategory == ProjectCategoryType.ONGOING,
                    testTag = "stat_card_ongoing",
                    onClick = {
                        selectedFilterCategory = if (selectedFilterCategory == ProjectCategoryType.ONGOING) null else ProjectCategoryType.ONGOING
                    }
                )

                // Completed Project Stat Card
                val completedPct = if (totalProjectsCount > 0) (completedProjects.size * 100) / totalProjectsCount else 0
                ProjectStatMetricCard(
                    category = ProjectCategoryType.COMPLETED,
                    count = completedProjects.size,
                    percentage = completedPct,
                    isSelected = selectedFilterCategory == ProjectCategoryType.COMPLETED,
                    testTag = "stat_card_completed",
                    onClick = {
                        selectedFilterCategory = if (selectedFilterCategory == ProjectCategoryType.COMPLETED) null else ProjectCategoryType.COMPLETED
                    }
                )

                // Onhold Project Stat Card
                val onholdPct = if (totalProjectsCount > 0) (onholdProjects.size * 100) / totalProjectsCount else 0
                ProjectStatMetricCard(
                    category = ProjectCategoryType.ONHOLD,
                    count = onholdProjects.size,
                    percentage = onholdPct,
                    isSelected = selectedFilterCategory == ProjectCategoryType.ONHOLD,
                    testTag = "stat_card_onhold",
                    onClick = {
                        selectedFilterCategory = if (selectedFilterCategory == ProjectCategoryType.ONHOLD) null else ProjectCategoryType.ONHOLD
                    }
                )
            }
        }

        // 4. CHANNEL PLATFORM DISTRIBUTION DIAGRAM (Consumer vs Merchant)
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("channel_distribution_diagram")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Channel Platform Distribution",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Distribution across Consumer (*334# & App) and Merchant (*234# & App) channels",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val consumerCount = projects.count { it.channel.contains("Consumer", ignoreCase = true) }
                    val merchantCount = projects.count { it.channel.contains("Merchant", ignoreCase = true) }
                    val totalChannelAllocated = (consumerCount + merchantCount).coerceAtLeast(1)

                    val consumerPct = (consumerCount * 100) / totalChannelAllocated
                    val merchantPct = (merchantCount * 100) / totalChannelAllocated

                    // Channel Segmented Progress Bar Diagram
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFFE2E8F0))
                    ) {
                        if (consumerCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(consumerCount.toFloat())
                                    .fillMaxSize()
                                    .background(ChannelConsumerApp)
                            )
                        }
                        if (merchantCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(merchantCount.toFloat())
                                    .fillMaxSize()
                                    .background(ChannelMerchantApp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(ChannelConsumerApp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Consumer Platform: $consumerCount Projects ($consumerPct%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ChannelConsumerApp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(ChannelMerchantApp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Merchant Platform: $merchantCount Projects ($merchantPct%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ChannelMerchantApp
                            )
                        }
                    }
                }
            }
        }

        // 5. INTERACTIVE CATEGORY INSPECTOR (Compact Table/List)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Project Category Inspector",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (selectedFilterCategory != null) {
                    Text(
                        text = "Clear Filter ✕",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MpesaGreen,
                        modifier = Modifier.clickable { selectedFilterCategory = null }
                    )
                }
            }
        }

        // Filter Chips Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilterCategory == null,
                    onClick = { selectedFilterCategory = null },
                    label = { Text("All ($totalProjectsCount)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MpesaGreen,
                        selectedLabelColor = Color.White
                    )
                )

                FilterChip(
                    selected = selectedFilterCategory == ProjectCategoryType.ONGOING,
                    onClick = {
                        selectedFilterCategory = if (selectedFilterCategory == ProjectCategoryType.ONGOING) null else ProjectCategoryType.ONGOING
                    },
                    label = { Text("Ongoing (${ongoingProjects.size})", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ProjectCategoryType.ONGOING.color,
                        selectedLabelColor = Color.White
                    )
                )

                FilterChip(
                    selected = selectedFilterCategory == ProjectCategoryType.COMPLETED,
                    onClick = {
                        selectedFilterCategory = if (selectedFilterCategory == ProjectCategoryType.COMPLETED) null else ProjectCategoryType.COMPLETED
                    },
                    label = { Text("Completed (${completedProjects.size})", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ProjectCategoryType.COMPLETED.color,
                        selectedLabelColor = Color.White
                    )
                )

                FilterChip(
                    selected = selectedFilterCategory == ProjectCategoryType.ONHOLD,
                    onClick = {
                        selectedFilterCategory = if (selectedFilterCategory == ProjectCategoryType.ONHOLD) null else ProjectCategoryType.ONHOLD
                    },
                    label = { Text("Onhold (${onholdProjects.size})", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ProjectCategoryType.ONHOLD.color,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Compact Project Table/List based on selected category
        if (displayedProjects.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No projects match the selected category.",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(displayedProjects, key = { it.id }) { proj ->
                val casesForProj = testCases.filter { it.projectId == proj.id }
                val cat = ProjectCategoryType.fromProjectStatus(proj.status)

                OutlinedCard(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.selectProject(proj.id)
                            onNavigateToTestCases(null)
                        }
                        .testTag("dashboard_project_row_${proj.code}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(cat.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = proj.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = proj.code,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Channel: ${proj.channel} • ${casesForProj.size} Test Cases",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            color = cat.lightBgColor,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = proj.status,
                                color = cat.color,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Direct Navigation Button to Test Cases
        item {
            Button(
                onClick = { onNavigateToTestCases(null) },
                colors = ButtonDefaults.buttonColors(containerColor = MpesaGreen),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("dashboard_manage_test_cases_button")
            ) {
                Text(
                    text = "Manage Test Cases in Test Cases Tab →",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

/**
 * Modern Jetpack Compose Canvas Donut Chart for:
 * Ongoing Project, Completed Project, Onhold Project
 */
@Composable
fun ProjectStatusDonutDiagram(
    ongoingCount: Int,
    completedCount: Int,
    onholdCount: Int,
    totalCount: Int,
    selectedCategory: ProjectCategoryType?,
    onSelectCategory: (ProjectCategoryType) -> Unit
) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(ongoingCount, completedCount, onholdCount, totalCount) {
        animatedProgress.snapTo(0f)
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = Modifier
            .size(190.dp)
            .testTag("project_statistics_donut_chart"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 22.dp.toPx()
            val canvasSize = size.minDimension
            val radius = (canvasSize - strokeWidth) / 2f
            val centerOffset = Offset(size.width / 2f, size.height / 2f)
            val arcSize = Size(radius * 2f, radius * 2f)
            val topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius)

            // Background base track
            drawArc(
                color = Color(0xFFF1F5F9),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )

            if (totalCount > 0) {
                var currentAngle = -90f // Start from 12 o'clock

                val ongoingSweep = (ongoingCount.toFloat() / totalCount) * 360f * animatedProgress.value
                val completedSweep = (completedCount.toFloat() / totalCount) * 360f * animatedProgress.value
                val onholdSweep = (onholdCount.toFloat() / totalCount) * 360f * animatedProgress.value

                val hasMultipleSegments = listOf(ongoingCount, completedCount, onholdCount).count { it > 0 } > 1
                val gap = if (hasMultipleSegments) 4f else 0f

                // Draw Ongoing segment
                if (ongoingCount > 0 && ongoingSweep > gap) {
                    val color = if (selectedCategory == null || selectedCategory == ProjectCategoryType.ONGOING) {
                        ProjectCategoryType.ONGOING.color
                    } else {
                        ProjectCategoryType.ONGOING.color.copy(alpha = 0.25f)
                    }
                    drawArc(
                        color = color,
                        startAngle = currentAngle + (gap / 2f),
                        sweepAngle = (ongoingSweep - gap).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                currentAngle += (ongoingCount.toFloat() / totalCount) * 360f * animatedProgress.value

                // Draw Completed segment
                if (completedCount > 0 && completedSweep > gap) {
                    val color = if (selectedCategory == null || selectedCategory == ProjectCategoryType.COMPLETED) {
                        ProjectCategoryType.COMPLETED.color
                    } else {
                        ProjectCategoryType.COMPLETED.color.copy(alpha = 0.25f)
                    }
                    drawArc(
                        color = color,
                        startAngle = currentAngle + (gap / 2f),
                        sweepAngle = (completedSweep - gap).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                currentAngle += (completedCount.toFloat() / totalCount) * 360f * animatedProgress.value

                // Draw Onhold segment
                if (onholdCount > 0 && onholdSweep > gap) {
                    val color = if (selectedCategory == null || selectedCategory == ProjectCategoryType.ONHOLD) {
                        ProjectCategoryType.ONHOLD.color
                    } else {
                        ProjectCategoryType.ONHOLD.color.copy(alpha = 0.25f)
                    }
                    drawArc(
                        color = color,
                        startAngle = currentAngle + (gap / 2f),
                        sweepAngle = (onholdSweep - gap).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
        }

        // Center Content of Donut
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val centerCount = when (selectedCategory) {
                ProjectCategoryType.ONGOING -> ongoingCount
                ProjectCategoryType.COMPLETED -> completedCount
                ProjectCategoryType.ONHOLD -> onholdCount
                null -> totalCount
            }
            val centerLabel = when (selectedCategory) {
                ProjectCategoryType.ONGOING -> "Ongoing"
                ProjectCategoryType.COMPLETED -> "Completed"
                ProjectCategoryType.ONHOLD -> "Onhold"
                null -> "Projects"
            }
            val centerColor = when (selectedCategory) {
                ProjectCategoryType.ONGOING -> ProjectCategoryType.ONGOING.color
                ProjectCategoryType.COMPLETED -> ProjectCategoryType.COMPLETED.color
                ProjectCategoryType.ONHOLD -> ProjectCategoryType.ONHOLD.color
                null -> MaterialTheme.colorScheme.onSurface
            }

            Text(
                text = "$centerCount",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = centerColor
            )
            Text(
                text = centerLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Clickable Legend Pill under Diagram
 */
@Composable
fun DiagramLegendItem(
    label: String,
    count: Int,
    percent: Int,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) color.copy(alpha = 0.15f) else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, color) else null,
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = "$count ($percent%)",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Detailed Metric Card for each Project Category:
 * Ongoing Project, Completed Project, Onhold Project
 */
@Composable
fun ProjectStatMetricCard(
    category: ProjectCategoryType,
    count: Int,
    percentage: Int,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val icon = when (category) {
        ProjectCategoryType.ONGOING -> Icons.Default.PlayArrow
        ProjectCategoryType.COMPLETED -> Icons.Default.CheckCircle
        ProjectCategoryType.ONHOLD -> Icons.Default.Warning
    }

    ElevatedCard(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isSelected) category.lightBgColor else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) category.color else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(category.lightBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category.title,
                        tint = category.color,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = category.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = category.description,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Stat Counter & Percentage
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$count",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = category.color
                )
                Surface(
                    color = category.color.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "$percentage% of Total",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = category.color,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
