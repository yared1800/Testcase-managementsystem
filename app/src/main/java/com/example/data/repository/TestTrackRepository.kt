package com.example.data.repository

import com.example.data.local.TestTrackDao
import com.example.data.model.ChannelType
import com.example.data.model.DefectEntity
import com.example.data.model.DefectSeverity
import com.example.data.model.DefectStatus
import com.example.data.model.ExecutionStatus
import com.example.data.model.PlatformType
import com.example.data.model.ProjectEntity
import com.example.data.model.QaUserEntity
import com.example.data.model.TestCaseEntity
import com.example.data.model.TestExecutionEntity
import com.example.data.model.TestRunEntity
import com.example.data.model.TestSuiteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TestTrackRepository(private val dao: TestTrackDao) {

    val allProjects: Flow<List<ProjectEntity>> = dao.getAllProjects()
    val allSuites: Flow<List<TestSuiteEntity>> = dao.getAllSuites()
    val allTestCases: Flow<List<TestCaseEntity>> = dao.getAllTestCases()
    val allTestRuns: Flow<List<TestRunEntity>> = dao.getAllTestRuns()
    val allExecutions: Flow<List<TestExecutionEntity>> = dao.getAllExecutions()
    val allDefects: Flow<List<DefectEntity>> = dao.getAllDefects()
    val allUsers: Flow<List<QaUserEntity>> = dao.getAllUsers()

    fun getTestCasesForProject(projectId: Long): Flow<List<TestCaseEntity>> =
        dao.getTestCasesForProject(projectId)

    fun getSuitesForProject(projectId: Long): Flow<List<TestSuiteEntity>> =
        dao.getSuitesForProject(projectId)

    fun getExecutionsForRun(runId: Long): Flow<List<TestExecutionEntity>> =
        dao.getExecutionsForRun(runId)

    fun getDefectsForProject(projectId: Long): Flow<List<DefectEntity>> =
        dao.getDefectsForProject(projectId)

    suspend fun insertUser(user: QaUserEntity) = dao.insertUser(user)
    suspend fun getUserByEmail(email: String) = dao.getUserByEmail(email)
    suspend fun insertProject(project: ProjectEntity) = dao.insertProject(project)
    suspend fun updateProject(project: ProjectEntity) = dao.updateProject(project)
    suspend fun deleteProject(project: ProjectEntity) = dao.deleteProject(project)

    suspend fun insertSuite(suite: TestSuiteEntity) = dao.insertSuite(suite)
    suspend fun deleteSuite(suite: TestSuiteEntity) = dao.deleteSuite(suite)

    suspend fun insertTestCase(testCase: TestCaseEntity) = dao.insertTestCase(testCase)
    suspend fun updateTestCase(testCase: TestCaseEntity) = dao.updateTestCase(testCase)
    suspend fun deleteTestCase(testCase: TestCaseEntity) = dao.deleteTestCase(testCase)

    suspend fun insertTestRun(run: TestRunEntity) = dao.insertTestRun(run)
    suspend fun updateTestRun(run: TestRunEntity) = dao.updateTestRun(run)
    suspend fun deleteTestRun(run: TestRunEntity) {
        dao.deleteExecutionsForRun(run.id)
        dao.deleteTestRun(run)
    }

    suspend fun insertExecution(execution: TestExecutionEntity) = dao.insertExecution(execution)
    suspend fun updateExecution(execution: TestExecutionEntity) = dao.updateExecution(execution)

    suspend fun insertDefect(defect: DefectEntity) = dao.insertDefect(defect)
    suspend fun updateDefect(defect: DefectEntity) = dao.updateDefect(defect)
    suspend fun deleteDefect(defect: DefectEntity) = dao.deleteDefect(defect)

    suspend fun createTestRunCycle(
        projectId: Long,
        runName: String,
        environment: String,
        targetChannel: String,
        createdBy: String
    ): Long {
        val runId = dao.insertTestRun(
            TestRunEntity(
                projectId = projectId,
                name = runName,
                environment = environment,
                targetChannel = targetChannel,
                status = "IN_PROGRESS",
                createdBy = createdBy
            )
        )

        val projectCases = dao.getTestCasesForProject(projectId).first()
        val filteredCases = if (targetChannel == "ALL") {
            projectCases
        } else {
            projectCases.filter { it.channel.name == targetChannel }
        }

        val executions = filteredCases.map { tc ->
            TestExecutionEntity(
                runId = runId,
                testCaseId = tc.id,
                status = ExecutionStatus.UNTESTED,
                actualResult = "",
                executedChannel = tc.channel,
                executedBy = "",
                durationSeconds = 0,
                executedAt = null
            )
        }
        dao.insertExecutions(executions)
        return runId
    }

    // Export helpers
    fun exportTestCasesCsv(cases: List<TestCaseEntity>): String {
        val sb = StringBuilder()
        sb.append("ID,Custom ID,Title,Platform,Channel,Priority,Type,Preconditions,Steps Count,Created By\n")
        for (c in cases) {
            val titleClean = c.title.replace("\"", "\"\"")
            val preClean = c.preconditions.replace("\"", "\"\"").replace("\n", " ")
            sb.append("\"${c.id}\",\"${c.customId}\",\"$titleClean\",\"${c.platform}\",\"${c.channel.displayName}\",\"${c.priority}\",\"${c.testType}\",\"$preClean\",${c.steps.size},\"${c.createdBy}\"\n")
        }
        return sb.toString()
    }

    fun exportExecutionsCsv(
        executions: List<TestExecutionEntity>,
        cases: Map<Long, TestCaseEntity>,
        runs: Map<Long, TestRunEntity>
    ): String {
        val sb = StringBuilder()
        sb.append("Execution ID,Run Name,Test ID,Test Title,Channel,Status,Actual Result,Executed By,Duration (s),Timestamp\n")
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        for (e in executions) {
            val tc = cases[e.testCaseId]
            val run = runs[e.runId]
            val dateStr = e.executedAt?.let { sdf.format(Date(it)) } ?: "N/A"
            val actual = e.actualResult.replace("\"", "\"\"").replace("\n", " ")
            val title = (tc?.title ?: "Unknown").replace("\"", "\"\"")
            val runName = (run?.name ?: "Run #${e.runId}").replace("\"", "\"\"")
            val tcId = (tc?.customId ?: "TC-${e.testCaseId}").replace("\"", "\"\"")
            sb.append("\"${e.id}\",\"$runName\",\"$tcId\",\"$title\",\"${e.executedChannel.displayName}\",\"${e.status}\",\"$actual\",\"${e.executedBy}\",${e.durationSeconds},\"$dateStr\"\n")
        }
        return sb.toString()
    }

    fun exportDefectsCsv(defects: List<DefectEntity>): String {
        val sb = StringBuilder()
        sb.append("Defect ID,Title,Platform,Channel,Severity,Status,Assignee,Reported By,Expected,Actual\n")
        for (d in defects) {
            val title = d.title.replace("\"", "\"\"")
            val exp = d.expectedResult.replace("\"", "\"\"").replace("\n", " ")
            val act = d.actualResult.replace("\"", "\"\"").replace("\n", " ")
            sb.append("\"${d.customId}\",\"$title\",\"${d.platform}\",\"${d.channel.displayName}\",\"${d.severity.label}\",\"${d.status.label}\",\"${d.assignee}\",\"${d.reportedBy}\",\"$exp\",\"$act\"\n")
        }
        return sb.toString()
    }

    fun exportFullProjectJson(
        project: ProjectEntity?,
        suites: List<TestSuiteEntity>,
        cases: List<TestCaseEntity>,
        runs: List<TestRunEntity>,
        executions: List<TestExecutionEntity>,
        defects: List<DefectEntity>
    ): String {
        val root = JSONObject()
        root.put("appName", "TestTrack")
        root.put("exportedAt", System.currentTimeMillis())

        if (project != null) {
            val projObj = JSONObject()
            projObj.put("id", project.id)
            projObj.put("name", project.name)
            projObj.put("code", project.code)
            projObj.put("targetRelease", project.targetRelease)
            root.put("project", projObj)
        }

        val suitesArr = JSONArray()
        for (s in suites) {
            val o = JSONObject()
            o.put("id", s.id)
            o.put("name", s.name)
            o.put("targetPlatform", s.targetPlatform.name)
            suitesArr.put(o)
        }
        root.put("suites", suitesArr)

        val casesArr = JSONArray()
        for (c in cases) {
            val o = JSONObject()
            o.put("id", c.id)
            o.put("customId", c.customId)
            o.put("title", c.title)
            o.put("platform", c.platform.name)
            o.put("channel", c.channel.name)
            o.put("priority", c.priority.name)
            casesArr.put(o)
        }
        root.put("testCases", casesArr)

        val defectsArr = JSONArray()
        for (d in defects) {
            val o = JSONObject()
            o.put("id", d.id)
            o.put("customId", d.customId)
            o.put("title", d.title)
            o.put("severity", d.severity.name)
            o.put("status", d.status.name)
            o.put("channel", d.channel.name)
            defectsArr.put(o)
        }
        root.put("defects", defectsArr)

        return root.toString(2)
    }
}
