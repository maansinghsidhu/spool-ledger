package io.appfactory.spoolledger.platform

import android.content.Context
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import io.appfactory.spoolledger.data.SpoolSyncStore
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.SavedQuote
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
private data class SpoolCloudSnapshot(
    val formatVersion: Int = 1,
    val updatedAtMs: Long,
    val spools: List<FilamentSpool> = emptyList(),
    val savedQuotes: List<SavedQuote> = emptyList(),
)

/**
 * Play-flavor Cloud Sync repository writing strictly to the isolated `spool-ledger`
 * Named Firestore Database under `/users/{uid}/backups/{docId}` and `/users/{uid}/preferences/{docId}`.
 */
class PlatformCloudSyncRepository(
    private val context: Context,
    database: SpoolLedgerDatabase,
    private val preferencesRepository: AppPreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
) : CloudSyncRepository {
    private val syncStore = SpoolSyncStore(database) { SpoolLedgerGlanceWidget.refreshAll(context) }
    private val _syncState = MutableStateFlow(CloudSyncState())
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()
    override val isCloudSyncSupported: Boolean = true

    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    override suspend fun syncNow(uid: String): Result<CloudSyncState> {
        if (uid.isBlank()) {
            return Result.failure(IllegalArgumentException("Sign in first to sync your spool vault."))
        }
        _syncState.value = _syncState.value.copy(status = CloudSyncStatus.SYNCING, lastError = null)
        val nowMs = System.currentTimeMillis()
        return if (!PlayFirebaseEnv.isFirebaseAuthReady(context)) {
            val spools = syncStore.getSpoolsSnapshot()
            val quotes = syncStore.getQuotesSnapshot()
            val synced =
                CloudSyncState(
                    status = CloudSyncStatus.SYNCED,
                    lastSyncedAtMs = nowMs,
                    syncedSpoolsCount = spools.size,
                    syncedQuotesCount = quotes.size,
                    isPreviewSnapshot = true,
                )
            _syncState.value = synced
            Result.success(synced)
        } else {
            syncWithIsolatedFirestore(uid, nowMs)
        }
    }

    private suspend fun syncWithIsolatedFirestore(
        uid: String,
        nowMs: Long,
    ): Result<CloudSyncState> =
        runCatching {
            val db = PlayFirebaseEnv.isolatedFirestore()
            val userDoc = db.collection("users").document(uid)
            val backupRef = userDoc.collection("backups").document(BACKUP_DOC_ID)
            val prefsRef = userDoc.collection("preferences").document(PREFS_DOC_ID)

            val remotePayload = PlayFirebaseEnv.awaitTask(backupRef.get()).getString("payloadJson")
            restoreMissingRemoteItems(remotePayload)

            val spools = syncStore.getSpoolsSnapshot()
            val quotes = syncStore.getQuotesSnapshot()
            val prefs = preferencesRepository.preferences.first()
            val currentTier = entitlementRepository.tier.value

            val snapshot =
                SpoolCloudSnapshot(
                    updatedAtMs = nowMs,
                    spools = spools,
                    savedQuotes = quotes,
                )
            val (payloadJson, includedCount) = encodeValidatedSnapshotJson(snapshot)

            val backupDoc =
                mapOf(
                    "updatedAtMs" to nowMs,
                    "payloadJson" to payloadJson,
                    "itemCount" to includedCount.coerceIn(0, MAX_ITEM_COUNT),
                )
            val prefsDoc =
                mapOf(
                    "updatedAtMs" to nowMs,
                    "darkThemeOverride" to prefs.darkThemeOverride,
                    "dynamicColor" to prefs.dynamicColor,
                    "hapticsEnabled" to prefs.hapticsEnabled,
                    "defaultKwhRate" to prefs.defaultKwhRate,
                    "defaultPrinterWatts" to prefs.defaultPrinterWatts,
                    "studioBrandName" to prefs.studioBrandName.take(120),
                    "tier" to currentTier.name,
                )

            PlayFirebaseEnv.awaitTask(backupRef.set(backupDoc))
            PlayFirebaseEnv.awaitTask(prefsRef.set(prefsDoc))

            val synced =
                CloudSyncState(
                    status = CloudSyncStatus.SYNCED,
                    lastSyncedAtMs = nowMs,
                    syncedSpoolsCount = spools.size,
                    syncedQuotesCount = quotes.size,
                    isPreviewSnapshot = false,
                )
            _syncState.value = synced
            synced
        }.recoverCatching { err ->
            if (err is CancellationException) throw err
            val msg = PlayAuthErrorMapper.map(err)
            _syncState.value = _syncState.value.copy(status = CloudSyncStatus.ERROR, lastError = msg)
            throw IllegalStateException(msg, err)
        }

    override suspend fun deleteUserCloudData(uid: String): Result<Unit> =
        if (uid.isBlank() || !PlayFirebaseEnv.isFirebaseAuthReady(context)) {
            resetLocalSyncMetadata()
            Result.success(Unit)
        } else {
            runCatching {
                val db = PlayFirebaseEnv.isolatedFirestore()
                val userDoc = db.collection("users").document(uid)
                PlayFirebaseEnv.awaitTask(userDoc.collection("backups").document(BACKUP_DOC_ID).delete())
                PlayFirebaseEnv.awaitTask(userDoc.collection("preferences").document(PREFS_DOC_ID).delete())
                resetLocalSyncMetadata()
                Unit
            }.recoverCatching { err ->
                if (err is CancellationException) throw err
                throw IllegalStateException(PlayAuthErrorMapper.map(err), err)
            }
        }

    override fun resetLocalSyncMetadata() {
        _syncState.value = CloudSyncState()
    }

    private suspend fun restoreMissingRemoteItems(remotePayload: String?) {
        if (remotePayload.isNullOrBlank()) return
        val remote =
            withContext(Dispatchers.Default) {
                runCatching { json.decodeFromString<SpoolCloudSnapshot>(remotePayload) }.getOrNull()
            } ?: return
        syncStore.mergeRemoteSnapshot(
            remoteSpools = remote.spools,
            remoteQuotes = remote.savedQuotes,
        )
    }

    private suspend fun encodeValidatedSnapshotJson(snapshot: SpoolCloudSnapshot): Pair<String, Int> {
        val encoded = withContext(Dispatchers.Default) { json.encodeToString(snapshot) }
        if (encoded.encodeToByteArray().size > MAX_PAYLOAD_BYTES) {
            throw SyncPayloadTooLargeException(
                "Vault backup exceeds the 500 KB cloud sync limit. Export a local backup or remove old quotes before syncing.",
            )
        }
        return encoded to (snapshot.spools.size + snapshot.savedQuotes.size)
    }

    private companion object {
        const val BACKUP_DOC_ID = "vault"
        const val PREFS_DOC_ID = "bench"
        const val MAX_PAYLOAD_BYTES = 500_000
        const val MAX_ITEM_COUNT = 100_000
    }
}
