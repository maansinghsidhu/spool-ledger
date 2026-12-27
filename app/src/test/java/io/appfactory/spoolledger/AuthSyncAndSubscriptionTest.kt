package io.appfactory.spoolledger

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import io.appfactory.spoolledger.data.SpoolRepository
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.domain.AiAdvisorRequest
import io.appfactory.spoolledger.domain.AiAdvisorResponse
import io.appfactory.spoolledger.domain.OfflineFilamentAdvisorEngine
import io.appfactory.spoolledger.platform.AccountAuthRepository
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.platform.AuthCapabilities
import io.appfactory.spoolledger.platform.AuthProvider
import io.appfactory.spoolledger.platform.CloudSyncRepository
import io.appfactory.spoolledger.platform.CloudSyncState
import io.appfactory.spoolledger.platform.CloudSyncStatus
import io.appfactory.spoolledger.platform.DeleteAccountResult
import io.appfactory.spoolledger.platform.LocalPreviewEntitlementRepository
import io.appfactory.spoolledger.ui.AppRoot
import io.appfactory.spoolledger.ui.SpoolAction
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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.io.File

@Config(qualifiers = "w412dp-h915dp")
@RunWith(RobolectricTestRunner::class)
class AuthSyncAndSubscriptionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var database: SpoolLedgerDatabase
    private lateinit var spoolRepository: SpoolRepository
    private lateinit var preferencesRepository: AppPreferencesRepository
    private lateinit var entitlementRepository: LocalPreviewEntitlementRepository
    private lateinit var authRepo: StatefulFakeAuthRepository
    private lateinit var syncRepo: StatefulFakeSyncRepository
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
        authRepo = StatefulFakeAuthRepository()
        syncRepo = StatefulFakeSyncRepository()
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
            accountAuthRepository = authRepo,
            cloudSyncRepository = syncRepo,
            aiAdvisorRepository =
            object : AiAdvisorRepository {
                override val engineDescription: String = "Test Engine"

                override suspend fun analyzeQuoteAndSpools(request: AiAdvisorRequest): Result<AiAdvisorResponse> =
                    Result.success(OfflineFilamentAdvisorEngine.analyze(request, engineDescription))
            },
        )

    @Test
    fun authScreen_signInAndContinueOfflineWorkWithoutBlockingLaunch() {
        val viewModel = createViewModel()
        composeRule.setContent {
            SpoolLedgerTheme {
                AppRoot(viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 6_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.spools.isNotEmpty()
        }

        composeRule.onNodeWithTag(TestTags.NAV_SETTINGS).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTags.BTN_OPEN_AUTH).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Sync Your Maker Bench").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BTN_AUTH_CONTINUE_OFFLINE).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.TAB_AUTH_CREATE).performClick()
        composeRule.onNodeWithTag(TestTags.INPUT_AUTH_NAME).performTextInput("Ada Maker")
        composeRule.onNodeWithTag(TestTags.INPUT_AUTH_EMAIL).performTextInput("ada@makerbench.io")
        composeRule.onNodeWithTag(TestTags.INPUT_AUTH_PASSWORD).performTextInput("filament99")
        composeRule.onNodeWithTag(TestTags.BTN_AUTH_SUBMIT_EMAIL).performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.accountState is AccountState.SignedIn
        }

        composeRule.onNodeWithTag(TestTags.BTN_SYNC_NOW).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BTN_LOGOUT).performClick()
        composeRule.onNodeWithTag(TestTags.BTN_CONFIRM_LOGOUT).performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.accountState is AccountState.SignedOut
        }
        assertEquals(4, viewModel.uiState.value.spools.size)
    }

    @Test
    fun deleteAccount_handlesRecentLoginRequiredBeforeWipingCloudData() {
        authRepo.requireReauthOnce = true
        val viewModel = createViewModel()
        composeRule.setContent {
            SpoolLedgerTheme {
                AppRoot(viewModel = viewModel)
            }
        }

        viewModel.onAction(SpoolAction.SignInWithGoogle(null))
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.accountState is AccountState.SignedIn
        }

        viewModel.onAction(SpoolAction.RequestDeleteAccount)
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.authFlow.requiresReauthForDelete
        }
        composeRule.onNodeWithText("Verify Your Sign-In").assertIsDisplayed()
        assertFalse("Cloud data must NOT be deleted before re-auth!", syncRepo.cloudDeleted)

        viewModel.onAction(SpoolAction.ReauthWithGoogleForDelete(null))
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.accountState is AccountState.SignedOut
        }
        assertTrue(syncRepo.cloudDeleted)
        assertNull(syncRepo.syncState.value.lastSyncedAtMs)
    }

    @Test
    fun settings_developerPreviewAndLegalDialogsWorkCleanly() {
        val viewModel = createViewModel()
        composeRule.setContent {
            SpoolLedgerTheme {
                AppRoot(viewModel = viewModel)
            }
        }

        composeRule.onNodeWithTag(TestTags.NAV_SETTINGS).performClick()
        composeRule.waitForIdle()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(TestTags.BTN_PRIVACY_POLICY))
        composeRule.onNodeWithTag(TestTags.BTN_PRIVACY_POLICY).performClick()
        composeRule.onNodeWithText("Close").assertIsDisplayed()
        composeRule.onNodeWithText("zero ads", substring = true, ignoreCase = true).assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(TestTags.BTN_TOGGLE_DEV_SECTION))
        composeRule.onNodeWithTag(TestTags.BTN_TOGGLE_DEV_SECTION).performClick()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(TestTags.TOGGLE_TIER_PRO))
        composeRule.onNodeWithTag(TestTags.TOGGLE_TIER_PRO).performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.tier == AppTier.PRO
        }
        assertEquals(AppTier.PRO, viewModel.uiState.value.tier)
    }

    @Test
    fun settingsScreen_privacyPolicyAndDeleteAccountHubLinksLaunchExpectedIntents() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val shadowApp = Shadows.shadowOf(app)
        shadowApp.clearNextStartedActivities()

        val viewModel = createViewModel()
        composeRule.setContent {
            SpoolLedgerTheme {
                AppRoot(viewModel = viewModel)
            }
        }

        viewModel.onAction(SpoolAction.SignInWithGoogle(null))
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.accountState is AccountState.SignedIn
        }

        composeRule.onNodeWithTag(TestTags.NAV_SETTINGS).performClick()
        composeRule.waitForIdle()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(TestTags.BTN_LICENSES))
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(TestTags.BTN_PRIVACY_POLICY))
        composeRule.onNodeWithTag(TestTags.BTN_PRIVACY_POLICY).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTags.BTN_PRIVACY_POLICY_WEB).performScrollTo().performClick()

        val privacyIntent = shadowApp.nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, privacyIntent?.action)
        assertEquals(
            "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#spool-ledger",
            privacyIntent?.dataString,
        )
        composeRule.onNodeWithText("Close").performClick()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(TestTags.BTN_DELETE_ACCOUNT))
        composeRule.onNodeWithTag(TestTags.BTN_DELETE_ACCOUNT).performClick()
        composeRule.onNodeWithTag(TestTags.BTN_DELETE_ACCOUNT_WEB).performClick()

        val deleteIntent = shadowApp.nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, deleteIntent?.action)
        assertEquals(
            "https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#spool-ledger",
            deleteIntent?.dataString,
        )
    }

    private class StatefulFakeAuthRepository : AccountAuthRepository {
        private val _accountState = MutableStateFlow<AccountState>(AccountState.SignedOut)
        override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()
        override val isFirebaseConfigured: Boolean = true
        override val capabilities =
            AuthCapabilities(
                isSignInSupported = true,
                isEmailAuthSupported = true,
                isCloudSyncSupported = true,
                isLiveFirebaseConfigured = true,
            )

        var requireReauthOnce: Boolean = false

        override suspend fun signInWithGoogle(activity: Activity?): Result<AccountState.SignedIn> {
            val user =
                AccountState.SignedIn(
                    uid = "uid-google-1",
                    displayName = "Google Maker",
                    email = "maker@gmail.com",
                    provider = AuthProvider.GOOGLE,
                )
            _accountState.value = user
            return Result.success(user)
        }

        override suspend fun signInWithEmail(
            email: String,
            password: String,
        ): Result<AccountState.SignedIn> {
            val user =
                AccountState.SignedIn(
                    uid = "uid-email-1",
                    displayName = "Email Maker",
                    email = email,
                    provider = AuthProvider.EMAIL,
                )
            _accountState.value = user
            return Result.success(user)
        }

        override suspend fun createAccountWithEmail(
            displayName: String,
            email: String,
            password: String,
        ): Result<AccountState.SignedIn> {
            val user =
                AccountState.SignedIn(
                    uid = "uid-new-1",
                    displayName = displayName,
                    email = email,
                    provider = AuthProvider.EMAIL,
                )
            _accountState.value = user
            return Result.success(user)
        }

        override suspend fun sendPasswordReset(email: String): Result<Unit> = Result.success(Unit)

        override suspend fun reauthenticateWithGoogle(activity: Activity?): Result<Unit> {
            requireReauthOnce = false
            return Result.success(Unit)
        }

        override suspend fun reauthenticateWithEmail(password: String): Result<Unit> {
            requireReauthOnce = false
            return Result.success(Unit)
        }

        override suspend fun deleteAccount(
            onDeleteCloudData: suspend (uid: String) -> Result<Unit>,
        ): DeleteAccountResult {
            val current = _accountState.value as? AccountState.SignedIn
            return when {
                current == null -> DeleteAccountResult.Failure("Not signed in")
                requireReauthOnce -> DeleteAccountResult.RequiresRecentLogin("Verify sign-in first")
                else -> {
                    val res = onDeleteCloudData(current.uid)
                    if (res.isFailure) {
                        DeleteAccountResult.Failure("Cloud wipe failed")
                    } else {
                        _accountState.value = AccountState.SignedOut
                        DeleteAccountResult.Success
                    }
                }
            }
        }

        override suspend fun signOut() {
            _accountState.value = AccountState.SignedOut
        }
    }

    private class StatefulFakeSyncRepository : CloudSyncRepository {
        private val _syncState = MutableStateFlow(CloudSyncState())
        override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()
        override val isCloudSyncSupported: Boolean = true
        var cloudDeleted: Boolean = false

        override suspend fun syncNow(uid: String): Result<CloudSyncState> {
            val synced =
                CloudSyncState(
                    status = CloudSyncStatus.SYNCED,
                    lastSyncedAtMs = System.currentTimeMillis(),
                    syncedSpoolsCount = 4,
                    syncedQuotesCount = 1,
                )
            _syncState.value = synced
            return Result.success(synced)
        }

        override suspend fun deleteUserCloudData(uid: String): Result<Unit> {
            cloudDeleted = true
            resetLocalSyncMetadata()
            return Result.success(Unit)
        }

        override fun resetLocalSyncMetadata() {
            _syncState.value = CloudSyncState()
        }
    }
}
