package io.appfactory.spoolledger.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.appfactory.spoolledger.domain.DryingLogEntry
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.PrintJobRecord
import io.appfactory.spoolledger.domain.SavedQuote

@Entity(tableName = "spools")
data class SpoolEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val brand: String,
    val name: String,
    val material: String,
    val colorName: String,
    val colorHex: Long,
    val diameterMm: Double,
    val initialNetGrams: Double,
    val remainingGrams: Double,
    val emptySpoolTareGrams: Double,
    val purchasePrice: Double,
    val nozzleTempC: Int,
    val bedTempC: Int,
    val storageHumidityPct: Int,
    val lastDriedEpochMs: Long,
    val notes: String,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): FilamentSpool =
        FilamentSpool(
            id = id,
            brand = brand,
            name = name,
            material = FilamentMaterial.fromNameOrDefault(material),
            colorName = colorName,
            colorHex = colorHex,
            diameterMm = diameterMm,
            initialNetGrams = initialNetGrams,
            remainingGrams = remainingGrams,
            emptySpoolTareGrams = emptySpoolTareGrams,
            purchasePrice = purchasePrice,
            nozzleTempC = nozzleTempC,
            bedTempC = bedTempC,
            storageHumidityPct = storageHumidityPct,
            lastDriedEpochMs = lastDriedEpochMs,
            notes = notes,
            updatedAtEpochMs = updatedAtEpochMs,
        )
}

fun FilamentSpool.toEntity(): SpoolEntity =
    SpoolEntity(
        id = id,
        brand = brand,
        name = name,
        material = material.name,
        colorName = colorName,
        colorHex = colorHex,
        diameterMm = diameterMm,
        initialNetGrams = initialNetGrams,
        remainingGrams = remainingGrams,
        emptySpoolTareGrams = emptySpoolTareGrams,
        purchasePrice = purchasePrice,
        nozzleTempC = nozzleTempC,
        bedTempC = bedTempC,
        storageHumidityPct = storageHumidityPct,
        lastDriedEpochMs = lastDriedEpochMs,
        notes = notes,
        updatedAtEpochMs = updatedAtEpochMs,
    )

@Entity(tableName = "print_jobs")
data class PrintJobEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val spoolId: Long,
    val spoolLabel: String,
    val jobName: String,
    val gramsUsed: Double,
    val durationHours: Double,
    val estimatedCost: Double,
    val loggedAtEpochMs: Long,
) {
    fun toDomain(): PrintJobRecord =
        PrintJobRecord(
            id = id,
            spoolId = spoolId,
            spoolLabel = spoolLabel,
            jobName = jobName,
            gramsUsed = gramsUsed,
            durationHours = durationHours,
            estimatedCost = estimatedCost,
            loggedAtEpochMs = loggedAtEpochMs,
        )
}

fun PrintJobRecord.toEntity(): PrintJobEntity =
    PrintJobEntity(
        id = id,
        spoolId = spoolId,
        spoolLabel = spoolLabel,
        jobName = jobName,
        gramsUsed = gramsUsed,
        durationHours = durationHours,
        estimatedCost = estimatedCost,
        loggedAtEpochMs = loggedAtEpochMs,
    )

@Entity(tableName = "saved_quotes")
data class SavedQuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val jobName: String,
    val customerName: String,
    val materialSummary: String,
    val totalGrams: Double,
    val durationHours: Double,
    val baseProductionCost: Double,
    val suggestedPrice: Double,
    val marginPercent: Double,
    val commercialMode: Boolean,
    val createdAtEpochMs: Long,
) {
    fun toDomain(): SavedQuote =
        SavedQuote(
            id = id,
            jobName = jobName,
            customerName = customerName,
            materialSummary = materialSummary,
            totalGrams = totalGrams,
            durationHours = durationHours,
            baseProductionCost = baseProductionCost,
            suggestedPrice = suggestedPrice,
            marginPercent = marginPercent,
            commercialMode = commercialMode,
            createdAtEpochMs = createdAtEpochMs,
        )
}

fun SavedQuote.toEntity(): SavedQuoteEntity =
    SavedQuoteEntity(
        id = id,
        jobName = jobName,
        customerName = customerName,
        materialSummary = materialSummary,
        totalGrams = totalGrams,
        durationHours = durationHours,
        baseProductionCost = baseProductionCost,
        suggestedPrice = suggestedPrice,
        marginPercent = marginPercent,
        commercialMode = commercialMode,
        createdAtEpochMs = createdAtEpochMs,
    )

@Entity(tableName = "drying_logs")
data class DryingLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val spoolId: Long,
    val spoolLabel: String,
    val material: String,
    val dryingTempC: Int,
    val durationHours: Double,
    val storageHumidityPct: Int,
    val notes: String,
    val loggedAtEpochMs: Long,
) {
    fun toDomain(): DryingLogEntry =
        DryingLogEntry(
            id = id,
            spoolId = spoolId,
            spoolLabel = spoolLabel,
            material = FilamentMaterial.fromNameOrDefault(material),
            dryingTempC = dryingTempC,
            durationHours = durationHours,
            storageHumidityPct = storageHumidityPct,
            notes = notes,
            loggedAtEpochMs = loggedAtEpochMs,
        )
}

fun DryingLogEntry.toEntity(): DryingLogEntity =
    DryingLogEntity(
        id = id,
        spoolId = spoolId,
        spoolLabel = spoolLabel,
        material = material.name,
        dryingTempC = dryingTempC,
        durationHours = durationHours,
        storageHumidityPct = storageHumidityPct,
        notes = notes,
        loggedAtEpochMs = loggedAtEpochMs,
    )
