package io.appfactory.spoolledger.platform

import android.content.Context
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zero-network FOSS cloud sync implementation.
 * All backups stay local via JSON/CSV export/import.
 */
class PlatformCloudSyncRepository(
    @Suppress("UNUSED_PARAMETER") context: Context,
    @Suppress("UNUSED_PARAMETER") database: SpoolLedgerDatabase,
    @Suppress("UNUSED_PARAMETER") preferencesRepository: AppPreferencesRepository,
    @Suppress("UNUSED_PARAMETER") entitlementRepository: EntitlementRepository,
) : CloudSyncRepository {
    private val _syncState = MutableStateFlow(CloudSyncState())
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()
    override val isCloudSyncSupported: Boolean = false

    override suspend fun syncNow(uid: String): Result<CloudSyncState> =
        Result.failure(
            UnsupportedOperationException("Cloud sync is not available in the offline FOSS build."),
        )

    override suspend fun deleteUserCloudData(uid: String): Result<Unit> {
        resetLocalSyncMetadata()
        return Result.success(Unit)
    }

    override fun resetLocalSyncMetadata() {
        _syncState.value = CloudSyncState()
    }
}
