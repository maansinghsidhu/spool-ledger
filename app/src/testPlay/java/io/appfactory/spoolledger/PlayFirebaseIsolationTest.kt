package io.appfactory.spoolledger

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import io.appfactory.spoolledger.data.SpoolRepository
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.CloudSyncState
import io.appfactory.spoolledger.platform.CloudSyncStatus
import io.appfactory.spoolledger.platform.DeleteAccountResult
import io.appfactory.spoolledger.platform.DistributionInfo
import io.appfactory.spoolledger.platform.LocalPreviewEntitlementRepository
import io.appfactory.spoolledger.platform.PlatformAccountAuthRepository
import io.appfactory.spoolledger.platform.PlatformCloudSyncRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class PlayFirebaseIsolationTest {
    @Test
    fun playFlavorBuildConfigMatchesIsolatedSpoolLedgerFirebaseConfig() {
        assertFalse(DistributionInfo.IS_FOSS)
        assertEquals("Google Play", DistributionInfo.CHANNEL)
        assertEquals("spool-ledger-lpzp8", BuildConfig.FIREBASE_TENANT_ID)
        assertEquals("spool-ledger", BuildConfig.FIRESTORE_DATABASE_ID)
    }

    @Test
    fun platformAccountAuthRepositoryPreviewFallbackHandlesAllAccountFlows() =
        runTest {
            val repo = PlatformAccountAuthRepository(RuntimeEnvironment.getApplication())
            assertFalse(repo.isFirebaseConfigured)
            assertTrue(repo.capabilities.isSignInSupported)
            assertTrue(repo.capabilities.isEmailAuthSupported)
            assertTrue(repo.capabilities.isCloudSyncSupported)
            assertEquals(AccountState.SignedOut, repo.accountState.value)

            val googleResult = repo.signInWithGoogle()
            assertTrue(googleResult.isSuccess)
            assertTrue(repo.accountState.value is AccountState.SignedIn)

            repo.signOut()
            assertEquals(AccountState.SignedOut, repo.accountState.value)

            assertTrue(repo.signInWithEmail("bad-email", "secret123").isFailure)
            val emailResult = repo.signInWithEmail("maker@spoolledger.app", "secret123")
            assertTrue(emailResult.isSuccess)
            assertEquals("maker@spoolledger.app", emailResult.getOrThrow().email)

            val created = repo.createAccountWithEmail("Maker Bench", "bench@spoolledger.app", "secret123")
            assertTrue(created.isSuccess)
            val signedIn = created.getOrThrow()
            assertEquals("Maker Bench", signedIn.displayName)

            assertTrue(repo.sendPasswordReset("invalid").isFailure)
            assertTrue(repo.sendPasswordReset("bench@spoolledger.app").isSuccess)
            assertTrue(repo.reauthenticateWithGoogle().isSuccess)
            assertTrue(repo.reauthenticateWithEmail("123").isFailure)
            assertTrue(repo.reauthenticateWithEmail("secret123").isSuccess)

            var deletedUid: String? = null
            val deleteResult =
                repo.deleteAccount { uid ->
                    deletedUid = uid
                    Result.success(Unit)
                }
            assertEquals(DeleteAccountResult.Success, deleteResult)
            assertEquals(signedIn.uid, deletedUid)
            assertEquals(AccountState.SignedOut, repo.accountState.value)
        }

    @Test
    fun platformCloudSyncRepositorySyncsDeletesAndResetsMetadata() =
        runTest {
            val context = RuntimeEnvironment.getApplication()
            val database =
                Room
                    .inMemoryDatabaseBuilder(context, SpoolLedgerDatabase::class.java)
                    .allowMainThreadQueries()
                    .build()
            val dataStore =
                PreferenceDataStoreFactory.create(scope = backgroundScope) {
                    File(Files.createTempDirectory("ds-play-sync").toFile(), "prefs.preferences_pb")
                }
            val entStore =
                PreferenceDataStoreFactory.create(scope = backgroundScope) {
                    File(Files.createTempDirectory("ds-play-ent").toFile(), "ent.preferences_pb")
                }

            try {
                val spoolRepo = SpoolRepository(database).also { it.seedIfEmpty() }
                val syncRepo =
                    PlatformCloudSyncRepository(
                        context = context,
                        spoolRepository = spoolRepo,
                        preferencesRepository = AppPreferencesRepository(dataStore),
                        entitlementRepository = LocalPreviewEntitlementRepository(entStore, backgroundScope),
                    )

                assertTrue(syncRepo.syncNow("").isFailure)

                val synced = syncRepo.syncNow("preview-maker-1").getOrThrow()
                assertEquals(CloudSyncStatus.SYNCED, synced.status)
                assertEquals(4, synced.syncedSpoolsCount)
                assertEquals(1, synced.syncedQuotesCount)
                assertNotNull(synced.lastSyncedAtMs)

                assertTrue(syncRepo.deleteUserCloudData("preview-maker-1").isSuccess)
                assertEquals(CloudSyncStatus.IDLE, syncRepo.syncState.value.status)
                assertNull(syncRepo.syncState.value.lastSyncedAtMs)

                assertTrue(syncRepo.syncNow("preview-maker-1").isSuccess)
                syncRepo.resetLocalSyncMetadata()
                assertEquals(CloudSyncState(), syncRepo.syncState.value)
            } finally {
                database.close()
            }
        }
}
