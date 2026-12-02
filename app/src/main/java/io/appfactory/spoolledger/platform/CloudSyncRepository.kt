package io.appfactory.spoolledger.platform

import kotlinx.coroutines.flow.StateFlow

enum class CloudSyncStatus {
    IDLE,
    SYNCING,
    SYNCED,
    ERROR,
}

data class CloudSyncState(
    val status: CloudSyncStatus = CloudSyncStatus.IDLE,
    val lastSyncedAtMs: Long? = null,
    val syncedSpoolsCount: Int = 0,
    val syncedQuotesCount: Int = 0,
    val lastError: String? = null,
    val isPreviewSnapshot: Boolean = false,
)

/**
 * Optional tenant-isolated Firestore backup abstraction.
 * In `foss` flavor this is strictly offline and performs zero network calls.
 */
interface CloudSyncRepository {
    val syncState: StateFlow<CloudSyncState>
    val isCloudSyncSupported: Boolean

    suspend fun syncNow(uid: String): Result<CloudSyncState>

    suspend fun deleteUserCloudData(uid: String): Result<Unit>

    fun resetLocalSyncMetadata()
}
