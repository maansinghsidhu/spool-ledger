package io.appfactory.spoolledger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.ui.theme.SpoolMonoMedium

object TestTags {
    const val NAV_VAULT = "nav_vault"
    const val NAV_QUOTE = "nav_quote"
    const val NAV_DRY_AI = "nav_dry_ai"
    const val NAV_SETTINGS = "nav_settings"

    const val FAB_ADD_SPOOL = "fab_add_spool"
    const val INPUT_SPOOL_BRAND = "input_spool_brand"
    const val INPUT_SPOOL_NAME = "input_spool_name"
    const val INPUT_SPOOL_GRAMS = "input_spool_grams"
    const val INPUT_SPOOL_PRICE = "input_spool_price"
    const val BTN_SAVE_SPOOL = "btn_save_spool"

    const val BTN_DEDUCT_FIRST = "btn_deduct_first"
    const val INPUT_DEDUCT_JOB = "input_deduct_job"
    const val INPUT_DEDUCT_GRAMS = "input_deduct_grams"
    const val BTN_CONFIRM_DEDUCT = "btn_confirm_deduct"

    const val INPUT_QUOTE_JOB = "input_quote_job"
    const val INPUT_QUOTE_GRAMS = "input_quote_grams"
    const val INPUT_QUOTE_HOURS = "input_quote_hours"
    const val BTN_SAVE_QUOTE = "btn_save_quote"
    const val SWITCH_COMMERCIAL_MODE = "switch_commercial_mode"
    const val BTN_ADD_MULTISPOOL = "btn_add_multispool"
    const val BTN_SHARE_MARKDOWN = "btn_share_markdown"
    const val BTN_EXPORT_PDF = "btn_export_pdf"

    const val BTN_RUN_AI_ADVISOR = "btn_run_ai_advisor"
    const val AI_ADVISOR_RESULT = "ai_advisor_result"

    const val TOGGLE_TIER_FREE = "toggle_tier_free"
    const val TOGGLE_TIER_PRO = "toggle_tier_pro"
    const val BTN_UNLOCK_PRO_BANNER = "btn_unlock_pro_banner"
    const val BTN_DISMISS_ONBOARDING = "btn_dismiss_onboarding"
}

@Composable
fun ProBadge(
    label: String = "PRO",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun MetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = SpoolMonoMedium,
                color = accentColor ?: MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ColorSwatchDot(
    hexColor: Long,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(Color(hexColor)),
    )
}

@Composable
fun IndustrialCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        content()
    }
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlightValue: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = if (highlightValue) SpoolMonoMedium else MaterialTheme.typography.labelMedium,
            color =
                if (highlightValue) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            maxLines = 1,
        )
    }
}
