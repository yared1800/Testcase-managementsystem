package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.TestTrackDatabase
import com.example.data.model.ChannelType
import com.example.data.model.DefectEntity
import com.example.data.model.DefectSeverity
import com.example.data.model.DefectStatus
import com.example.data.model.ExecutionStatus
import com.example.data.model.PlatformType
import com.example.data.model.Priority
import com.example.data.model.ProjectEntity
import com.example.data.model.QaUserEntity
import com.example.data.model.TestCaseEntity
import com.example.data.model.TestExecutionEntity
import com.example.data.model.TestRunEntity
import com.example.data.model.TestStep
import com.example.data.model.TestSuiteEntity
import com.example.data.model.TestType
import com.example.data.model.UserRole
import com.example.data.remote.ChatGPTService
import com.example.data.repository.TestTrackRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChannelMetric(
    val channel: ChannelType,
    val totalTests: Int,
    val totalExecutions: Int,
    val passed: Int,
    val failed: Int,
    val blocked: Int,
    val untested: Int,
    val passRatePercentage: Int,
    val openDefectsCount: Int,
    val criticalDefectsCount: Int
)

data class PlatformMetric(
    val platform: PlatformType,
    val totalTests: Int,
    val totalExecutions: Int,
    val passed: Int,
    val failed: Int,
    val blocked: Int,
    val passRatePercentage: Int,
    val openDefectsCount: Int
)

enum class ReadinessStatus(val label: String, val isApproved: Boolean) {
    APPROVED_FOR_RELEASE("Ready for Sign-Off", true),
    AT_RISK_DEFECTS_PENDING("At Risk - Fix Pending", false),
    BLOCKED_CRITICAL_FAILURES("Blocked - High Severity Failures", false),
    INSUFFICIENT_EXECUTION("Testing In Progress", false)
}

data class DashboardSummary(
    val totalCases: Int,
    val totalExecutions: Int,
    val passed: Int,
    val failed: Int,
    val blocked: Int,
    val untested: Int,
    val overallPassRate: Int,
    val openDefectsCount: Int,
    val criticalDefectsCount: Int,
    val readiness: ReadinessStatus,
    val consumerPlatform: PlatformMetric,
    val merchantPlatform: PlatformMetric,
    val channelMetrics: Map<ChannelType, ChannelMetric>
)

class TestTrackViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TestTrackRepository
    private val chatGPTService = ChatGPTService()
    val projects: StateFlow<List<ProjectEntity>>
    val suites: StateFlow<List<TestSuiteEntity>>
    val testCases: StateFlow<List<TestCaseEntity>>
    val testRuns: StateFlow<List<TestRunEntity>>
    val executions: StateFlow<List<TestExecutionEntity>>
    val defects: StateFlow<List<DefectEntity>>
    val users: StateFlow<List<QaUserEntity>>

    private val _selectedProjectId = MutableStateFlow<Long?>(null)
    val selectedProjectId = _selectedProjectId.asStateFlow()

    private val _selectedRunId = MutableStateFlow<Long?>(null)
    val selectedRunId = _selectedRunId.asStateFlow()

    private val _channelFilter = MutableStateFlow<String>("ALL")
    val channelFilter = _channelFilter.asStateFlow()

    private val _activeUser = MutableStateFlow<QaUserEntity?>(null)
    val activeUser = _activeUser.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated = _isAuthenticated.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError = _authError.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _exportNotice = MutableStateFlow<String?>(null)
    val exportNotice = _exportNotice.asStateFlow()

    init {
        val db = TestTrackDatabase.getDatabase(application, viewModelScope)
        repository = TestTrackRepository(db.testTrackDao())

        projects = repository.allProjects.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        suites = repository.allSuites.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        testCases = repository.allTestCases.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        testRuns = repository.allTestRuns.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        executions = repository.allExecutions.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        defects = repository.allDefects.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        users = repository.allUsers.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        // Select default active project once available and ensure On Hold category exists
        viewModelScope.launch {
            projects.collect { projList ->
                if (_selectedProjectId.value == null && projList.isNotEmpty()) {
                    _selectedProjectId.value = projList.first().id
                }
                if (projList.isNotEmpty() && projList.none { it.status.equals("On Hold", ignoreCase = true) || it.status.equals("Onhold", ignoreCase = true) }) {
                    repository.insertProject(
                        ProjectEntity(
                            name = "M-Pesa Global Remittance Integration",
                            code = "GLOBAL-REMIT",
                            description = "Cross-border remittance with Western Union & MoneyGram API compliance",
                            targetRelease = "v1.5.0-HOLD",
                            status = "On Hold",
                            channel = "Consumer Platform (*334# & App)",
                            createdBy = "admin@mpesa.qa"
                        )
                    )
                }
            }
        }
        viewModelScope.launch {
            testRuns.collect { runList ->
                if (_selectedRunId.value == null && runList.isNotEmpty()) {
                    _selectedRunId.value = runList.first().id
                }
            }
        }
    }

    // Dashboard Metrics Flow
    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        testCases,
        executions,
        defects,
        selectedProjectId,
        selectedRunId
    ) { cases, execs, defs, projId, runId ->
        // Filter by selected project
        val filteredCases = if (projId != null) cases.filter { it.projectId == projId } else cases
        val filteredRunExecs = if (runId != null) {
            execs.filter { it.runId == runId }
        } else if (projId != null) {
            // Find execs associated with cases in this project
            val caseIds = filteredCases.map { it.id }.toSet()
            execs.filter { caseIds.contains(it.testCaseId) }
        } else {
            execs
        }
        val filteredDefects = if (projId != null) defs.filter { it.projectId == projId } else defs

        val caseMap = cases.associateBy { it.id }

        // Totals
        val totalCases = filteredCases.size
        val totalExecutions = filteredRunExecs.size
        val passed = filteredRunExecs.count { it.status == ExecutionStatus.PASSED }
        val failed = filteredRunExecs.count { it.status == ExecutionStatus.FAILED }
        val blocked = filteredRunExecs.count { it.status == ExecutionStatus.BLOCKED }
        val untested = filteredRunExecs.count { it.status == ExecutionStatus.UNTESTED }

        val evaluatedCount = passed + failed + blocked
        val overallPassRate = if (evaluatedCount > 0) (passed * 100) / evaluatedCount else 0

        val openDefects = filteredDefects.filter {
            it.status != DefectStatus.CLOSED && it.status != DefectStatus.RESOLVED
        }
        val openDefectsCount = openDefects.size
        val criticalDefectsCount = openDefects.count {
            it.severity == DefectSeverity.CRITICAL || it.severity == DefectSeverity.MAJOR
        }

        // Channel-by-Channel breakdown
        val channelMetricsMap = mutableMapOf<ChannelType, ChannelMetric>()
        for (channel in ChannelType.entries) {
            val casesInChannel = filteredCases.filter { it.channel == channel }
            val execsInChannel = filteredRunExecs.filter { e ->
                val tc = caseMap[e.testCaseId]
                e.executedChannel == channel || (tc != null && tc.channel == channel)
            }
            val chPassed = execsInChannel.count { it.status == ExecutionStatus.PASSED }
            val chFailed = execsInChannel.count { it.status == ExecutionStatus.FAILED }
            val chBlocked = execsInChannel.count { it.status == ExecutionStatus.BLOCKED }
            val chUntested = execsInChannel.count { it.status == ExecutionStatus.UNTESTED }

            val chEvaluated = chPassed + chFailed + chBlocked
            val chPassRate = if (chEvaluated > 0) (chPassed * 100) / chEvaluated else 0

            val chOpenBugs = openDefects.filter { it.channel == channel }
            val chCriticalBugs = chOpenBugs.count {
                it.severity == DefectSeverity.CRITICAL || it.severity == DefectSeverity.MAJOR
            }

            channelMetricsMap[channel] = ChannelMetric(
                channel = channel,
                totalTests = casesInChannel.size,
                totalExecutions = execsInChannel.size,
                passed = chPassed,
                failed = chFailed,
                blocked = chBlocked,
                untested = chUntested,
                passRatePercentage = chPassRate,
                openDefectsCount = chOpenBugs.size,
                criticalDefectsCount = chCriticalBugs
            )
        }

        // Platform Metrics: Consumer vs Merchant
        fun calculatePlatformMetric(platform: PlatformType): PlatformMetric {
            val casesInPlatform = filteredCases.filter { it.platform == platform }
            val execsInPlatform = filteredRunExecs.filter { e ->
                val tc = caseMap[e.testCaseId]
                tc?.platform == platform || e.executedChannel.platform == platform
            }
            val pPassed = execsInPlatform.count { it.status == ExecutionStatus.PASSED }
            val pFailed = execsInPlatform.count { it.status == ExecutionStatus.FAILED }
            val pBlocked = execsInPlatform.count { it.status == ExecutionStatus.BLOCKED }
            val pEvaluated = pPassed + pFailed + pBlocked
            val pPassRate = if (pEvaluated > 0) (pPassed * 100) / pEvaluated else 0
            val pOpenDefects = openDefects.count { it.platform == platform }

            return PlatformMetric(
                platform = platform,
                totalTests = casesInPlatform.size,
                totalExecutions = execsInPlatform.size,
                passed = pPassed,
                failed = pFailed,
                blocked = pBlocked,
                passRatePercentage = pPassRate,
                openDefectsCount = pOpenDefects
            )
        }

        val consumerPlatform = calculatePlatformMetric(PlatformType.CONSUMER)
        val merchantPlatform = calculatePlatformMetric(PlatformType.MERCHANT)

        // Readiness Verdict
        val readiness = when {
            criticalDefectsCount > 0 -> ReadinessStatus.BLOCKED_CRITICAL_FAILURES
            overallPassRate < 80 && evaluatedCount >= 3 -> ReadinessStatus.AT_RISK_DEFECTS_PENDING
            untested > 0 && evaluatedCount < totalCases -> ReadinessStatus.INSUFFICIENT_EXECUTION
            overallPassRate >= 90 && openDefectsCount == 0 -> ReadinessStatus.APPROVED_FOR_RELEASE
            else -> ReadinessStatus.AT_RISK_DEFECTS_PENDING
        }

        DashboardSummary(
            totalCases = totalCases,
            totalExecutions = totalExecutions,
            passed = passed,
            failed = failed,
            blocked = blocked,
            untested = untested,
            overallPassRate = overallPassRate,
            openDefectsCount = openDefectsCount,
            criticalDefectsCount = criticalDefectsCount,
            readiness = readiness,
            consumerPlatform = consumerPlatform,
            merchantPlatform = merchantPlatform,
            channelMetrics = channelMetricsMap
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DashboardSummary(
            totalCases = 0,
            totalExecutions = 0,
            passed = 0,
            failed = 0,
            blocked = 0,
            untested = 0,
            overallPassRate = 0,
            openDefectsCount = 0,
            criticalDefectsCount = 0,
            readiness = ReadinessStatus.INSUFFICIENT_EXECUTION,
            consumerPlatform = PlatformMetric(PlatformType.CONSUMER, 0, 0, 0, 0, 0, 0, 0),
            merchantPlatform = PlatformMetric(PlatformType.MERCHANT, 0, 0, 0, 0, 0, 0, 0),
            channelMetrics = emptyMap()
        )
    )

    // Authentication & User Management
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            val cleanEmail = email.trim()
            val existing = repository.getUserByEmail(cleanEmail)
            if (existing != null) {
                if (existing.password.isBlank() || existing.password == password.trim()) {
                    _activeUser.value = existing
                    _isAuthenticated.value = true
                    _authError.value = null
                } else {
                    _authError.value = "Incorrect password. Default password is '123456'"
                }
            } else {
                val all = users.value
                val matched = all.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
                if (matched != null) {
                    _activeUser.value = matched
                    _isAuthenticated.value = true
                    _authError.value = null
                } else {
                    _authError.value = "User not found with email '$cleanEmail'. Please sign up first."
                }
            }
        }
    }

    fun signup(name: String, email: String, password: String, role: UserRole, department: String) {
        viewModelScope.launch {
            _authError.value = null
            if (name.isBlank() || email.isBlank() || password.isBlank()) {
                _authError.value = "Please fill in all required fields."
                return@launch
            }
            val cleanEmail = email.trim()
            val existing = repository.getUserByEmail(cleanEmail)
            if (existing != null) {
                _authError.value = "An account with email '$cleanEmail' already exists. Please log in."
                return@launch
            }
            val newUser = QaUserEntity(
                name = name.trim(),
                email = cleanEmail,
                password = password.trim(),
                role = role,
                department = department.trim().ifBlank { "M-Pesa QA Channels" }
            )
            val id = repository.insertUser(newUser)
            _activeUser.value = newUser.copy(id = id)
            _isAuthenticated.value = true
            _authError.value = null
        }
    }

    fun logout() {
        _isAuthenticated.value = false
        _activeUser.value = null
        _authError.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun setActiveUser(user: QaUserEntity) {
        _activeUser.value = user
    }

    fun registerUser(name: String, email: String, role: UserRole, department: String) {
        signup(name, email, "123456", role, department)
    }

    // Permission Requests Tracking
    private val _permissionRequests = MutableStateFlow<Set<Long>>(emptySet())
    val permissionRequests = _permissionRequests.asStateFlow()

    fun requestPermission(projectId: Long) {
        _permissionRequests.value = _permissionRequests.value + projectId
    }

    fun hasAccessToProject(project: ProjectEntity): Boolean {
        val userEmail = _activeUser.value?.email ?: return false
        if (project.createdBy.isBlank() || project.createdBy.equals(userEmail, ignoreCase = true)) {
            return true
        }
        val userCases = testCases.value.filter { it.projectId == project.id && it.createdBy.equals(userEmail, ignoreCase = true) }
        return userCases.isNotEmpty()
    }

    // AI & Document Test Case Generator for a specified Project Name
    fun generateNewTestCases(
        projectName: String,
        description: String,
        attachedFileName: String?,
        targetPlatform: PlatformType,
        onComplete: (projectId: Long, count: Int) -> Unit
    ) {
        viewModelScope.launch {
            val creatorEmail = _activeUser.value?.email ?: "user@mpesa.qa"
            val creatorName = _activeUser.value?.name ?: "QA Engineer"

            // 1. Find or create the Project under the provided Project Name
            val existingProj = projects.value.firstOrNull { it.name.equals(projectName.trim(), ignoreCase = true) }
            val targetProjId: Long
            val projCode: String
            if (existingProj != null) {
                targetProjId = existingProj.id
                projCode = existingProj.code
            } else {
                val cleanCode = projectName.trim()
                    .filter { it.isLetterOrDigit() }
                    .take(6)
                    .uppercase()
                    .ifBlank { "PROJ-${System.currentTimeMillis() % 1000}" }
                val newProj = ProjectEntity(
                    name = projectName.trim(),
                    code = cleanCode,
                    description = description.ifBlank { "Project requirements and test cases generated for $projectName" },
                    targetRelease = "v1.0.0",
                    status = "Active",
                    channel = targetPlatform.displayName,
                    createdBy = creatorEmail
                )
                targetProjId = repository.insertProject(newProj)
                projCode = cleanCode
            }

            // 2. Find or create Suite
            val existingSuites = suites.value.filter { it.projectId == targetProjId }
            val targetSuiteId = existingSuites.firstOrNull()?.id ?: repository.insertSuite(
                TestSuiteEntity(
                    projectId = targetProjId,
                    name = "Core Functional & Integration Suite",
                    description = "Automated test suite generated for $projectName",
                    targetPlatform = targetPlatform
                )
            )

            // 3. Generate test cases with ChatGPT AI strictly considering the user provided data
            val generated = chatGPTService.generateTestCasesWithChatGPT(
                projectName = projectName,
                description = description,
                attachmentLabel = attachedFileName,
                targetPlatform = targetPlatform,
                targetProjId = targetProjId,
                targetSuiteId = targetSuiteId,
                creatorEmail = creatorEmail
            )

            // Insert generated test cases
            for (tc in generated) {
                repository.insertTestCase(tc)
            }

            _selectedProjectId.value = targetProjId
            _exportNotice.value = "Generated ${generated.size} in-scope test cases for project '$projectName'!"
            onComplete(targetProjId, generated.size)
        }
    }

    // AI & Document Test Case Generator (Legacy overload)
    fun generateTestCasesFromDocument(
        documentTitle: String,
        documentText: String,
        targetPlatform: PlatformType
    ) {
        val currentProj = projects.value.firstOrNull { it.id == _selectedProjectId.value }
        val projName = currentProj?.name ?: "M-Pesa Generated Project"
        generateNewTestCases(
            projectName = projName,
            description = documentText,
            attachedFileName = documentTitle,
            targetPlatform = targetPlatform,
            onComplete = { _, _ -> }
        )
    }

    // Project & Filter Controls
    fun selectProject(projectId: Long?) {
        _selectedProjectId.value = projectId
    }

    fun selectRun(runId: Long?) {
        _selectedRunId.value = runId
    }

    fun setChannelFilter(channel: String) {
        _channelFilter.value = channel
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearNotice() {
        _exportNotice.value = null
    }

    // Projects CRUD
    fun createProject(name: String, code: String, description: String, targetRelease: String) {
        viewModelScope.launch {
            val id = repository.insertProject(
                ProjectEntity(
                    name = name,
                    code = code,
                    description = description,
                    targetRelease = targetRelease
                )
            )
            _selectedProjectId.value = id
        }
    }

    // Test Suites
    fun createSuite(projectId: Long, name: String, description: String, targetPlatform: PlatformType) {
        viewModelScope.launch {
            repository.insertSuite(
                TestSuiteEntity(
                    projectId = projectId,
                    name = name,
                    description = description,
                    targetPlatform = targetPlatform
                )
            )
        }
    }

    // Test Cases CRUD
    fun createTestCase(
        customId: String,
        projectId: Long,
        suiteId: Long,
        title: String,
        description: String,
        preconditions: String,
        platform: PlatformType,
        channel: ChannelType,
        priority: Priority,
        testType: TestType,
        steps: List<TestStep>,
        accountType: String = "Main Account",
        purchaseType: String = "Self",
        status: ExecutionStatus = ExecutionStatus.UNTESTED,
        remark: String = ""
    ) {
        viewModelScope.launch {
            val creator = _activeUser.value?.name ?: "QA Engineer"
            repository.insertTestCase(
                TestCaseEntity(
                    customId = customId,
                    projectId = projectId,
                    suiteId = suiteId,
                    title = title,
                    description = description,
                    preconditions = preconditions,
                    platform = platform,
                    channel = channel,
                    priority = priority,
                    testType = testType,
                    steps = steps,
                    accountType = accountType,
                    purchaseType = purchaseType,
                    status = status,
                    remark = remark,
                    createdBy = creator
                )
            )
        }
    }

    fun updateTestCaseStatusAndRemark(
        testCase: TestCaseEntity,
        newStatus: ExecutionStatus,
        newRemark: String
    ) {
        viewModelScope.launch {
            repository.updateTestCase(
                testCase.copy(
                    status = newStatus,
                    remark = newRemark,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun updateTestCaseChannelStatus(
        testCase: TestCaseEntity,
        channelColumn: String,
        newStatus: ExecutionStatus
    ) {
        val updated = if (channelColumn.equals("USSD", ignoreCase = true)) {
            val overall = if (newStatus == ExecutionStatus.FAILED || testCase.appStatus == ExecutionStatus.FAILED) ExecutionStatus.FAILED
            else if (newStatus == ExecutionStatus.PASSED || testCase.appStatus == ExecutionStatus.PASSED) ExecutionStatus.PASSED
            else newStatus
            testCase.copy(
                ussdStatus = newStatus,
                status = overall,
                updatedAt = System.currentTimeMillis()
            )
        } else {
            val overall = if (newStatus == ExecutionStatus.FAILED || testCase.ussdStatus == ExecutionStatus.FAILED) ExecutionStatus.FAILED
            else if (newStatus == ExecutionStatus.PASSED || testCase.ussdStatus == ExecutionStatus.PASSED) ExecutionStatus.PASSED
            else newStatus
            testCase.copy(
                appStatus = newStatus,
                status = overall,
                updatedAt = System.currentTimeMillis()
            )
        }
        viewModelScope.launch {
            repository.updateTestCase(updated)
        }
    }

    fun updateTestCaseStatus(testCase: TestCaseEntity, newStatus: ExecutionStatus) {
        viewModelScope.launch {
            repository.updateTestCase(
                testCase.copy(
                    status = newStatus,
                    appStatus = newStatus,
                    ussdStatus = newStatus,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleTestCaseActiveStatus(testCase: TestCaseEntity) {
        val updated = testCase.copy(
            isActive = !testCase.isActive,
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.updateTestCase(updated)
        }
    }

    fun updateTestCase(testCase: TestCaseEntity) {
        viewModelScope.launch {
            repository.updateTestCase(testCase.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteTestCase(testCase: TestCaseEntity) {
        viewModelScope.launch {
            repository.deleteTestCase(testCase)
        }
    }

    // Test Runs
    fun createTestRun(name: String, environment: String, targetChannel: String) {
        viewModelScope.launch {
            val projId = _selectedProjectId.value ?: projects.value.firstOrNull()?.id ?: 1L
            val creator = _activeUser.value?.name ?: "QA Lead"
            val runId = repository.createTestRunCycle(
                projectId = projId,
                runName = name,
                environment = environment,
                targetChannel = targetChannel,
                createdBy = creator
            )
            _selectedRunId.value = runId
        }
    }

    fun recordExecution(
        execution: TestExecutionEntity,
        newStatus: ExecutionStatus,
        actualResult: String,
        durationSeconds: Int = 30
    ) {
        viewModelScope.launch {
            val tester = _activeUser.value?.name ?: "Tester"
            val updated = execution.copy(
                status = newStatus,
                actualResult = actualResult,
                executedBy = tester,
                durationSeconds = durationSeconds,
                executedAt = System.currentTimeMillis()
            )
            repository.updateExecution(updated)
        }
    }

    // Defects CRUD & Lifecycle
    fun createDefect(
        customId: String,
        projectId: Long,
        testCaseId: Long?,
        testRunId: Long?,
        title: String,
        description: String,
        platform: PlatformType,
        channel: ChannelType,
        severity: DefectSeverity,
        stepsToReproduce: String,
        expectedResult: String,
        actualResult: String,
        assignee: String
    ) {
        viewModelScope.launch {
            val reporter = _activeUser.value?.name ?: "QA Tester"
            val defect = DefectEntity(
                customId = customId,
                projectId = projectId,
                testCaseId = testCaseId,
                testRunId = testRunId,
                title = title,
                description = description,
                platform = platform,
                channel = channel,
                severity = severity,
                status = DefectStatus.NEW,
                stepsToReproduce = stepsToReproduce,
                expectedResult = expectedResult,
                actualResult = actualResult,
                assignee = assignee,
                reportedBy = reporter
            )
            repository.insertDefect(defect)

            // If linked to an execution, annotate linkedDefectIds
            if (testRunId != null && testCaseId != null) {
                val currentExecs = executions.value
                val match = currentExecs.firstOrNull { it.runId == testRunId && it.testCaseId == testCaseId }
                if (match != null) {
                    val newLinks = if (match.linkedDefectIds.isBlank()) customId else "${match.linkedDefectIds}, $customId"
                    repository.updateExecution(match.copy(linkedDefectIds = newLinks, status = ExecutionStatus.FAILED))
                }
            }
        }
    }

    fun updateDefectStatus(defect: DefectEntity, newStatus: DefectStatus, resolutionNotes: String = "") {
        viewModelScope.launch {
            val updated = defect.copy(
                status = newStatus,
                resolutionNotes = if (resolutionNotes.isNotBlank()) resolutionNotes else defect.resolutionNotes,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateDefect(updated)
        }
    }

    fun deleteDefect(defect: DefectEntity) {
        viewModelScope.launch {
            repository.deleteDefect(defect)
        }
    }

    // Exports
    fun exportTestCasesCsv(): String {
        val projId = _selectedProjectId.value
        val cases = if (projId != null) testCases.value.filter { it.projectId == projId } else testCases.value
        val csv = repository.exportTestCasesCsv(cases)
        _exportNotice.value = "Exported ${cases.size} test cases to CSV format"
        return csv
    }

    fun exportExecutionsCsv(): String {
        val runId = _selectedRunId.value
        val execs = if (runId != null) executions.value.filter { it.runId == runId } else executions.value
        val caseMap = testCases.value.associateBy { it.id }
        val runMap = testRuns.value.associateBy { it.id }
        val csv = repository.exportExecutionsCsv(execs, caseMap, runMap)
        _exportNotice.value = "Exported ${execs.size} test execution results to CSV format"
        return csv
    }

    fun exportDefectsCsv(): String {
        val projId = _selectedProjectId.value
        val defs = if (projId != null) defects.value.filter { it.projectId == projId } else defects.value
        val csv = repository.exportDefectsCsv(defs)
        _exportNotice.value = "Exported ${defs.size} defect logs to CSV format"
        return csv
    }

    fun exportFullJson(): String {
        val proj = projects.value.firstOrNull { it.id == _selectedProjectId.value }
        val json = repository.exportFullProjectJson(
            project = proj,
            suites = suites.value,
            cases = testCases.value,
            runs = testRuns.value,
            executions = executions.value,
            defects = defects.value
        )
        _exportNotice.value = "Exported complete project test database to JSON format"
        return json
    }

    fun generateExecutiveSignOffReport(): String {
        val summary = dashboardSummary.value
        val proj = projects.value.firstOrNull { it.id == _selectedProjectId.value }
        val run = testRuns.value.firstOrNull { it.id == _selectedRunId.value }
        val user = _activeUser.value

        val sb = StringBuilder()
        sb.append("# M-PESA QUALITY ASSURANCE - RELEASE SIGN-OFF REPORT\n")
        sb.append("========================================================\n")
        sb.append("Project: ${proj?.name ?: "M-Pesa Core"} (${proj?.code ?: "MPESA"})\n")
        sb.append("Target Release: ${proj?.targetRelease ?: "v4.14.0"}\n")
        sb.append("Test Run Cycle: ${run?.name ?: "All Executions"} [Env: ${run?.environment ?: "SIT/Pre-Prod"}]\n")
        sb.append("Auditor / Signer: ${user?.name ?: "Faith Muthoni"} (${user?.role?.label ?: "QA Lead"})\n")
        sb.append("Timestamp: ${java.util.Date()}\n\n")

        sb.append("## EXECUTIVE SUMMARY & VERDICT\n")
        sb.append("--------------------------------------------------------\n")
        sb.append("Final QA Verdict: [ ${summary.readiness.label.uppercase()} ]\n")
        sb.append("Overall Pass Rate: ${summary.overallPassRate}%\n")
        sb.append("Total Executions: ${summary.totalExecutions} | Passed: ${summary.passed} | Failed: ${summary.failed} | Blocked: ${summary.blocked}\n")
        sb.append("Open Defects: ${summary.openDefectsCount} (Critical/Major: ${summary.criticalDefectsCount})\n\n")

        sb.append("## CHANNEL PERFORMANCE BREAKDOWN\n")
        sb.append("--------------------------------------------------------\n")
        sb.append("1. CONSUMER PLATFORM (Overall Pass: ${summary.consumerPlatform.passRatePercentage}%)\n")
        val cUssd = summary.channelMetrics[ChannelType.CONSUMER_USSD]
        val cApp = summary.channelMetrics[ChannelType.CONSUMER_APP]
        sb.append("   * Consumer USSD (*334#): ${cUssd?.passRatePercentage ?: 0}% Pass (Passed: ${cUssd?.passed ?: 0}, Failed: ${cUssd?.failed ?: 0}, Blocked: ${cUssd?.blocked ?: 0}, Bugs: ${cUssd?.openDefectsCount ?: 0})\n")
        sb.append("   * Consumer Mobile App:   ${cApp?.passRatePercentage ?: 0}% Pass (Passed: ${cApp?.passed ?: 0}, Failed: ${cApp?.failed ?: 0}, Blocked: ${cApp?.blocked ?: 0}, Bugs: ${cApp?.openDefectsCount ?: 0})\n\n")

        sb.append("2. MERCHANT PLATFORM (Overall Pass: ${summary.merchantPlatform.passRatePercentage}%)\n")
        val mUssd = summary.channelMetrics[ChannelType.MERCHANT_USSD]
        val mApp = summary.channelMetrics[ChannelType.MERCHANT_APP]
        sb.append("   * Merchant USSD (*234#): ${mUssd?.passRatePercentage ?: 0}% Pass (Passed: ${mUssd?.passed ?: 0}, Failed: ${mUssd?.failed ?: 0}, Blocked: ${mUssd?.blocked ?: 0}, Bugs: ${mUssd?.openDefectsCount ?: 0})\n")
        sb.append("   * Merchant Business App: ${mApp?.passRatePercentage ?: 0}% Pass (Passed: ${mApp?.passed ?: 0}, Failed: ${mApp?.failed ?: 0}, Blocked: ${mApp?.blocked ?: 0}, Bugs: ${mApp?.openDefectsCount ?: 0})\n\n")

        sb.append("## RELEASE READINESS RECOMMENDATION\n")
        sb.append("--------------------------------------------------------\n")
        if (summary.readiness.isApproved) {
            sb.append(">> APPROVED: All mandatory compliance benchmarks met across USSD & App channels. Zero blocking defects.\n")
        } else {
            sb.append(">> ACTION REQUIRED: Release gated. Triage open Critical/Major defects on failing channels prior to production deployment.\n")
        }
        return sb.toString()
    }

    fun shareReport(context: Context, reportText: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, reportText)
            putExtra(Intent.EXTRA_TITLE, "TestTrack QA Sign-Off Report")
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share QA Sign-Off Report")
        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(shareIntent)
    }
}
