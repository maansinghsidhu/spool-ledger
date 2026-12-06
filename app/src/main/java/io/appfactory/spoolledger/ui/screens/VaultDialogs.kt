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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentPhysicsEngine
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.ui.components.MetricChip
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.theme.SpoolSwatchPresets
import io.appfactory.spoolledger.ui.theme.swatchLabelRes
import java.util.Locale

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AddEditSpoolDialog(
    initialSpool: FilamentSpool?,
    onDismiss: () -> Unit,
    onSave: (FilamentSpool) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
) {
    var form by rememberSaveable(stateSaver = SpoolFormSaver) {
        mutableStateOf(initialFormValues(initialSpool))
    }
    val defaultBrand = stringResource(R.string.dialog_default_brand)
    val swatchDisplayName = stringResource(swatchLabelRes(form.colorName))

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp).semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text =
                stringResource(
                    if (initialSpool == null) R.string.dialog_add_spool_title else R.string.dialog_edit_spool_title,
                ),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SpoolIdentityFields(
                    brand = form.brand,
                    name = form.name,
                    material = form.material,
                    onBrandChange = { form = form.copy(brand = it) },
                    onNameChange = { form = form.copy(name = it) },
                    onMaterialSelect = { form = form.copy(material = it) },
                )
                Text(
                    stringResource(R.string.dialog_color_swatch_label, swatchDisplayName),
                    style = MaterialTheme.typography.labelLarge,
                )
                SwatchColorRow(
                    selectedHex = form.colorHex,
                    onSelect = { presetHex, presetName ->
                        form = form.copy(colorHex = presetHex, colorName = presetName)
                    },
                )
                SpoolMetricsInputs(
                    form = form,
                    onFormChange = { form = it },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(buildSpoolFromForm(initialSpool, form, defaultBrand)) },
                modifier = Modifier.testTag(TestTags.BTN_SAVE_SPOOL),
            ) {
                Text(stringResource(R.string.dialog_btn_save_spool))
            }
        },
        dismissButton = {
            Row {
                if (initialSpool != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(initialSpool.id) },
                        modifier = Modifier.testTag(TestTags.BTN_DELETE_SPOOL),
                    ) {
                        Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag(TestTags.BTN_CANCEL_SPOOL_DIALOG),
                ) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

private fun initialFormValues(initialSpool: FilamentSpool?): SpoolFormValues =
    SpoolFormValues(
        brand = initialSpool?.brand.orEmpty(),
        name = initialSpool?.name.orEmpty(),
        material = initialSpool?.material ?: FilamentMaterial.PLA,
        colorName = initialSpool?.colorName ?: SpoolSwatchPresets.first().name,
        colorHex = initialSpool?.colorHex ?: SpoolSwatchPresets.first().hex,
        diameterMm = (initialSpool?.diameterMm ?: FilamentPhysicsEngine.DIAMETER_175_MM).toString(),
        remainingGrams = (initialSpool?.remainingGrams ?: 1000.0).toInt().toString(),
        initialGrams = (initialSpool?.initialNetGrams ?: 1000.0).toInt().toString(),
        tareGrams = (initialSpool?.emptySpoolTareGrams ?: 200.0).toInt().toString(),
        price = String.format(Locale.US, "%.2f", initialSpool?.purchasePrice ?: 24.99),
        humidity = (initialSpool?.storageHumidityPct ?: 30).toString(),
    )

private val SpoolFormSaver =
    androidx.compose.runtime.saveable.listSaver<SpoolFormValues, Any>(
        save = {
            listOf(
                it.brand,
                it.name,
                it.material.name,
                it.colorName,
                it.colorHex,
                it.diameterMm,
                it.remainingGrams,
                it.initialGrams,
                it.tareGrams,
                it.price,
                it.humidity,
            )
        },
        restore = { list ->
            SpoolFormValues(
                brand = list[0] as String,
                name = list[1] as String,
                material = FilamentMaterial.fromNameOrDefault(list[2] as String),
                colorName = list[3] as String,
                colorHex = list[4] as Long,
                diameterMm = list[5] as String,
                remainingGrams = list[6] as String,
                initialGrams = list[7] as String,
                tareGrams = list[8] as String,
                price = list[9] as String,
                humidity = list[10] as String,
            )
        },
    )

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

private fun safeDouble(
    raw: String,
    fallback: Double,
): Double {
    val parsed = raw.toDoubleOrNull()
    return if (parsed != null && parsed.isFinite()) parsed else fallback
}

private fun buildSpoolFromForm(
    initialSpool: FilamentSpool?,
    form: SpoolFormValues,
    defaultBrand: String,
): FilamentSpool {
    val safeInitial = safeDouble(form.initialGrams, 1000.0).coerceIn(50.0, 50_000.0)
    val safeRem = safeDouble(form.remainingGrams, safeInitial).coerceIn(0.0, 50_000.0)
    return FilamentSpool(
        id = initialSpool?.id ?: 0L,
        brand = form.brand.trim().ifEmpty { defaultBrand },
        name = form.name.trim().ifEmpty { "${form.material.displayName} ${form.colorName}" },
        material = form.material,
        colorName = form.colorName,
        colorHex = form.colorHex,
        diameterMm = safeDouble(form.diameterMm, 1.75).coerceIn(1.0, 3.2),
        initialNetGrams = safeInitial,
        remainingGrams = safeRem,
        emptySpoolTareGrams = safeDouble(form.tareGrams, 200.0).coerceIn(0.0, 5_000.0),
        purchasePrice = safeDouble(form.price, 24.99).coerceIn(0.0, 5_000.0),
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
        label = { Text(stringResource(R.string.dialog_label_brand)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_SPOOL_BRAND),
    )
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.dialog_label_spool_name)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_SPOOL_NAME),
    )
    Text(stringResource(R.string.dialog_label_material), style = MaterialTheme.typography.labelLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilamentMaterial.entries.forEach { mat ->
            FilterChip(
                selected = material == mat,
                onClick = { onMaterialSelect(mat) },
                label = { Text(stringResource(mat.displayNameRes)) },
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
            val presetLabel = stringResource(preset.labelRes)
            Box(
                modifier =
                Modifier
                    .size(48.dp)
                    .semantics {
                        contentDescription = presetLabel
                        selected = isSelected
                    }
                    .clickable { onSelect(preset.hex, preset.name) },
                contentAlignment = Alignment.Center,
            ) {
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
                        ),
                )
            }
        }
    }
}

@Composable
private fun SpoolMetricsInputs(
    form: SpoolFormValues,
    onFormChange: (SpoolFormValues) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = form.remainingGrams,
                onValueChange = { onFormChange(form.copy(remainingGrams = it)) },
                label = { Text(stringResource(R.string.dialog_label_remaining_g)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag(TestTags.INPUT_SPOOL_GRAMS),
            )
            OutlinedTextField(
                value = form.initialGrams,
                onValueChange = { onFormChange(form.copy(initialGrams = it)) },
                label = { Text(stringResource(R.string.dialog_label_net_spool_g)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = form.price,
                onValueChange = { onFormChange(form.copy(price = it)) },
                label = { Text(stringResource(R.string.dialog_label_price_usd)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f).testTag(TestTags.INPUT_SPOOL_PRICE),
            )
            OutlinedTextField(
                value = form.tareGrams,
                onValueChange = { onFormChange(form.copy(tareGrams = it)) },
                label = { Text(stringResource(R.string.dialog_label_empty_tare_g)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = form.diameterMm,
                onValueChange = { onFormChange(form.copy(diameterMm = it)) },
                label = { Text(stringResource(R.string.dialog_label_dia_mm)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = form.humidity,
                onValueChange = { onFormChange(form.copy(humidity = it)) },
                label = { Text(stringResource(R.string.dialog_label_humidity_pct)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeductPrintDialog(
    spool: FilamentSpool,
    onDismiss: () -> Unit,
    onConfirm: (jobName: String, gramsUsed: Double, durationHours: Double, estimatedCost: Double) -> Unit,
) {
    val defaultJobName = stringResource(R.string.dialog_deduct_default_job)
    val fallbackJobName = stringResource(R.string.dialog_deduct_fallback_job)
    var jobName by rememberSaveable { mutableStateOf(defaultJobName) }
    var gramsText by rememberSaveable { mutableStateOf("45") }
    var hoursText by rememberSaveable { mutableStateOf("2.0") }

    val grams = safeDouble(gramsText, 0.0).coerceAtLeast(0.0)
    val estMaterialCost = (grams / 1000.0) * spool.costPerKg
    val afterGrams = (spool.remainingGrams - grams).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp).semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_deduct_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text =
                    stringResource(
                        R.string.dialog_deduct_spool_left,
                        spool.brand,
                        spool.colorName,
                        spool.remainingGrams.toInt(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = jobName,
                    onValueChange = { jobName = it },
                    label = { Text(stringResource(R.string.dialog_deduct_label_job)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_DEDUCT_JOB),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = gramsText,
                        onValueChange = { gramsText = it },
                        label = { Text(stringResource(R.string.dialog_deduct_label_grams)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag(TestTags.INPUT_DEDUCT_GRAMS),
                    )
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it },
                        label = { Text(stringResource(R.string.dialog_deduct_label_hours)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                DeductMetricsPreviewRow(afterGrams = afterGrams, estMaterialCost = estMaterialCost)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hrs = safeDouble(hoursText, 0.0)
                    onConfirm(jobName.trim().ifEmpty { fallbackJobName }, grams, hrs, estMaterialCost)
                },
                modifier = Modifier.testTag(TestTags.BTN_CONFIRM_DEDUCT),
            ) { Text(stringResource(R.string.dialog_deduct_btn_confirm)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun DeductMetricsPreviewRow(
    afterGrams: Double,
    estMaterialCost: Double,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricChip(
            label = stringResource(R.string.dialog_deduct_after_print),
            value = stringResource(R.string.dialog_deduct_after_grams_value, afterGrams.toInt()),
            modifier = Modifier.weight(1f),
        )
        MetricChip(
            label = stringResource(R.string.dialog_deduct_filament_cost),
            value = String.format(Locale.US, "$%.2f", estMaterialCost),
            modifier = Modifier.weight(1f),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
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

    val gross = safeDouble(grossText, 0.0)
    val tare = safeDouble(tareText, 0.0)
    val netGrams = FilamentPhysicsEngine.remainingFromScale(gross, tare)
    val meters = FilamentPhysicsEngine.gramsToMeters(netGrams, spool.diameterMm, spool.material)

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp).semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_scale_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.dialog_scale_body, spool.brand, spool.colorName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = grossText,
                    onValueChange = { grossText = it },
                    label = { Text(stringResource(R.string.dialog_scale_label_gross)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_SCALE_GROSS),
                )
                OutlinedTextField(
                    value = tareText,
                    onValueChange = { tareText = it },
                    label = { Text(stringResource(R.string.dialog_scale_label_tare)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_SCALE_TARE),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricChip(
                        label = stringResource(R.string.dialog_scale_net_filament),
                        value = stringResource(R.string.dialog_deduct_after_grams_value, netGrams.toInt()),
                        modifier = Modifier.weight(1f),
                    )
                    MetricChip(
                        label = stringResource(R.string.dialog_scale_remaining_len),
                        value = stringResource(R.string.dialog_scale_remaining_m_value, meters),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(netGrams) },
                modifier = Modifier.testTag(TestTags.BTN_APPLY_SCALE),
            ) {
                Text(stringResource(R.string.dialog_scale_btn_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
