package io.appfactory.spoolledger

import android.app.Activity
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import io.appfactory.spoolledger.data.SpoolRepository
import io.appfactory.spoolledger.data.SpoolVaultBackup
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.domain.AiAdvisorRequest
import io.appfactory.spoolledger.domain.AiAdvisorResponse
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.OfflineFilamentAdvisorEngine
import io.appfactory.spoolledger.platform.AccountAuthRepository
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AuthCapabilities
import io.appfactory.spoolledger.platform.AuthProvider
import io.appfactory.spoolledger.platform.CloudSyncRepository
import io.appfactory.spoolledger.platform.CloudSyncState
import io.appfactory.spoolledger.platform.CloudSyncStatus
import io.appfactory.spoolledger.platform.DeleteAccountResult
import io.appfactory.spoolledger.platform.LocalPreviewEntitlementRepository
import io.appfactory.spoolledger.ui.AppRoot
import io.appfactory.spoolledger.ui.SpoolLedgerViewModel
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.theme.SpoolLedgerTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.io.File

@Config(qualifiers = "w412dp-h915dp")
@RunWith(RobolectricTestRunner::class)
class AppRootUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var database: SpoolLedgerDatabase
    private lateinit var spoolRepository: SpoolRepository
    private lateinit var preferencesRepository: AppPreferencesRepository
    private lateinit var entitlementRepository: LocalPreviewEntitlementRepository
    private lateinit var dataStoreScope: CoroutineScope

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, SpoolLedgerDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        spoolRepository = SpoolRepository(database)
        dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val prefsStore =
            PreferenceDataStoreFactory.create(
                scope = dataStoreScope,
                produceFile = { File(tempFolder.root, "prefs.preferences_pb") },
            )
        val entitlementStore =
            PreferenceDataStoreFactory.create(
                scope = dataStoreScope,
                produceFile = { File(tempFolder.root, "entitlements.preferences_pb") },
            )
        preferencesRepository = AppPreferencesRepository(prefsStore)
        entitlementRepository = LocalPreviewEntitlementRepository(entitlementStore, dataStoreScope)
    }

    @After
    fun tearDown() {
        database.close()
        dataStoreScope.cancel()
    }

    private fun createViewModel(): SpoolLedgerViewModel =
        SpoolLedgerViewModel(
            spoolRepository = spoolRepository,
            preferencesRepository = preferencesRepository,
            entitlementRepository = entitlementRepository,
            accountAuthRepository = FakeAccountAuthRepository(),
            cloudSyncRepository = FakeCloudSyncRepository(),
            aiAdvisorRepository = FakeAiAdvisorRepository(),
        )

    @Test
    fun appRoot_rendersVaultAndNavigatesTabs() {
        val viewModel = createViewModel()
        composeRule.setContent {
            SpoolLedgerTheme {
                AppRoot(viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 8_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("PLA Prusa Orange").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("SpoolLedger").assertIsDisplayed()
        composeRule.onNodeWithText("PLA Prusa Orange").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.FAB_ADD_SPOOL).assertIsDisplayed()

        composeRule.onNodeWithTag(TestTags.NAV_QUOTE).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("TRUE BASE PRINT COST").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BTN_SAVE_QUOTE).assertIsDisplayed()

        composeRule.onNodeWithTag(TestTags.NAV_DRY_AI).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("AI Print-Pricing & Filament Advisor").assertIsDisplayed()
        composeRule.onNodeWithText("Spool Humidity & Drying Watch").assertIsDisplayed()

        composeRule.onNodeWithTag(TestTags.NAV_SETTINGS).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Subscription & Plan").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BTN_OPEN_SUBSCRIPTION).assertIsDisplayed()

        composeRule.onNodeWithTag(TestTags.NAV_VAULT).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTags.FAB_ADD_SPOOL).assertIsDisplayed()
    }

    @Test
    fun appRoot_togglesProViaSubscriptionAndRunsAiAdvisor() {
        val viewModel = createViewModel()
        composeRule.setContent {
            SpoolLedgerTheme {
                AppRoot(viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 8_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("PLA Prusa Orange").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag(TestTags.NAV_SETTINGS).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTags.BTN_OPEN_SUBSCRIPTION).performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("SpoolLedger Plans").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BTN_SUBSCRIPTION_TRY_PREVIEW).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTags.BTN_CLOSE_SUBSCRIPTION).performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("PRO").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag(TestTags.NAV_DRY_AI).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithTag(TestTags.BTN_RUN_AI_ADVISOR).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag(TestTags.BTN_RUN_AI_ADVISOR).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithTag(TestTags.AI_ADVISOR_RESULT).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag(TestTags.AI_ADVISOR_RESULT).assertIsDisplayed()
        composeRule.onNodeWithText("Pricing & Filament Audit", substring = true).assertIsDisplayed()
    }

    @Test
    fun appRoot_exercisesVaultScaleAndAddDeleteSpool() {
        val viewModel = createViewModel()
        composeRule.setContent {
            SpoolLedgerTheme {
                AppRoot(viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 8_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("PLA Prusa Orange").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag(TestTags.BTN_DISMISS_ONBOARDING).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.preferences.onboardingDismissed
        }

        composeRule.onNodeWithTag(TestTags.BTN_SCALE_FIRST).performClick()
        composeRule.onNodeWithTag(TestTags.INPUT_SCALE_GROSS).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.INPUT_SCALE_GROSS).performTextClearance()
        composeRule.onNodeWithTag(TestTags.INPUT_SCALE_GROSS).performTextInput("701")
        composeRule.onNodeWithTag(TestTags.BTN_APPLY_SCALE).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.spools.firstOrNull()?.remainingGrams == 500.0
        }

        composeRule.onNodeWithTag(TestTags.FAB_ADD_SPOOL).performClick()
        composeRule.onNodeWithTag(TestTags.INPUT_SPOOL_BRAND).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.INPUT_SPOOL_BRAND).performTextInput("Polymaker")
        composeRule.onNodeWithTag(TestTags.INPUT_SPOOL_NAME).performTextInput("Temp Test Spool")
        composeRule.onNodeWithTag(TestTags.BTN_SAVE_SPOOL).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.spools.any { it.name == "Temp Test Spool" }
        }
        composeRule.onNodeWithTag(TestTags.BTN_EDIT_FIRST).performClick()
        composeRule.onNodeWithTag(TestTags.BTN_DELETE_SPOOL).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BTN_DELETE_SPOOL).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.spools.none { it.name == "Temp Test Spool" }
        }
    }

    @Test
    fun appRoot_exercisesProDryingLogAndQuoteSave() {
        val viewModel = createViewModel()
        composeRule.setContent {
            SpoolLedgerTheme {
                AppRoot(viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 8_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("PLA Prusa Orange").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag(TestTags.NAV_SETTINGS).performClick()
        composeRule.onNodeWithText("Subscription & Plan").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(TestTags.BTN_TOGGLE_DEV_SECTION))
        composeRule.onNodeWithTag(TestTags.BTN_TOGGLE_DEV_SECTION).performClick()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(TestTags.TOGGLE_TIER_PRO))
        composeRule.onNodeWithTag(TestTags.TOGGLE_TIER_PRO).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.isPro
        }

        composeRule.onNodeWithTag(TestTags.NAV_DRY_AI).performClick()
        composeRule.onNodeWithTag(TestTags.BTN_LOG_DRY_FIRST).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BTN_LOG_DRY_FIRST).performClick()
        composeRule.onNodeWithTag(TestTags.BTN_SAVE_DRYING).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BTN_SAVE_DRYING).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.recentDryingLogs.isNotEmpty()
        }

        composeRule.onNodeWithTag(TestTags.NAV_QUOTE).performClick()
        composeRule.onNodeWithTag(TestTags.BTN_SAVE_QUOTE).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BTN_SAVE_QUOTE).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.recentQuotes.size >= 2
        }
    }

    @Test
    fun spoolRepository_seedsDeductsAndExportsBackup() =
        runBlocking {
            spoolRepository.seedIfEmpty(nowEpochMs = 1_700_000_000_000L)
            spoolRepository.seedIfEmpty(nowEpochMs = 1_700_000_010_000L)

            val seededSpools = spoolRepository.spools.first()
            assertEquals(4, seededSpools.size)
            assertEquals(1, spoolRepository.recentQuotes.first().size)

            val prusament = seededSpools.first { it.brand == "Prusament" }
            assertEquals(740.0, prusament.remainingGrams, 1e-6)

            val deducted =
                spoolRepository.logPrintJobAndDeduct(
                    spoolId = prusament.id,
                    jobName = "Cable Clip Batch",
                    gramsUsed = 40.0,
                    durationHours = 1.5,
                    estimatedCost = 1.45,
                )
            assertTrue(deducted)

            val updatedSpool = spoolRepository.spools.first().first { it.id == prusament.id }
            assertEquals(700.0, updatedSpool.remainingGrams, 1e-6)
            val recentJobs = spoolRepository.recentPrintJobs.first()
            assertEquals(1, recentJobs.size)
            assertEquals("Cable Clip Batch", recentJobs.first().jobName)

            val jsonBackup = spoolRepository.exportSpoolsToJson()
            assertTrue(jsonBackup.contains("\"schemaVersion\": 1"))
            assertTrue(jsonBackup.contains("Prusament"))
            assertTrue(jsonBackup.contains("PLA Prusa Orange"))

            val csvBackup = spoolRepository.exportSpoolsToCsv()
            assertTrue(
                csvBackup.startsWith(
                    "brand,name,material,color,diameter_mm,remaining_g,initial_g,tare_g,price_usd,humidity_pct",
                ),
            )
            assertTrue(csvBackup.contains("Prusament,PLA Prusa Orange,PLA,Prusa Orange,1.75,700,1000,201,29.99,28"))

            val imported = spoolRepository.importSpoolsFromJson(jsonBackup)
            assertTrue(imported.isSuccess)
            assertEquals(4, imported.getOrNull())
            assertEquals(8, spoolRepository.spools.first().size)
            assertTrue(spoolRepository.importSpoolsFromJson("{not-valid-json").isFailure)
        }

    @Test
    fun spoolRepository_importBackupRejectsInvalidSchemaEmptyAndOversized() =
        runBlocking {
            val json = Json { encodeDefaults = true }
            assertTrue(spoolRepository.importSpoolsFromJson("   ").isFailure)

            val wrongSchema =
                json.encodeToString(
                    SpoolVaultBackup(
                        schemaVersion = 2,
                        exportedAtEpochMs = 1_700_000_000_000L,
                        spools =
                        listOf(
                            FilamentSpool(
                                brand = "Prusament",
                                name = "PLA Orange",
                                material = FilamentMaterial.PLA,
                                colorName = "Orange",
                                colorHex = 0xFFEA580C,
                            ),
                        ),
                    ),
                )
            assertTrue(spoolRepository.importSpoolsFromJson(wrongSchema).isFailure)

            val emptyBackup =
                json.encodeToString(
                    SpoolVaultBackup(
                        schemaVersion = 1,
                        exportedAtEpochMs = 1_700_000_000_000L,
                        spools = emptyList(),
                    ),
                )
            assertTrue(spoolRepository.importSpoolsFromJson(emptyBackup).isFailure)

            val oversizedSpools =
                List(1001) { idx ->
                    FilamentSpool(
                        brand = "Brand",
                        name = "Spool $idx",
                        material = FilamentMaterial.PLA,
                        colorName = "Orange",
                        colorHex = 0xFFEA580C,
                    )
                }
            val oversizedBackup =
                json.encodeToString(
                    SpoolVaultBackup(
                        schemaVersion = 1,
                        exportedAtEpochMs = 1_700_000_000_000L,
                        spools = oversizedSpools,
                    ),
                )
            assertTrue(spoolRepository.importSpoolsFromJson(oversizedBackup).isFailure)
        }

    @Test
    fun spoolRepository_importBackupSanitizesAndBoundsOutOfRangeFields() =
        runBlocking {
            val json = Json { encodeDefaults = true }
            val unboundedBackup =
                json.encodeToString(
                    SpoolVaultBackup(
                        schemaVersion = 1,
                        exportedAtEpochMs = 1_700_000_000_000L,
                        spools =
                        listOf(
                            FilamentSpool(
                                id = 999L,
                                brand = "   ",
                                name = "   ",
                                material = FilamentMaterial.PETG,
                                colorName = "Teal",
                                colorHex = 0xFF0D9488,
                                diameterMm = 99.0,
                                initialNetGrams = 1e9,
                                remainingGrams = -50.0,
                                emptySpoolTareGrams = 99_999.0,
                                purchasePrice = -10.0,
                                nozzleTempC = 999,
                                bedTempC = -20,
                                storageHumidityPct = 500,
                            ),
                        ),
                    ),
                )
            val result = spoolRepository.importSpoolsFromJson(unboundedBackup)
            assertTrue(result.isSuccess)
            assertEquals(1, result.getOrNull())
            val importedSpool = spoolRepository.spools.first().single()
            assertEquals("Generic", importedSpool.brand)
            assertEquals("PETG Teal", importedSpool.name)
            assertEquals(3.2, importedSpool.diameterMm, 1e-6)
            assertEquals(50_000.0, importedSpool.initialNetGrams, 1e-6)
            assertEquals(0.0, importedSpool.remainingGrams, 1e-6)
            assertEquals(5_000.0, importedSpool.emptySpoolTareGrams, 1e-6)
            assertEquals(0.0, importedSpool.purchasePrice, 1e-6)
            assertEquals(400, importedSpool.nozzleTempC)
            assertEquals(0, importedSpool.bedTempC)
            assertEquals(99, importedSpool.storageHumidityPct)
        }

    @Test
    fun spoolRepository_exportSpoolsToCsv_escapesFormulaInjection() =
        runBlocking {
            spoolRepository.upsertSpool(
                FilamentSpool(
                    brand = "=CMD|'/C calc'!A0",
                    name = "@SUM(1+1)",
                    material = FilamentMaterial.PLA,
                    colorName = "+Orange",
                    colorHex = 0xFFEA580C,
                ),
            )
            val csv = spoolRepository.exportSpoolsToCsv()
            assertTrue(csv.contains("\"'=CMD|'/C calc'!A0\""))
            assertTrue(csv.contains("\"'@SUM(1+1)\""))
            assertTrue(csv.contains("\"'+Orange\""))
        }

    @Test
    @Config(qualifiers = "w412dp-h915dp", fontScale = 1.5f)
    fun appRoot_rendersCleanlyAt150PercentFontScale() {
        val viewModel = createViewModel()
        composeRule.setContent {
            SpoolLedgerTheme {
                AppRoot(viewModel = viewModel)
            }
        }
        composeRule.waitUntil(timeoutMillis = 8_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("PLA Prusa Orange").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag(TestTags.NAV_SETTINGS).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTags.BTN_OPEN_SUBSCRIPTION).performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("SpoolLedger Plans").assertIsDisplayed()
    }

    private class FakeAccountAuthRepository : AccountAuthRepository {
        private val _accountState = MutableStateFlow<AccountState>(AccountState.SignedOut)
        override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()
        override val isFirebaseConfigured: Boolean = false
        override val capabilities =
            AuthCapabilities(
                isSignInSupported = true,
                isEmailAuthSupported = true,
                isCloudSyncSupported = true,
                isLiveFirebaseConfigured = false,
            )

        override suspend fun signInWithGoogle(activity: Activity?): Result<AccountState.SignedIn> {
            val signedIn =
                AccountState.SignedIn(
                    uid = "test-uid",
                    displayName = "Bench Tester",
                    email = "tester@local.test",
                    provider = AuthProvider.LOCAL_PREVIEW,
                    isPreviewSession = true,
                )
            _accountState.value = signedIn
            return Result.success(signedIn)
        }

        override suspend fun signInWithEmail(
            email: String,
            password: String,
        ): Result<AccountState.SignedIn> = signInWithGoogle(null)

        override suspend fun createAccountWithEmail(
            displayName: String,
            email: String,
            password: String,
        ): Result<AccountState.SignedIn> = signInWithGoogle(null)

        override suspend fun sendPasswordReset(email: String): Result<Unit> = Result.success(Unit)

        override suspend fun reauthenticateWithGoogle(activity: Activity?): Result<Unit> = Result.success(Unit)

        override suspend fun reauthenticateWithEmail(password: String): Result<Unit> = Result.success(Unit)

        override suspend fun deleteAccount(
            onDeleteCloudData: suspend (uid: String) -> Result<Unit>,
        ): DeleteAccountResult {
            _accountState.value = AccountState.SignedOut
            return DeleteAccountResult.Success
        }

        override suspend fun signOut() {
            _accountState.value = AccountState.SignedOut
        }
    }

    private class FakeCloudSyncRepository : CloudSyncRepository {
        private val _syncState = MutableStateFlow(CloudSyncState())
        override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()
        override val isCloudSyncSupported: Boolean = true

        override suspend fun syncNow(uid: String): Result<CloudSyncState> {
            val synced = CloudSyncState(status = CloudSyncStatus.SYNCED, lastSyncedAtMs = 1_700_000_000_000L)
            _syncState.value = synced
            return Result.success(synced)
        }

        override suspend fun deleteUserCloudData(uid: String): Result<Unit> = Result.success(Unit)

        override fun resetLocalSyncMetadata() {
            _syncState.value = CloudSyncState()
        }
    }

    private class FakeAiAdvisorRepository : AiAdvisorRepository {
        override val engineDescription: String = "Offline Unit Test Heuristic"

        override suspend fun analyzeQuoteAndSpools(request: AiAdvisorRequest): Result<AiAdvisorResponse> =
            Result.success(OfflineFilamentAdvisorEngine.analyze(request, engineDescription))
    }
}
