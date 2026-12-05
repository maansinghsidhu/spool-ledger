package io.appfactory.spoolledger

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import io.appfactory.spoolledger.data.SpoolRepository
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.platform.AccountAuthRepository
import io.appfactory.spoolledger.platform.CloudSyncRepository
import io.appfactory.spoolledger.platform.EntitlementRepository
import io.appfactory.spoolledger.platform.InAppReviewHelper
import io.appfactory.spoolledger.platform.LocalPreviewEntitlementRepository
import io.appfactory.spoolledger.platform.PlatformAccountAuthRepository
import io.appfactory.spoolledger.platform.PlatformAiAdvisorRepository
import io.appfactory.spoolledger.platform.PlatformCloudSyncRepository
import io.appfactory.spoolledger.platform.PlatformInAppReviewHelper
import io.appfactory.spoolledger.platform.SpoolLedgerGlanceWidget

private val Context.appPrefsDataStore by preferencesDataStore(
    name = "spool_ledger_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class AppContainer(
    context: Context,
) {
    private val appContext = context.applicationContext

    val database: SpoolLedgerDatabase = SpoolLedgerDatabase.getInstance(appContext)
    val spoolRepository: SpoolRepository =
        SpoolRepository(
            database = database,
            onVaultMutated = { SpoolLedgerGlanceWidget.refreshAll(appContext) },
        )
    val preferencesRepository: AppPreferencesRepository = AppPreferencesRepository(appContext.appPrefsDataStore)
    val entitlementRepository: EntitlementRepository = LocalPreviewEntitlementRepository(appContext)
    val accountAuthRepository: AccountAuthRepository = PlatformAccountAuthRepository(appContext)
    val cloudSyncRepository: CloudSyncRepository =
        PlatformCloudSyncRepository(
            context = appContext,
            database = database,
            preferencesRepository = preferencesRepository,
            entitlementRepository = entitlementRepository,
        )
    val aiAdvisorRepository: AiAdvisorRepository = PlatformAiAdvisorRepository(appContext)
    val inAppReviewHelper: InAppReviewHelper = PlatformInAppReviewHelper()
}
