package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DefectEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.QaUserEntity
import com.example.data.model.TestCaseEntity
import com.example.data.model.TestExecutionEntity
import com.example.data.model.TestRunEntity
import com.example.data.model.TestSuiteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TestTrackDao {

    // Users
    @Query("SELECT * FROM qa_users ORDER BY id ASC")
    fun getAllUsers(): Flow<List<QaUserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: QaUserEntity): Long

    @Query("SELECT * FROM qa_users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): QaUserEntity?

    @Query("SELECT COUNT(*) FROM qa_users")
    suspend fun getUserCount(): Int

    // Projects
    @Query("SELECT * FROM projects ORDER BY id DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun getProjectCount(): Int

    // Test Suites
    @Query("SELECT * FROM test_suites WHERE projectId = :projectId ORDER BY id ASC")
    fun getSuitesForProject(projectId: Long): Flow<List<TestSuiteEntity>>

    @Query("SELECT * FROM test_suites ORDER BY id ASC")
    fun getAllSuites(): Flow<List<TestSuiteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuite(suite: TestSuiteEntity): Long

    @Delete
    suspend fun deleteSuite(suite: TestSuiteEntity)

    // Test Cases
    @Query("SELECT * FROM test_cases ORDER BY id DESC")
    fun getAllTestCases(): Flow<List<TestCaseEntity>>

    @Query("SELECT * FROM test_cases WHERE projectId = :projectId ORDER BY id DESC")
    fun getTestCasesForProject(projectId: Long): Flow<List<TestCaseEntity>>

    @Query("SELECT * FROM test_cases WHERE id = :id LIMIT 1")
    suspend fun getTestCaseById(id: Long): TestCaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestCase(testCase: TestCaseEntity): Long

    @Update
    suspend fun updateTestCase(testCase: TestCaseEntity)

    @Delete
    suspend fun deleteTestCase(testCase: TestCaseEntity)

    // Test Runs
    @Query("SELECT * FROM test_runs ORDER BY id DESC")
    fun getAllTestRuns(): Flow<List<TestRunEntity>>

    @Query("SELECT * FROM test_runs WHERE projectId = :projectId ORDER BY id DESC")
    fun getTestRunsForProject(projectId: Long): Flow<List<TestRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestRun(run: TestRunEntity): Long

    @Update
    suspend fun updateTestRun(run: TestRunEntity)

    @Delete
    suspend fun deleteTestRun(run: TestRunEntity)

    // Test Executions
    @Query("SELECT * FROM test_executions WHERE runId = :runId ORDER BY id ASC")
    fun getExecutionsForRun(runId: Long): Flow<List<TestExecutionEntity>>

    @Query("SELECT * FROM test_executions ORDER BY id DESC")
    fun getAllExecutions(): Flow<List<TestExecutionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExecution(execution: TestExecutionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExecutions(executions: List<TestExecutionEntity>)

    @Update
    suspend fun updateExecution(execution: TestExecutionEntity)

    @Query("DELETE FROM test_executions WHERE runId = :runId")
    suspend fun deleteExecutionsForRun(runId: Long)

    // Defects
    @Query("SELECT * FROM defects ORDER BY id DESC")
    fun getAllDefects(): Flow<List<DefectEntity>>

    @Query("SELECT * FROM defects WHERE projectId = :projectId ORDER BY id DESC")
    fun getDefectsForProject(projectId: Long): Flow<List<DefectEntity>>

    @Query("SELECT * FROM defects WHERE id = :id LIMIT 1")
    suspend fun getDefectById(id: Long): DefectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDefect(defect: DefectEntity): Long

    @Update
    suspend fun updateDefect(defect: DefectEntity)

    @Delete
    suspend fun deleteDefect(defect: DefectEntity)
}
