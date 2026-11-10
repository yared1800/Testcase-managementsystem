package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        QaUserEntity::class,
        ProjectEntity::class,
        TestSuiteEntity::class,
        TestCaseEntity::class,
        TestRunEntity::class,
        TestExecutionEntity::class,
        DefectEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TestTrackDatabase : RoomDatabase() {

    abstract fun testTrackDao(): TestTrackDao

    companion object {
        @Volatile
        private var INSTANCE: TestTrackDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): TestTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TestTrackDatabase::class.java,
                    "testtrack_database"
                )
                    .addCallback(TestTrackDatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class TestTrackDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialMpesaData(database.testTrackDao())
                }
            }
        }
    }
}

suspend fun populateInitialMpesaData(dao: TestTrackDao) {
    // 1. Initial Projects (Users will register their own accounts)
    val proj1Id = dao.insertProject(
        ProjectEntity(
            name = "M-Pesa Core Channels 2026",
            code = "MPESA-CHANNELS",
            description = "Dual-platform regression and functional testing across Consumer and Merchant USSD & App interfaces",
            targetRelease = "v4.14.0-PROD",
            status = "In Testing",
            channel = "Consumer & Merchant (USSD & App)",
            createdBy = "admin@mpesa.qa"
        )
    )
    val proj2Id = dao.insertProject(
        ProjectEntity(
            name = "Lipa Na M-Pesa Merchant Modernization",
            code = "LIPA-MERCHANT",
            description = "Merchant Paybill/Till management, instant refunds, settlement APIs, and Business App testing",
            targetRelease = "v2.8.0-RC1",
            status = "Active",
            channel = "Merchant Platform (USSD *234# & Business App)",
            createdBy = "merchant.lead@mpesa.qa"
        )
    )
    val proj3Id = dao.insertProject(
        ProjectEntity(
            name = "Airtime & Data Bundles Purchase",
            code = "BUNDLE-AIRTIME",
            description = "Airtime top-up, Tunukiwa internet bundles, and Bonga reward points redemption for Self and Gift",
            targetRelease = "v3.2.0-GA",
            status = "Completed",
            channel = "Consumer Platform (*334# & Consumer App)",
            createdBy = "bundles.qa@mpesa.qa"
        )
    )
    val proj4Id = dao.insertProject(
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

    // 3. Test Suites for proj1 & proj3
    val suiteBundleId = dao.insertSuite(
        TestSuiteEntity(
            projectId = proj3Id,
            name = "Bundle & Reward Point Purchases",
            description = "Main Account cash deduction vs Reward Account (Bonga) redemption for Self and Gift recipients",
            targetPlatform = PlatformType.CONSUMER
        )
    )
    val suiteAuthId = dao.insertSuite(
        TestSuiteEntity(
            projectId = proj1Id,
            name = "Authentication, PIN & Session Lifecycle",
            description = "Security, PIN validation, lockout thresholds, and session timeouts across USSD and Apps",
            targetPlatform = PlatformType.CONSUMER
        )
    )
    val suiteP2PId = dao.insertSuite(
        TestSuiteEntity(
            projectId = proj1Id,
            name = "P2P Transfers & Wallet Top-up",
            description = "Send money to registered and unregistered subscribers with balance verification",
            targetPlatform = PlatformType.CONSUMER
        )
    )
    val suiteMerchantTillId = dao.insertSuite(
        TestSuiteEntity(
            projectId = proj1Id,
            name = "Merchant Till Settlement & Reversals",
            description = "Cashier withdrawal, B2B float sweep, and instant transaction reversals",
            targetPlatform = PlatformType.MERCHANT
        )
    )
    val suiteUSSDTimeoutId = dao.insertSuite(
        TestSuiteEntity(
            projectId = proj1Id,
            name = "USSD Telecom Network Resilience",
            description = "High latency, dropped radio sessions, and multi-hop menu navigation over *334# and *234#",
            targetPlatform = PlatformType.CONSUMER
        )
    )

    // 4. Test Cases covering ALL 4 CHANNELS:
    // CHANNEL 1: CONSUMER_USSD
    val tc1 = dao.insertTestCase(
        TestCaseEntity(
            customId = "TC-C-USSD-01",
            projectId = proj1Id,
            suiteId = suiteAuthId,
            title = "Verify *334# session timeout when user pauses on PIN prompt",
            description = "Ensure telecom switch terminates session cleanly after 20 seconds of inactivity without charging SMS.",
            preconditions = "Subscriber phone connected to GSM 2G/3G/4G network with active SIM card.",
            platform = PlatformType.CONSUMER,
            channel = ChannelType.CONSUMER_USSD,
            priority = Priority.CRITICAL,
            testType = TestType.PERFORMANCE,
            steps = listOf(
                TestStep(1, "Dial *334# from mobile dialer", "USSD main menu loads within 3 seconds displaying Send Money, Lipa na M-Pesa"),
                TestStep(2, "Select Option 1 (Send Money) and enter valid recipient phone number", "Prompt for Transfer Amount is displayed"),
                TestStep(3, "Enter Amount KES 500 and proceed to PIN input prompt", "Prompt displays recipient name and asks for 4-digit PIN"),
                TestStep(4, "Wait 25 seconds without pressing any key", "USSD session gracefully times out with message: 'Your session has expired.'")
            ),
            createdBy = "Faith Muthoni"
        )
    )

    val tc2 = dao.insertTestCase(
        TestCaseEntity(
            customId = "TC-C-USSD-02",
            projectId = proj1Id,
            suiteId = suiteP2PId,
            title = "P2P Money Transfer with Hakikisha Name Confirmation on *334#",
            description = "Verify that subscriber sees Hakikisha pop-up with recipient full name and can cancel or proceed.",
            preconditions = "Consumer SIM balance >= KES 250 plus transaction tariff fee.",
            platform = PlatformType.CONSUMER,
            channel = ChannelType.CONSUMER_USSD,
            priority = Priority.HIGH,
            testType = TestType.FUNCTIONAL,
            steps = listOf(
                TestStep(1, "Dial *334# -> Option 1 Send Money", "Send Money sub-menu displays"),
                TestStep(2, "Enter recipient 0712345678 and Amount 200", "Hakikisha pop-up appears: 'Send KES 200 to JOHN DOE? 1 to Accept, 2 to Cancel'"),
                TestStep(3, "Reply with 1 and enter valid PIN", "Confirmation SMS arrives with unique M-Pesa receipt ID and updated balance")
            ),
            createdBy = "Faith Muthoni"
        )
    )

    // CHANNEL 2: CONSUMER_APP
    val tc3 = dao.insertTestCase(
        TestCaseEntity(
            customId = "TC-C-APP-01",
            projectId = proj1Id,
            suiteId = suiteAuthId,
            title = "Biometric Fingerprint & Face Unlock on M-Pesa Consumer App",
            description = "Verify seamless authentication using device biometrics and immediate wallet balance reveal.",
            preconditions = "Consumer app v4.14 installed, Biometrics enrolled in phone system settings.",
            platform = PlatformType.CONSUMER,
            channel = ChannelType.CONSUMER_APP,
            priority = Priority.HIGH,
            testType = TestType.SECURITY,
            steps = listOf(
                TestStep(1, "Launch M-Pesa Consumer App from cold start", "Splash screen displays followed by biometric prompt"),
                TestStep(2, "Present valid fingerprint on sensor", "User authenticated into Dashboard within 500ms"),
                TestStep(3, "Tap eye icon to unmask wallet balance", "Encrypted balance decrypted and formatted correctly (e.g. KES 14,850.00)")
            ),
            createdBy = "Brian Otieno"
        )
    )

    val tc4 = dao.insertTestCase(
        TestCaseEntity(
            customId = "TC-C-APP-02",
            projectId = proj1Id,
            suiteId = suiteP2PId,
            title = "Consumer App QR Code Scan for Paybill / Buy Goods payment",
            description = "Scan merchant static and dynamic QR codes and auto-populate Till number & store name.",
            preconditions = "Camera permission granted; active internet connection.",
            platform = PlatformType.CONSUMER,
            channel = ChannelType.CONSUMER_APP,
            priority = Priority.CRITICAL,
            testType = TestType.SMOKE,
            steps = listOf(
                TestStep(1, "Tap 'Scan QR' button on home screen", "Camera viewfinder opens smoothly at 60fps"),
                TestStep(2, "Point camera at merchant Till 542211 QR code", "Auto-detects instantly, populates Merchant Name: 'Nairobi Java House'"),
                TestStep(3, "Enter KES 850, confirm with PIN", "Payment receipt screen appears with animated checkmark and transaction code")
            ),
            createdBy = "Faith Muthoni"
        )
    )

    // CHANNEL 3: MERCHANT_USSD
    val tc5 = dao.insertTestCase(
        TestCaseEntity(
            customId = "TC-M-USSD-01",
            projectId = proj1Id,
            suiteId = suiteMerchantTillId,
            title = "Merchant Till Float Balance Inquiry via *234# Business Menu",
            description = "Verify authorized store manager can check real-time Till balance over USSD securely.",
            preconditions = "Store Owner MSISDN registered with Safaricom Merchant Services with Till 882001.",
            platform = PlatformType.MERCHANT,
            channel = ChannelType.MERCHANT_USSD,
            priority = Priority.CRITICAL,
            testType = TestType.FUNCTIONAL,
            steps = listOf(
                TestStep(1, "Dial *234# from registered merchant SIM", "Merchant menu opens showing 1. Merchant Services 2. Agent Services"),
                TestStep(2, "Select 1 (Merchant Services) -> 1 (Check Balance)", "Prompts for Operator ID and 4-digit Store PIN"),
                TestStep(3, "Input Operator ID '01' and PIN", "USSD flash response shows: 'Till 882001 Available Balance: KES 184,200.00'")
            ),
            createdBy = "Brian Otieno"
        )
    )

    val tc6 = dao.insertTestCase(
        TestCaseEntity(
            customId = "TC-M-USSD-02",
            projectId = proj1Id,
            suiteId = suiteMerchantTillId,
            title = "Initiate Instant Reversal of Wrong Payment via *234#",
            description = "Merchant triggers rollback of customer accidental overpayment within 2 hours window.",
            preconditions = "Transaction occurred within the past 120 minutes on Till 882001.",
            platform = PlatformType.MERCHANT,
            channel = ChannelType.MERCHANT_USSD,
            priority = Priority.HIGH,
            testType = TestType.REGRESSION,
            steps = listOf(
                TestStep(1, "Dial *234# -> Merchant Services -> Manage Transactions -> Reversals", "Prompt enters: 'Enter Transaction Reference'"),
                TestStep(2, "Enter Receipt code 'SDG7894523' and Store Admin PIN", "System displays customer name and amount KES 1,200 for confirmation"),
                TestStep(3, "Confirm Reversal", "Reversal processed, SMS alert sent to customer and merchant Till ledger updated")
            ),
            createdBy = "Faith Muthoni"
        )
    )

    // CHANNEL 4: MERCHANT_APP
    val tc7 = dao.insertTestCase(
        TestCaseEntity(
            customId = "TC-M-APP-01",
            projectId = proj1Id,
            suiteId = suiteMerchantTillId,
            title = "Export 30-Day Merchant Statement to PDF on M-Pesa for Business App",
            description = "Ensure multi-till owners can filter by date range and export digitally signed PDF statement.",
            preconditions = "Merchant admin logged into Business App with active data connection.",
            platform = PlatformType.MERCHANT,
            channel = ChannelType.MERCHANT_APP,
            priority = Priority.HIGH,
            testType = TestType.FUNCTIONAL,
            steps = listOf(
                TestStep(1, "Navigate to Statements tab in M-Pesa for Business App", "Displays transactions list and date filter selector"),
                TestStep(2, "Select Last 30 Days and tap 'Export PDF'", "Progress indicator shows 'Generating secure statement...'"),
                TestStep(3, "Verify generated PDF in system viewer", "Statement contains company header, Till number, VAT breakdown, and verified totals")
            ),
            createdBy = "Sarah Wanjiku"
        )
    )

    val tc8 = dao.insertTestCase(
        TestCaseEntity(
            customId = "TC-M-APP-02",
            projectId = proj1Id,
            suiteId = suiteMerchantTillId,
            title = "Cashier Sub-Account Creation & Role-Based Access Control",
            description = "Merchant Admin assigns restricted role to cashier (view transactions only, no money transfer).",
            preconditions = "Logged in as Till Owner / Super Admin.",
            platform = PlatformType.MERCHANT,
            channel = ChannelType.MERCHANT_APP,
            priority = Priority.CRITICAL,
            testType = TestType.SECURITY,
            steps = listOf(
                TestStep(1, "Open Settings -> Staff Management -> Add Staff", "Staff registration form opens"),
                TestStep(2, "Input Cashier Phone '0799887766' and select role 'Cashier (Receive Only)'", "Generates one-time activation OTP"),
                TestStep(3, "Login on cashier device", "Cashier sees only incoming payments; 'Withdraw Float' & 'Send Money' are disabled")
            ),
            createdBy = "Brian Otieno"
        )
    )

    // BUNDLE & AIRTIME TEST CASES (Demonstrating Account Type & Purchase Type)
    // 4b. Seed exact 17 Test Case Rows matching Image 1 under proj3Id (Airtime & Bundles)
    val selfBundles = listOf(
        "Daily 120MB + 120MB",
        "Daily 360MB + 360MB",
        "Daily 780MB + 780MB",
        "Daily 1.2GB + 1.2GB",
        "Daily 1.8GB + 1.8GB",
        "Daily 3.6GB + 3.6GB",
        "Daily 4.8GB + 4.8GB",
        "Purchase SMS"
    )
    var bundleCaseId = 1
    for (res in selfBundles) {
        val idStr = (bundleCaseId++).toString()
        dao.insertTestCase(
            TestCaseEntity(
                customId = idStr,
                projectId = proj3Id,
                suiteId = suiteBundleId,
                title = "Purchase $res for Self via main Account",
                description = "Verify subscriber purchases $res internet bundle using primary balance via M-Pesa App and USSD",
                preconditions = "Subscriber balance >= KES 500, active Safaricom line",
                platform = PlatformType.CONSUMER,
                channel = ChannelType.CONSUMER_APP,
                priority = Priority.HIGH,
                testType = TestType.FUNCTIONAL,
                accountType = "main Account",
                purchaseType = "Self",
                location = "Safaricom SIM 1",
                resource = res,
                ussdStatus = ExecutionStatus.NA,
                appStatus = ExecutionStatus.PASSED,
                status = ExecutionStatus.PASSED,
                remark = "Quota provisioned within 2s, confirmation SMS received",
                steps = listOf(
                    TestStep(1, "Open Consumer App / Dial *334# -> Bundles", "Bundles catalog displayed"),
                    TestStep(2, "Select $res for Self", "Checkout confirms main Account billing"),
                    TestStep(3, "Enter PIN & authorize", "Receipt generated with confirmation code")
                ),
                createdBy = "bundles.qa@mpesa.qa"
            )
        )
    }

    // Rows 9-17 from Image 1 (Gift purchases with fails on 3.6GB & 4.8GB)
    val giftBundles = listOf(
        Pair("Daily 120MB + 120MB", ExecutionStatus.PASSED),
        Pair("Daily 360MB + 360MB", ExecutionStatus.PASSED),
        Pair("Daily 780MB + 780MB", ExecutionStatus.PASSED),
        Pair("Daily 1.2GB + 1.2GB", ExecutionStatus.PASSED),
        Pair("Daily 1.8GB + 1.8GB", ExecutionStatus.PASSED),
        Pair("Daily 3.6GB + 3.6GB", ExecutionStatus.FAILED), // Fail in Image 1
        Pair("Daily 4.8GB + 4.8GB", ExecutionStatus.FAILED), // Fail in Image 1
        Pair("Part A Purchase SMS", ExecutionStatus.PASSED),
        Pair("Part B SMS", ExecutionStatus.PASSED)
    )
    for ((res, appSt) in giftBundles) {
        val idStr = (bundleCaseId++).toString()
        dao.insertTestCase(
            TestCaseEntity(
                customId = idStr,
                projectId = proj3Id,
                suiteId = suiteBundleId,
                title = "Gift $res to Other via main Account",
                description = "Verify user gifts $res data bundle to another subscriber from main Account",
                preconditions = "Active SIM 1, sufficient wallet balance for recipient gifting",
                platform = PlatformType.CONSUMER,
                channel = ChannelType.CONSUMER_APP,
                priority = Priority.HIGH,
                testType = TestType.FUNCTIONAL,
                accountType = "main Account",
                purchaseType = "Gift",
                location = "Safaricom SIM 1",
                resource = res,
                ussdStatus = ExecutionStatus.NA,
                appStatus = appSt,
                status = if (appSt == ExecutionStatus.FAILED) ExecutionStatus.FAILED else ExecutionStatus.PASSED,
                remark = if (appSt == ExecutionStatus.FAILED) "API timeout 504 received on gift bundle provisioning" else "Gift SMS delivered to both A & B parties",
                steps = listOf(
                    TestStep(1, "Select Gift to Other Number", "Recipient prompt displayed"),
                    TestStep(2, "Choose quota: $res", "Cost deducted from main Account"),
                    TestStep(3, "Authorize via PIN", if (appSt == ExecutionStatus.FAILED) "Timeout error" else "Success SMS")
                ),
                createdBy = "bundles.qa@mpesa.qa"
            )
        )
    }

    // 5. Initial Test Run for Project 1
    val runId = dao.insertTestRun(
        TestRunEntity(
            projectId = proj1Id,
            name = "M-Pesa Release 4.14 Sprint Test Cycle",
            environment = "SIT-Telecom-Stage-02",
            targetChannel = "ALL",
            status = "IN_PROGRESS",
            createdBy = "Brian Otieno"
        )
    )

    // 6. Test Executions for the run
    dao.insertExecutions(
        listOf(
            TestExecutionEntity(
                runId = runId,
                testCaseId = tc1,
                status = ExecutionStatus.FAILED,
                actualResult = "Session hangs for 38 seconds instead of 20 seconds; gateway drops connection without timeout message",
                executedChannel = ChannelType.CONSUMER_USSD,
                executedBy = "Faith Muthoni",
                durationSeconds = 45,
                executedAt = System.currentTimeMillis() - 3600000,
                linkedDefectIds = "BUG-MP-101"
            ),
            TestExecutionEntity(
                runId = runId,
                testCaseId = tc2,
                status = ExecutionStatus.PASSED,
                actualResult = "Hakikisha prompt displayed correct recipient and SMS delivered in 1.4s",
                executedChannel = ChannelType.CONSUMER_USSD,
                executedBy = "Faith Muthoni",
                durationSeconds = 28,
                executedAt = System.currentTimeMillis() - 3000000
            ),
            TestExecutionEntity(
                runId = runId,
                testCaseId = tc3,
                status = ExecutionStatus.PASSED,
                actualResult = "Fingerprint unlocked dashboard in 340ms; balance decrypted cleanly",
                executedChannel = ChannelType.CONSUMER_APP,
                executedBy = "Brian Otieno",
                durationSeconds = 15,
                executedAt = System.currentTimeMillis() - 2500000
            ),
            TestExecutionEntity(
                runId = runId,
                testCaseId = tc4,
                status = ExecutionStatus.PASSED,
                actualResult = "QR scanned instantaneously; Till 542211 verified and transaction receipt generated",
                executedChannel = ChannelType.CONSUMER_APP,
                executedBy = "Faith Muthoni",
                durationSeconds = 35,
                executedAt = System.currentTimeMillis() - 2000000
            ),
            TestExecutionEntity(
                runId = runId,
                testCaseId = tc5,
                status = ExecutionStatus.PASSED,
                actualResult = "Till 882001 balance returned KES 184,200.00 via USSD flash string",
                executedChannel = ChannelType.MERCHANT_USSD,
                executedBy = "Brian Otieno",
                durationSeconds = 22,
                executedAt = System.currentTimeMillis() - 1500000
            ),
            TestExecutionEntity(
                runId = runId,
                testCaseId = tc6,
                status = ExecutionStatus.BLOCKED,
                actualResult = "Blocked: Mock Reversal Gateway is returning HTTP 503 Service Unavailable during staging maintenance",
                executedChannel = ChannelType.MERCHANT_USSD,
                executedBy = "Faith Muthoni",
                durationSeconds = 10,
                executedAt = System.currentTimeMillis() - 1000000,
                linkedDefectIds = "BUG-MP-102"
            ),
            TestExecutionEntity(
                runId = runId,
                testCaseId = tc7,
                status = ExecutionStatus.FAILED,
                actualResult = "App crashes with OutOfMemoryError when generating PDF statement exceeding 200 transactions",
                executedChannel = ChannelType.MERCHANT_APP,
                executedBy = "Sarah Wanjiku",
                durationSeconds = 60,
                executedAt = System.currentTimeMillis() - 800000,
                linkedDefectIds = "BUG-MP-103"
            ),
            TestExecutionEntity(
                runId = runId,
                testCaseId = tc8,
                status = ExecutionStatus.UNTESTED,
                actualResult = "",
                executedChannel = ChannelType.MERCHANT_APP,
                executedBy = "",
                durationSeconds = 0,
                executedAt = null
            )
        )
    )

    // 7. Initial Defects (Bugs)
    dao.insertDefect(
        DefectEntity(
            customId = "BUG-MP-101",
            projectId = proj1Id,
            testCaseId = tc1,
            testRunId = runId,
            title = "USSD session on *334# does not time out after 20s idle at PIN entry",
            description = "When a subscriber is prompted for PIN on *334# and pauses, the session remains locked open for up to 38 seconds instead of releasing radio channels at 20 seconds, causing radio congestion.",
            platform = PlatformType.CONSUMER,
            channel = ChannelType.CONSUMER_USSD,
            severity = DefectSeverity.CRITICAL,
            status = DefectStatus.IN_PROGRESS,
            stepsToReproduce = "1. Dial *334#\n2. Select Send Money -> Enter phone & amount\n3. Reach PIN prompt\n4. Wait 25 seconds",
            expectedResult = "Session closes after 20s inactivity with 'Your session has expired.'",
            actualResult = "Connection remains open till 38s then gateway abruptly drops radio session without error string",
            assignee = "Telecom Switch Dev Team (Nairobi)",
            reportedBy = "Faith Muthoni"
        )
    )

    dao.insertDefect(
        DefectEntity(
            customId = "BUG-MP-102",
            projectId = proj1Id,
            testCaseId = tc6,
            testRunId = runId,
            title = "Merchant Reversal Gateway *234# throws HTTP 503 timeout",
            description = "Merchant initiated reversal endpoint in staging times out due to gateway routing misconfiguration.",
            platform = PlatformType.MERCHANT,
            channel = ChannelType.MERCHANT_USSD,
            severity = DefectSeverity.MAJOR,
            status = DefectStatus.NEW,
            stepsToReproduce = "1. Dial *234#\n2. Merchant Services -> Reversals\n3. Enter valid receipt code",
            expectedResult = "Reversal gateway confirms rollback in < 3s",
            actualResult = "Timeout with error 'System temporarily unavailable'",
            assignee = "Backend Integration Team",
            reportedBy = "Faith Muthoni"
        )
    )

    dao.insertDefect(
        DefectEntity(
            customId = "BUG-MP-103",
            projectId = proj1Id,
            testCaseId = tc7,
            testRunId = runId,
            title = "M-Pesa for Business App crashes during 30-day PDF statement export",
            description = "Exporting a high-volume merchant statement (200+ ledger entries) causes heap exhaustion and Fatal Android Crash.",
            platform = PlatformType.MERCHANT,
            channel = ChannelType.MERCHANT_APP,
            severity = DefectSeverity.MAJOR,
            status = DefectStatus.NEW,
            stepsToReproduce = "1. Log into Merchant App\n2. Go to Statements tab\n3. Select 30 Days on Till with 200+ txs\n4. Tap Export PDF",
            expectedResult = "PDF rendered in chunks without memory spikes",
            actualResult = "App force closes with fatal OutOfMemoryException",
            assignee = "Mobile Android Team",
            reportedBy = "Sarah Wanjiku"
        )
    )
}
