package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExecutionStatus
import com.example.data.model.TestCaseEntity

/**
 * Data holder for the exact QA Reporting Metrics table from Image 2:
 * TTC, STC, Pass, Fail, Blocked, N/A, Executed Total, UnExecuted, Execution Rate, UnExecuted Rate, Pass Rate, Fail Rate
 */
data class QAReportingMetrics(
    val ttc: Int,              // Total Test Cases
    val stc: Int,              // Scope Test Cases
    val pass: Int,             // Pass count
    val fail: Int,             // Fail count
    val blocked: Int,          // Blocked count
    val na: Int,               // N/A count
    val executedTotal: Int,    // Pass + Fail + Blocked
    val unExecuted: Int,       // Untested / Pending
    val executionRate: Int,    // (Executed / TTC) %
    val unExecutedRate: Int,   // (UnExecuted / TTC) %
    val passRate: Int,         // (Pass / (Pass + Fail)) %
    val failRate: Int          // (Fail / (Pass + Fail)) %
) {
    companion object {
        fun fromTestCases(cases: List<TestCaseEntity>): QAReportingMetrics {
            val total = cases.size
            if (total == 0) {
                return QAReportingMetrics(
                    ttc = 0, stc = 0, pass = 0, fail = 0, blocked = 0, na = 0,
                    executedTotal = 0, unExecuted = 0, executionRate = 0,
                    unExecutedRate = 0, passRate = 0, failRate = 0
                )
            }

            val passCount = cases.count { it.status == ExecutionStatus.PASSED || it.appStatus == ExecutionStatus.PASSED }
            val failCount = cases.count { it.status == ExecutionStatus.FAILED || it.appStatus == ExecutionStatus.FAILED }
            val blockedCount = cases.count { it.status == ExecutionStatus.BLOCKED || it.appStatus == ExecutionStatus.BLOCKED }
            val naCount = cases.count { it.status == ExecutionStatus.NA && it.appStatus == ExecutionStatus.NA }

            val executed = passCount + failCount + blockedCount
            val unExec = (total - executed - naCount).coerceAtLeast(0)
            val scope = total - naCount

            val execRate = if (total > 0) ((executed * 100) / total) else 0
            val unExecRate = (100 - execRate).coerceAtLeast(0)

            val evaluatedForPass = passCount + failCount
            val pRate = if (evaluatedForPass > 0) ((passCount * 100) / evaluatedForPass) else 0
            val fRate = if (evaluatedForPass > 0) (100 - pRate) else 0

            return QAReportingMetrics(
                ttc = total,
                stc = scope,
                pass = passCount,
                fail = failCount,
                blocked = blockedCount,
                na = naCount,
                executedTotal = executed,
                unExecuted = unExec,
                executionRate = execRate,
                unExecutedRate = unExecRate,
                passRate = pRate,
                failRate = fRate
            )
        }
    }
}

/**
 * Reporting Diagram Component matching Image 2:
 * 1. Metrics Table (TTC, STC, Pass, Fail, Blocked, N/A, Executed Total, UnExecuted, Execution Rate, UnExecuted Rate, Pass Rate, Fail Rate)
 * 2. Three Donut Diagrams:
 *    - Diagram 1: Pass Rate (Pass Rate vs Fail Rate)
 *    - Diagram 2: Status (Pass, Fail, Blocked, N/A)
 *    - Diagram 3: Execution Rate (Execution Rate vs UnExecuted Rate)
 */
@Composable
fun QAReportingDiagramView(
    metrics: QAReportingMetrics,
    projectName: String = "All Test Cases",
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .testTag("qa_reporting_diagram_view")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "QA Execution & Reporting Diagrams",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Project Scope: $projectName",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "${metrics.passRate}% Pass Rate",
                        color = Color(0xFF15803D),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable Content for Table + 3 Diagrams
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                // 1. LEFT METRICS TABLE (Matching Image 2 exact rows)
                QAMetricsTableView(metrics = metrics)

                // 2. DIAGRAM 1: Pass Rate (Pass Rate vs Fail Rate)
                QADonutChartCard(
                    title = "Pass Rate",
                    slices = listOf(
                        DonutSlice(label = "Pass Rate", percentage = metrics.passRate, color = Color(0xFF84CC16)), // Lime / Green
                        DonutSlice(label = "Fail Rate", percentage = metrics.failRate, color = Color(0xFFEA580C))  // Orange
                    ),
                    centerLabel = "${metrics.passRate}%",
                    centerSub = "Pass Rate"
                )

                // 3. DIAGRAM 2: Status (Pass, Fail, Blocked, N/A)
                val totalStatus = (metrics.pass + metrics.fail + metrics.blocked + metrics.na).coerceAtLeast(1)
                val passStatusPct = (metrics.pass * 100) / totalStatus
                val failStatusPct = (metrics.fail * 100) / totalStatus
                val blockedStatusPct = (metrics.blocked * 100) / totalStatus
                val naStatusPct = (metrics.na * 100) / totalStatus

                QADonutChartCard(
                    title = "Status",
                    slices = listOf(
                        DonutSlice(label = "Pass", percentage = passStatusPct, color = Color(0xFF84CC16)),    // Green
                        DonutSlice(label = "Fail", percentage = failStatusPct, color = Color(0xFFEA580C)),    // Orange
                        DonutSlice(label = "Blocked", percentage = blockedStatusPct, color = Color(0xFF94A3B8)), // Gray
                        DonutSlice(label = "N/A", percentage = naStatusPct, color = Color(0xFFEAB308))        // Yellow
                    ),
                    centerLabel = "${metrics.executedTotal}",
                    centerSub = "Total Exec"
                )

                // 4. DIAGRAM 3: Execution Rate (Execution Rate vs UnExecuted Rate)
                QADonutChartCard(
                    title = "Execution Rate",
                    slices = listOf(
                        DonutSlice(label = "Execution Rate", percentage = metrics.executionRate, color = Color(0xFF2563EB)),  // Blue
                        DonutSlice(label = "UnExecuted Rate", percentage = metrics.unExecutedRate, color = Color(0xFFEA580C)) // Orange
                    ),
                    centerLabel = "${metrics.executionRate}%",
                    centerSub = "Executed"
                )
            }
        }
    }
}

/**
 * Metrics Table matching the exact rows from Image 2
 */
@Composable
fun QAMetricsTableView(metrics: QAReportingMetrics) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
        color = Color.White,
        modifier = Modifier.width(170.dp)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F5F9))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Metric", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F172A))
                Text(text = "Value", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F172A))
            }
            Divider(color = Color(0xFFCBD5E1))

            val tableRows = listOf(
                Pair("TTC", "${metrics.ttc}"),
                Pair("STC", "${metrics.stc}"),
                Pair("Pass", "${metrics.pass}"),
                Pair("Fail", "${metrics.fail}"),
                Pair("Blocked", "${metrics.blocked}"),
                Pair("N/A", "${metrics.na}"),
                Pair("Executed Total", "${metrics.executedTotal}"),
                Pair("UnExecuted", "${metrics.unExecuted}"),
                Pair("Execution Rate", "${metrics.executionRate}%"),
                Pair("UnExecuted Rate", "${metrics.unExecutedRate}%"),
                Pair("Pass Rate", "${metrics.passRate}%"),
                Pair("Fail Rate", "${metrics.failRate}%")
            )

            tableRows.forEachIndexed { idx, row ->
                val isPass = row.first == "Pass" || row.first == "Pass Rate"
                val isFail = row.first == "Fail" || row.first == "Fail Rate"
                val bgColor = when {
                    isPass -> Color(0xFFF0FDF4)
                    isFail -> Color(0xFFFFF7ED)
                    idx % 2 == 1 -> Color(0xFFF8FAFC)
                    else -> Color.White
                }
                val textColor = when {
                    isPass -> Color(0xFF15803D)
                    isFail -> Color(0xFFC2410C)
                    else -> Color(0xFF1E293B)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bgColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = row.first,
                        fontSize = 11.sp,
                        fontWeight = if (isPass || isFail || row.first.contains("Rate")) FontWeight.Bold else FontWeight.Medium,
                        color = textColor
                    )
                    Text(
                        text = row.second,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
                if (idx < tableRows.size - 1) {
                    Divider(color = Color(0xFFE2E8F0), thickness = 0.5.dp)
                }
            }
        }
    }
}

data class DonutSlice(
    val label: String,
    val percentage: Int,
    val color: Color
)

/**
 * Individual Donut Chart Card matching Image 2
 */
@Composable
fun QADonutChartCard(
    title: String,
    slices: List<DonutSlice>,
    centerLabel: String,
    centerSub: String
) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(slices) {
        animatedProgress.snapTo(0f)
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        color = Color.White,
        modifier = Modifier
            .width(220.dp)
            .padding(vertical = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Chart Title
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Canvas Donut
            Box(
                modifier = Modifier.size(130.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 18.dp.toPx()
                    val canvasSize = size.minDimension
                    val radius = (canvasSize - strokeWidth) / 2f
                    val centerOffset = Offset(size.width / 2f, size.height / 2f)
                    val arcSize = Size(radius * 2f, radius * 2f)
                    val topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius)

                    // Base track
                    drawArc(
                        color = Color(0xFFF1F5F9),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )

                    var currentAngle = -90f
                    val validSlices = slices.filter { it.percentage > 0 }
                    val gap = if (validSlices.size > 1) 3f else 0f

                    validSlices.forEach { slice ->
                        val sweep = (slice.percentage.toFloat() / 100f) * 360f * animatedProgress.value
                        if (sweep > gap) {
                            drawArc(
                                color = slice.color,
                                startAngle = currentAngle + (gap / 2f),
                                sweepAngle = (sweep - gap).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        currentAngle += sweep
                    }
                }

                // Center Text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = centerLabel,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = centerSub,
                        fontSize = 9.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend below chart (Matching Image 2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                slices.forEachIndexed { index, slice ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(slice.color)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${slice.label} (${slice.percentage}%)",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }
        }
    }
}
