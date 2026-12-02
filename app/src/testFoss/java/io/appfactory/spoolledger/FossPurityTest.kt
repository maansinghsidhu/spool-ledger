package io.appfactory.spoolledger

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import io.appfactory.spoolledger.data.SpoolRepository
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.DeleteAccountResult
import io.appfactory.spoolledger.platform.DistributionInfo
import io.appfactory.spoolledger.platform.LocalPreviewEntitlementRepository
import io.appfactory.spoolledger.platform.PlatformAccountAuthRepository
import io.appfactory.spoolledger.platform.PlatformCloudSyncRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class FossPurityTest {
    @Test
    fun fossFlavorDisablesFirebaseAndCloudSyncCleanly() =
        runTest {
            assertTrue(DistributionInfo.IS_FOSS)
            val context = RuntimeEnvironment.getApplication()
            val authRepo = PlatformAccountAuthRepository(context)
            assertFalse(authRepo.isFirebaseConfigured)
            assertFalse(authRepo.capabilities.isSignInSupported)
            assertFalse(authRepo.capabilities.isEmailAuthSupported)
            assertFalse(authRepo.capabilities.isCloudSyncSupported)
            assertEquals(AccountState.SignedOut, authRepo.accountState.value)
            assertTrue(authRepo.signInWithGoogle().isFailure)
            assertEquals(DeleteAccountResult.Success, authRepo.deleteAccount { Result.success(Unit) })

            val database =
                Room
                    .inMemoryDatabaseBuilder(context, SpoolLedgerDatabase::class.java)
                    .allowMainThreadQueries()
                    .build()
            val prefsStore =
                PreferenceDataStoreFactory.create(scope = backgroundScope) {
                    File(Files.createTempDirectory("ds-foss-prefs").toFile(), "prefs.preferences_pb")
                }
            val entStore =
                PreferenceDataStoreFactory.create(scope = backgroundScope) {
                    File(Files.createTempDirectory("ds-foss-ent").toFile(), "ent.preferences_pb")
                }
            try {
                val syncRepo =
                    PlatformCloudSyncRepository(
                        context = context,
                        spoolRepository = SpoolRepository(database),
                        preferencesRepository = AppPreferencesRepository(prefsStore),
                        entitlementRepository = LocalPreviewEntitlementRepository(entStore, backgroundScope),
                    )
                assertFalse(syncRepo.isCloudSyncSupported)
                assertTrue(syncRepo.syncNow("any-uid").isFailure)
            } finally {
                database.close()
            }
        }
}
