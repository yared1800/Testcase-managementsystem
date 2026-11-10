package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PlatformType(val displayName: String) {
    CONSUMER("Consumer Platform"),
    MERCHANT("Merchant Platform")
}

enum class ChannelType(
    val displayName: String,
    val shortCode: String,
    val platform: PlatformType,
    val description: String
) {
    CONSUMER_USSD(
        displayName = "Consumer USSD",
        shortCode = "*334#",
        platform = PlatformType.CONSUMER,
        description = "Feature phone & SIM toolkit *334# menu session"
    ),
    CONSUMER_APP(
        displayName = "Consumer App",
        shortCode = "App",
        platform = PlatformType.CONSUMER,
        description = "M-Pesa Consumer Mobile Application (Android/iOS)"
    ),
    MERCHANT_USSD(
        displayName = "Merchant USSD",
        shortCode = "*234#",
        platform = PlatformType.MERCHANT,
        description = "Merchant Till / Paybill management *234# USSD session"
    ),
    MERCHANT_APP(
        displayName = "Merchant App",
        shortCode = "Biz App",
        platform = PlatformType.MERCHANT,
        description = "M-Pesa for Business Mobile Application"
    );

    companion object {
        fun fromString(value: String): ChannelType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: CONSUMER_USSD
        }
    }
}

enum class Priority(val label: String, val weight: Int) {
    CRITICAL("Critical", 4),
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1)
}

enum class TestType(val label: String) {
    FUNCTIONAL("Functional"),
    SMOKE("Smoke Test"),
    REGRESSION("Regression"),
    BOUNDARY("Boundary & Limit"),
    SECURITY("Security & PIN"),
    PERFORMANCE("Timeout & Offline")
}

enum class ExecutionStatus(val label: String) {
    PASSED("Pass"),
    FAILED("Fail"),
    BLOCKED("Blocked"),
    NA("N/A"),
    UNTESTED("Untested"),
    RETEST("Retest")
}

enum class DefectSeverity(val label: String) {
    CRITICAL("P1 - Critical"),
    MAJOR("P2 - Major"),
    MINOR("P3 - Minor"),
    TRIVIAL("P4 - Trivial")
}

enum class DefectStatus(val label: String) {
    NEW("New / Open"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    RETEST("In Retest"),
    CLOSED("Closed"),
    REOPENED("Reopened")
}

enum class UserRole(val label: String, val level: String) {
    QA_ENGINEER("QA Engineer", "Executes tests, logs bugs"),
    QA_LEAD("QA Lead", "Designs test suites, manages runs"),
    TEST_MANAGER("Test Manager", "Approves releases, audits metrics")
}

data class TestStep(
    val stepNumber: Int,
    val description: String,
    val expectedResult: String
)

@Entity(tableName = "qa_users")
data class QaUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val password: String = "123456",
    val role: UserRole,
    val department: String
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val code: String,
    val description: String,
    val targetRelease: String,
    val status: String = "Active", // "Active", "In Testing", "Completed", "Blocked"
    val channel: String = "Consumer & Merchant (USSD & App)",
    val createdBy: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_suites")
data class TestSuiteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val description: String,
    val targetPlatform: PlatformType,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_cases")
data class TestCaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customId: String,
    val projectId: Long,
    val suiteId: Long,
    val title: String,
    val scenario: String = "Positive Flow",
    val description: String,
    val preconditions: String,
    val platform: PlatformType,
    val channel: ChannelType,
    val priority: Priority,
    val testType: TestType,
    val steps: List<TestStep>,
    val accountType: String = "Main Account", // Main Account, Reward Account, Merchant Float, etc.
    val purchaseType: String = "Self",       // Self, Gift, Bundle, etc.
    val location: String = "Safaricom SIM 1",// Location column from Image 1
    val resource: String = "",               // Resource column from Image 1 (e.g. Daily 120MB + 120MB)
    val ussdStatus: ExecutionStatus = ExecutionStatus.UNTESTED,     // Empty by default for user to fill while running
    val appStatus: ExecutionStatus = ExecutionStatus.UNTESTED,      // Empty by default for user to fill while running
    val status: ExecutionStatus = ExecutionStatus.UNTESTED,
    val isActive: Boolean = true,             // Active / Inactive toggle
    val remark: String = "",
    val createdBy: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_runs")
data class TestRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val environment: String,
    val targetChannel: String = "ALL", // ALL or ChannelType
    val status: String = "IN_PROGRESS", // NOT_STARTED, IN_PROGRESS, COMPLETED
    val createdBy: String,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(tableName = "test_executions")
data class TestExecutionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val runId: Long,
    val testCaseId: Long,
    val status: ExecutionStatus = ExecutionStatus.UNTESTED,
    val actualResult: String = "",
    val executedChannel: ChannelType,
    val executedBy: String = "",
    val durationSeconds: Int = 0,
    val executedAt: Long? = null,
    val linkedDefectIds: String = "" // comma separated IDs e.g. "BUG-101"
)

@Entity(tableName = "defects")
data class DefectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customId: String,
    val projectId: Long,
    val testCaseId: Long? = null,
    val testRunId: Long? = null,
    val title: String,
    val description: String,
    val platform: PlatformType,
    val channel: ChannelType,
    val severity: DefectSeverity,
    val status: DefectStatus = DefectStatus.NEW,
    val stepsToReproduce: String,
    val expectedResult: String,
    val actualResult: String,
    val assignee: String,
    val reportedBy: String,
    val resolutionNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
