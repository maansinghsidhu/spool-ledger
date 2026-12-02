package io.appfactory.spoolledger.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SpoolDao {
    @Query("SELECT * FROM spools ORDER BY updatedAtEpochMs DESC, id DESC")
    fun observeAll(): Flow<List<SpoolEntity>>

    @Query("SELECT * FROM spools ORDER BY remainingGrams ASC")
    suspend fun getAllSnapshot(): List<SpoolEntity>

    @Query("SELECT * FROM spools WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SpoolEntity?

    @Query("SELECT COUNT(*) FROM spools")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SpoolEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<SpoolEntity>)

    @Update
    suspend fun update(entity: SpoolEntity)

    @Query("DELETE FROM spools WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface PrintJobDao {
    @Query("SELECT * FROM print_jobs ORDER BY loggedAtEpochMs DESC LIMIT 50")
    fun observeRecent(): Flow<List<PrintJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PrintJobEntity): Long
}

@Dao
interface SavedQuoteDao {
    @Query("SELECT * FROM saved_quotes ORDER BY createdAtEpochMs DESC LIMIT 50")
    fun observeRecent(): Flow<List<SavedQuoteEntity>>

    @Query("SELECT * FROM saved_quotes ORDER BY createdAtEpochMs DESC LIMIT 1")
    suspend fun getLatest(): SavedQuoteEntity?

    @Query("SELECT * FROM saved_quotes ORDER BY createdAtEpochMs DESC")
    suspend fun getAllSnapshot(): List<SavedQuoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedQuoteEntity): Long

    @Query("DELETE FROM saved_quotes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface DryingLogDao {
    @Query("SELECT * FROM drying_logs ORDER BY loggedAtEpochMs DESC LIMIT 50")
    fun observeRecent(): Flow<List<DryingLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DryingLogEntity): Long
}
