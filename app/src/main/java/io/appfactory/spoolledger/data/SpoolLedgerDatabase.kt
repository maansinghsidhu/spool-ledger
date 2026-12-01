package io.appfactory.spoolledger.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SpoolEntity::class,
        PrintJobEntity::class,
        SavedQuoteEntity::class,
        DryingLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class SpoolLedgerDatabase : RoomDatabase() {
    abstract fun spoolDao(): SpoolDao

    abstract fun printJobDao(): PrintJobDao

    abstract fun savedQuoteDao(): SavedQuoteDao

    abstract fun dryingLogDao(): DryingLogDao

    companion object {
        @Volatile
        private var instance: SpoolLedgerDatabase? = null

        fun getInstance(context: Context): SpoolLedgerDatabase =
            instance ?: synchronized(this) {
                instance ?: Room
                    .databaseBuilder(
                        context.applicationContext,
                        SpoolLedgerDatabase::class.java,
                        "spool_ledger.db",
                    ).build()
                    .also { instance = it }
            }
    }
}
