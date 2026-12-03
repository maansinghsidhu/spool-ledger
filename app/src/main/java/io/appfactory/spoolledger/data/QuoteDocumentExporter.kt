package io.appfactory.spoolledger.data

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.PrintCostBreakdown
import io.appfactory.spoolledger.domain.PrintCostInput
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * Exports customer-ready Markdown invoices and branded PDF quotes locally (zero cloud calls).
 */
object QuoteDocumentExporter {
    fun buildMarkdownQuote(
        context: Context,
        studioName: String,
        customerName: String,
        input: PrintCostInput,
        breakdown: PrintCostBreakdown,
    ): String {
        val sb = StringBuilder()
        sb.appendLine(context.getString(R.string.export_md_title, studioName))
        sb.appendLine()
        sb.appendLine(context.getString(R.string.export_md_job, input.jobName))
        if (customerName.isNotBlank()) {
            sb.appendLine(context.getString(R.string.export_md_customer, customerName))
        }
        val materials =
            input.allocations.joinToString(", ") {
                val matName = context.getString(it.material.displayNameRes)
                "${it.spoolName} ($matName, ${it.gramsUsed.toInt()} g)"
            }
        sb.appendLine(context.getString(R.string.export_md_filament, materials))
        sb.appendLine(context.getString(R.string.export_md_duration, fmt(input.printDurationHours)))
        sb.appendLine()
        sb.appendLine(context.getString(R.string.export_md_cost_header))
        sb.appendLine(context.getString(R.string.export_md_table_header))
        sb.appendLine("|---|---|")
        sb.appendLine(
            context.getString(
                R.string.export_md_row_material,
                breakdown.totalGrams.toInt(),
                fmt(breakdown.materialCost),
            ),
        )
        sb.appendLine(
            context.getString(
                R.string.export_md_row_electricity,
                breakdown.electricityKwh.toString(),
                fmt(breakdown.electricityCost),
            ),
        )
        sb.appendLine(
            context.getString(
                R.string.export_md_row_failure,
                input.failureBufferPercent.toInt(),
                fmt(breakdown.failureAllowanceCost),
            ),
        )
        if (input.commercialMode) {
            sb.appendLine(context.getString(R.string.export_md_row_depreciation, fmt(breakdown.depreciationCost)))
            sb.appendLine(context.getString(R.string.export_md_row_labor, fmt(breakdown.laborCost)))
            if (breakdown.extrasCost > 0.0) {
                sb.appendLine(context.getString(R.string.export_md_row_extras, fmt(breakdown.extrasCost)))
            }
            sb.appendLine(context.getString(R.string.export_md_row_fees, fmt(breakdown.platformFeeCost)))
            sb.appendLine(context.getString(R.string.export_md_row_quoted_price, fmt(breakdown.suggestedUnitPrice)))
        } else {
            sb.appendLine(context.getString(R.string.export_md_row_base_cost, fmt(breakdown.baseProductionCost)))
        }

        if (breakdown.batchMatrix.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(context.getString(R.string.export_md_batch_header))
            sb.appendLine(context.getString(R.string.export_md_batch_table_header))
            sb.appendLine("|---|---|---|---|")
            breakdown.batchMatrix.forEach { row ->
                sb.appendLine(
                    context.getString(
                        R.string.export_md_batch_row,
                        row.quantity,
                        row.discountPercent,
                        fmt(row.unitPrice),
                        fmt(row.totalPrice),
                    ),
                )
            }
        }
        sb.appendLine()
        sb.appendLine(context.getString(R.string.export_md_footer))
        return sb.toString()
    }

    fun writeQuotePdf(
        context: Context,
        studioName: String,
        customerName: String,
        input: PrintCostInput,
        breakdown: PrintCostBreakdown,
    ): Uri {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint =
            Paint().apply {
                color = Color.parseColor("#141619")
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        val accentPaint =
            Paint().apply {
                color = Color.parseColor("#EA580C")
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        val bodyPaint =
            Paint().apply {
                color = Color.parseColor("#1F2937")
                textSize = 12f
            }
        val monoPaint =
            Paint().apply {
                color = Color.parseColor("#141619")
                textSize = 12f
                typeface = Typeface.MONOSPACE
            }

        var y = 56f
        canvas.drawText(studioName, 44f, y, titlePaint)
        y += 22f
        canvas.drawText(context.getString(R.string.export_pdf_subtitle), 44f, y, accentPaint)
        y += 28f
        canvas.drawText(context.getString(R.string.export_pdf_job, input.jobName), 44f, y, bodyPaint)
        y += 18f
        if (customerName.isNotBlank()) {
            canvas.drawText(context.getString(R.string.export_pdf_customer, customerName), 44f, y, bodyPaint)
            y += 18f
        }
        canvas.drawText(
            context.getString(R.string.export_pdf_summary, breakdown.totalGrams.toInt(), fmt(input.printDurationHours)),
            44f,
            y,
            bodyPaint,
        )
        y += 30f

        val lines = buildPdfLines(context, input, breakdown)
        lines.forEach { (label, amount) ->
            canvas.drawText(label, 44f, y, bodyPaint)
            canvas.drawText(amount, 420f, y, monoPaint)
            y += 22f
        }

        if (breakdown.batchMatrix.isNotEmpty()) {
            y += 18f
            canvas.drawText(context.getString(R.string.export_pdf_batch_header), 44f, y, accentPaint)
            y += 22f
            breakdown.batchMatrix.forEach { row ->
                val text =
                    context.getString(
                        R.string.export_pdf_batch_row,
                        row.quantity,
                        row.discountPercent,
                        fmt(row.unitPrice),
                        fmt(row.totalPrice),
                    )
                canvas.drawText(text, 44f, y, monoPaint)
                y += 20f
            }
        }

        doc.finishPage(page)
        val outDir = File(context.cacheDir, "quotes").apply { mkdirs() }
        val safeFile = File(outDir, "spoolledger-quote-${System.currentTimeMillis()}.pdf")
        FileOutputStream(safeFile).use { doc.writeTo(it) }
        doc.close()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", safeFile)
    }

    private fun buildPdfLines(
        context: Context,
        input: PrintCostInput,
        breakdown: PrintCostBreakdown,
    ): List<Pair<String, String>> =
        buildList {
            add(context.getString(R.string.export_pdf_line_material) to "\$${fmt(breakdown.materialCost)}")
            add(
                context.getString(R.string.export_pdf_line_electricity, breakdown.electricityKwh.toString()) to
                    "\$${fmt(breakdown.electricityCost)}",
            )
            add(context.getString(R.string.export_pdf_line_failure) to "\$${fmt(breakdown.failureAllowanceCost)}")
            if (input.commercialMode) {
                add(context.getString(R.string.export_pdf_line_depreciation) to "\$${fmt(breakdown.depreciationCost)}")
                add(context.getString(R.string.export_pdf_line_labor) to "\$${fmt(breakdown.laborCost)}")
                add(context.getString(R.string.export_pdf_line_extras) to "\$${fmt(breakdown.extrasCost)}")
                add(context.getString(R.string.export_pdf_line_fees) to "\$${fmt(breakdown.platformFeeCost)}")
                add(context.getString(R.string.export_pdf_line_quoted) to "\$${fmt(breakdown.suggestedUnitPrice)}")
            } else {
                add(context.getString(R.string.export_pdf_line_base) to "\$${fmt(breakdown.baseProductionCost)}")
            }
        }

    private fun fmt(value: Double): String = String.format(Locale.US, "%.2f", value)
}
