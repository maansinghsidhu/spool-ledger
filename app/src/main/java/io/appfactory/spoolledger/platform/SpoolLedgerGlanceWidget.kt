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
import io.appfactory.spoolledger.data.SpoolLedgerDatabase
import io.appfactory.spoolledger.domain.FilamentPhysicsEngine
import java.util.Locale

private data class WidgetSummary(
    val totalSpools: Int,
    val lowSpoolCount: Int,
    val lowestSpoolLine: String,
    val lastQuoteLine: String,
)

class SpoolLedgerGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val summary = loadSummary(context)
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
                "${lowest.brand} ${lowest.colorName}: ${lowest.remainingGrams.toInt()} g"
            } else {
                "Tap to add your first spool"
            }
        val latestQuote = db.savedQuoteDao().getLatest()
        val quoteLine =
            if (latestQuote != null) {
                val price = String.format(Locale.US, "$%.2f", latestQuote.suggestedPrice)
                "${latestQuote.jobName} · $price"
            } else {
                "No saved quotes yet"
            }
        return WidgetSummary(
            totalSpools = spools.size,
            lowSpoolCount = lowSpools.size,
            lowestSpoolLine = lowestLine,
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
                    text = "SpoolLedger",
                    style =
                        TextStyle(
                            color = ColorProvider(Color(0xFFFB923C)),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = "${summary.totalSpools} spools · ${summary.lowSpoolCount} low",
                    style =
                        TextStyle(
                            color = ColorProvider(Color(0xFFA6AFBD)),
                            fontSize = 11.sp,
                        ),
                )
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = "LOWEST SPOOL",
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
                text = "LAST QUOTE",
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
