package io.appfactory.spoolledger.platform

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import io.appfactory.spoolledger.MainActivity
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import io.appfactory.spoolledger.domain.FilamentPhysicsEngine
import kotlinx.coroutines.CancellationException

private data class WidgetSummary(
    val title: String,
    val countsLine: String,
    val lowestHeader: String,
    val lowestSpoolLine: String,
    val lastQuoteHeader: String,
    val lastQuoteLine: String,
)

class SpoolLedgerGlanceWidget : GlanceAppWidget() {
    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                SpoolLedgerGlanceWidget().updateAll(context.applicationContext)
            }.onFailure { err ->
                if (err is CancellationException) throw err
            }
        }
    }

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val summary = loadSummary(AppLocaleManager.wrapContext(context))
        provideContent {
            GlanceTheme {
                WidgetContent(summary)
            }
        }
    }

    private suspend fun loadSummary(context: Context): WidgetSummary {
        val db = SpoolLedgerDatabase.getInstance(context)
        val spools = db.spoolDao().getAllSnapshot()
        val lowSpools = spools.filter { FilamentPhysicsEngine.isLowSpool(it.remainingGrams) }
        val lowest = spools.firstOrNull()
        val lowestLine =
            if (lowest != null) {
                context.getString(
                    R.string.widget_spool_grams_format,
                    lowest.brand,
                    lowest.colorName,
                    lowest.remainingGrams.toInt(),
                )
            } else {
                context.getString(R.string.widget_empty_spool)
            }
        val latestQuote = db.savedQuoteDao().getLatest()
        val quoteLine =
            if (latestQuote != null) {
                context.getString(R.string.widget_quote_line_format, latestQuote.jobName, latestQuote.suggestedPrice)
            } else {
                context.getString(R.string.widget_empty_quote)
            }
        return WidgetSummary(
            title = context.getString(R.string.app_name),
            countsLine = context.getString(R.string.widget_summary_counts, spools.size, lowSpools.size),
            lowestHeader = context.getString(R.string.widget_lowest_spool_header),
            lowestSpoolLine = lowestLine,
            lastQuoteHeader = context.getString(R.string.widget_last_quote_header),
            lastQuoteLine = quoteLine,
        )
    }

    @Composable
    private fun WidgetContent(summary: WidgetSummary) {
        Column(
            modifier =
            GlanceModifier
                .fillMaxSize()
                .cornerRadius(16.dp)
                .background(ColorProvider(Color(0xFF141619)))
                .clickable(actionStartActivity<MainActivity>())
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = summary.title,
                    style =
                    TextStyle(
                        color = ColorProvider(Color(0xFFFB923C)),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = summary.countsLine,
                    style =
                    TextStyle(
                        color = ColorProvider(Color(0xFFA6AFBD)),
                        fontSize = 11.sp,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = summary.lowestHeader,
                style =
                TextStyle(
                    color = ColorProvider(Color(0xFFA78BFA)),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = summary.lowestSpoolLine,
                style = TextStyle(color = ColorProvider(Color(0xFFF1F3F6)), fontSize = 13.sp),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = summary.lastQuoteHeader,
                style =
                TextStyle(
                    color = ColorProvider(Color(0xFF34D399)),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = summary.lastQuoteLine,
                style = TextStyle(color = ColorProvider(Color(0xFFF1F3F6)), fontSize = 12.sp),
                maxLines = 1,
            )
        }
    }
}

class SpoolLedgerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SpoolLedgerGlanceWidget()
}
