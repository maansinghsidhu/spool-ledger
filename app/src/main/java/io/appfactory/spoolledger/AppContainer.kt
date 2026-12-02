package io.appfactory.spoolledger

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import io.appfactory.spoolledger.data.SpoolRepository
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.platform.AccountAuthRepository
import io.appfactory.spoolledger.platform.CloudSyncRepository
import io.appfactory.spoolledger.platform.EntitlementRepository
import io.appfactory.spoolledger.platform.LocalPreviewEntitlementRepository
import io.appfactory.spoolledger.platform.PlatformAccountAuthRepository
import io.appfactory.spoolledger.platform.PlatformAiAdvisorRepository
import io.appfactory.spoolledger.platform.PlatformCloudSyncRepository

private val Context.appPrefsDataStore by preferencesDataStore(name = "spool_ledger_prefs")

class AppContainer(
    context: Context,
) {
    private val appContext = context.applicationContext

    val database: SpoolLedgerDatabase = SpoolLedgerDatabase.getInstance(appContext)
    val spoolRepository: SpoolRepository = SpoolRepository(database)
    val preferencesRepository: AppPreferencesRepository = AppPreferencesRepository(appContext.appPrefsDataStore)
    val entitlementRepository: EntitlementRepository = LocalPreviewEntitlementRepository(appContext)
    val accountAuthRepository: AccountAuthRepository = PlatformAccountAuthRepository(appContext)
    val cloudSyncRepository: CloudSyncRepository =
        PlatformCloudSyncRepository(
            context = appContext,
            spoolRepository = spoolRepository,
            preferencesRepository = preferencesRepository,
            entitlementRepository = entitlementRepository,
        )
    val aiAdvisorRepository: AiAdvisorRepository = PlatformAiAdvisorRepository(appContext)
}
