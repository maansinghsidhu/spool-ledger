package io.appfactory.spoolledger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentPhysicsEngine
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.ui.components.MetricChip
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.theme.SpoolSwatchPresets
import java.util.Locale

@Composable
fun AddEditSpoolDialog(
    initialSpool: FilamentSpool?,
    onDismiss: () -> Unit,
    onSave: (FilamentSpool) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
) {
    var brand by rememberSaveable { mutableStateOf(initialSpool?.brand.orEmpty()) }
    var name by rememberSaveable { mutableStateOf(initialSpool?.name.orEmpty()) }
    var material by rememberSaveable { mutableStateOf(initialSpool?.material ?: FilamentMaterial.PLA) }
    var colorName by rememberSaveable { mutableStateOf(initialSpool?.colorName ?: SpoolSwatchPresets.first().name) }
    var colorHex by rememberSaveable { mutableLongStateOf(initialSpool?.colorHex ?: SpoolSwatchPresets.first().hex) }
    var diameterMm by rememberSaveable {
        mutableStateOf((initialSpool?.diameterMm ?: FilamentPhysicsEngine.DIAMETER_175_MM).toString())
    }
    var remainingGrams by rememberSaveable {
        mutableStateOf((initialSpool?.remainingGrams ?: 1000.0).toInt().toString())
    }
    var initialGrams by rememberSaveable {
        mutableStateOf((initialSpool?.initialNetGrams ?: 1000.0).toInt().toString())
    }
    var tareGrams by rememberSaveable {
        mutableStateOf((initialSpool?.emptySpoolTareGrams ?: 200.0).toInt().toString())
    }
    var price by rememberSaveable {
        mutableStateOf(String.format(Locale.US, "%.2f", initialSpool?.purchasePrice ?: 24.99))
    }
    var humidity by rememberSaveable { mutableStateOf((initialSpool?.storageHumidityPct ?: 30).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialSpool == null) "Add Filament Spool" else "Edit Spool",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SpoolIdentityFields(
                    brand = brand,
                    name = name,
                    material = material,
                    onBrandChange = { brand = it },
                    onNameChange = { name = it },
                    onMaterialSelect = { material = it },
                )
                Text("Color Swatch ($colorName)", style = MaterialTheme.typography.labelLarge)
                SwatchColorRow(
                    selectedHex = colorHex,
                    onSelect = { presetHex, presetName ->
                        colorHex = presetHex
                        colorName = presetName
                    },
                )
                SpoolMetricsInputs(
                    remainingGrams = remainingGrams,
                    initialGrams = initialGrams,
                    price = price,
                    tareGrams = tareGrams,
                    diameterMm = diameterMm,
                    humidity = humidity,
                    onRemainingChange = { remainingGrams = it },
                    onInitialChange = { initialGrams = it },
                    onPriceChange = { price = it },
                    onTareChange = { tareGrams = it },
                    onDiameterChange = { diameterMm = it },
                    onHumidityChange = { humidity = it },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val form =
                        SpoolFormValues(
                            brand = brand,
                            name = name,
                            material = material,
                            colorName = colorName,
                            colorHex = colorHex,
                            diameterMm = diameterMm,
                            remainingGrams = remainingGrams,
                            initialGrams = initialGrams,
                            tareGrams = tareGrams,
                            price = price,
                            humidity = humidity,
                        )
                    onSave(buildSpoolFromForm(initialSpool, form))
                },
                modifier = Modifier.testTag(TestTags.BTN_SAVE_SPOOL),
            ) {
                Text("Save Spool")
            }
        },
        dismissButton = {
            Row {
                if (initialSpool != null && onDelete != null) {
                    TextButton(onClick = { onDelete(initialSpool.id) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

private data class SpoolFormValues(
    val brand: String,
    val name: String,
    val material: FilamentMaterial,
    val colorName: String,
    val colorHex: Long,
    val diameterMm: String,
    val remainingGrams: String,
    val initialGrams: String,
    val tareGrams: String,
    val price: String,
    val humidity: String,
)

private fun buildSpoolFromForm(
    initialSpool: FilamentSpool?,
    form: SpoolFormValues,
): FilamentSpool {
    val safeInitial = form.initialGrams.toDoubleOrNull()?.coerceAtLeast(50.0) ?: 1000.0
    val safeRem = form.remainingGrams.toDoubleOrNull()?.coerceAtLeast(0.0) ?: safeInitial
    return FilamentSpool(
        id = initialSpool?.id ?: 0L,
        brand = form.brand.trim().ifEmpty { "Generic" },
        name = form.name.trim().ifEmpty { "${form.material.displayName} ${form.colorName}" },
        material = form.material,
        colorName = form.colorName,
        colorHex = form.colorHex,
        diameterMm = form.diameterMm.toDoubleOrNull()?.coerceIn(1.0, 3.2) ?: 1.75,
        initialNetGrams = safeInitial,
        remainingGrams = safeRem,
        emptySpoolTareGrams = form.tareGrams.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 200.0,
        purchasePrice = form.price.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 24.99,
        nozzleTempC = initialSpool?.nozzleTempC ?: form.material.defaultNozzleC,
        bedTempC = initialSpool?.bedTempC ?: form.material.defaultBedC,
        storageHumidityPct = form.humidity.toIntOrNull()?.coerceIn(5, 99) ?: 30,
        lastDriedEpochMs = initialSpool?.lastDriedEpochMs ?: 0L,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpoolIdentityFields(
    brand: String,
    name: String,
    material: FilamentMaterial,
    onBrandChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onMaterialSelect: (FilamentMaterial) -> Unit,
) {
    OutlinedTextField(
        value = brand,
        onValueChange = onBrandChange,
        label = { Text("Brand (e.g. Prusament, Polymaker)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_SPOOL_BRAND),
    )
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text("Spool Name / Line") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_SPOOL_NAME),
    )
    Text("Material", style = MaterialTheme.typography.labelLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilamentMaterial.entries.forEach { mat ->
            FilterChip(
                selected = material == mat,
                onClick = { onMaterialSelect(mat) },
                label = { Text(mat.displayName) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SwatchColorRow(
    selectedHex: Long,
    onSelect: (Long, String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SpoolSwatchPresets.forEach { preset ->
            val isSelected = selectedHex == preset.hex
            Box(
                modifier =
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(preset.hex))
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color =
                                if (isSelected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                            shape = CircleShape,
                        ).clickable { onSelect(preset.hex, preset.name) },
            )
        }
    }
}

@Composable
private fun SpoolMetricsInputs(
    remainingGrams: String,
    initialGrams: String,
    price: String,
    tareGrams: String,
    diameterMm: String,
    humidity: String,
    onRemainingChange: (String) -> Unit,
    onInitialChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onTareChange: (String) -> Unit,
    onDiameterChange: (String) -> Unit,
    onHumidityChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = remainingGrams,
                onValueChange = onRemainingChange,
                label = { Text("Remaining (g)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag(TestTags.INPUT_SPOOL_GRAMS),
            )
            OutlinedTextField(
                value = initialGrams,
                onValueChange = onInitialChange,
                label = { Text("Net Spool (g)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = price,
                onValueChange = onPriceChange,
                label = { Text("Price ($)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f).testTag(TestTags.INPUT_SPOOL_PRICE),
            )
            OutlinedTextField(
                value = tareGrams,
                onValueChange = onTareChange,
                label = { Text("Empty Tare (g)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = diameterMm,
                onValueChange = onDiameterChange,
                label = { Text("Dia (mm)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = humidity,
                onValueChange = onHumidityChange,
                label = { Text("Humidity (%)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun DeductPrintDialog(
    spool: FilamentSpool,
    onDismiss: () -> Unit,
    onConfirm: (jobName: String, gramsUsed: Double, durationHours: Double, estimatedCost: Double) -> Unit,
) {
    var jobName by rememberSaveable { mutableStateOf("Bench Bracket") }
    var gramsText by rememberSaveable { mutableStateOf("45") }
    var hoursText by rememberSaveable { mutableStateOf("2.0") }

    val grams = gramsText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val estMaterialCost = (grams / 1000.0) * spool.costPerKg
    val afterGrams = (spool.remainingGrams - grams).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Print & Deduct", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${spool.brand} ${spool.colorName} (${spool.remainingGrams.toInt()} g left)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = jobName,
                    onValueChange = { jobName = it },
                    label = { Text("Print Job Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_DEDUCT_JOB),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = gramsText,
                        onValueChange = { gramsText = it },
                        label = { Text("Grams Used") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag(TestTags.INPUT_DEDUCT_GRAMS),
                    )
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it },
                        label = { Text("Hours") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricChip(
                        label = "AFTER PRINT",
                        value = "${afterGrams.toInt()} g",
                        modifier = Modifier.weight(1f),
                    )
                    MetricChip(
                        label = "FILAMENT COST",
                        value = String.format(Locale.US, "$%.2f", estMaterialCost),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        jobName.trim().ifEmpty { "Print Job" },
                        grams,
                        hoursText.toDoubleOrNull() ?: 0.0,
                        estMaterialCost,
                    )
                },
                modifier = Modifier.testTag(TestTags.BTN_CONFIRM_DEDUCT),
            ) {
                Text("Deduct Grams")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun ScaleWeightDialog(
    spool: FilamentSpool,
    onDismiss: () -> Unit,
    onApply: (newRemainingGrams: Double) -> Unit,
) {
    var grossText by rememberSaveable {
        mutableStateOf((spool.remainingGrams + spool.emptySpoolTareGrams).toInt().toString())
    }
    var tareText by rememberSaveable { mutableStateOf(spool.emptySpoolTareGrams.toInt().toString()) }

    val gross = grossText.toDoubleOrNull() ?: 0.0
    val tare = tareText.toDoubleOrNull() ?: 0.0
    val netGrams = FilamentPhysicsEngine.remainingFromScale(gross, tare)
    val meters = FilamentPhysicsEngine.gramsToMeters(netGrams, spool.diameterMm, spool.material)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scale Weight -> Meters", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Weigh ${spool.brand} ${spool.colorName} on a kitchen scale and subtract empty spool tare.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = grossText,
                    onValueChange = { grossText = it },
                    label = { Text("Gross Scale Weight (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = tareText,
                    onValueChange = { tareText = it },
                    label = { Text("Empty Spool Tare (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricChip(
                        label = "NET FILAMENT",
                        value = "${netGrams.toInt()} g",
                        modifier = Modifier.weight(1f),
                    )
                    MetricChip(
                        label = "REMAINING LEN",
                        value = String.format(Locale.US, "%.1f m", meters),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onApply(netGrams) }) {
                Text("Update Spool")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
