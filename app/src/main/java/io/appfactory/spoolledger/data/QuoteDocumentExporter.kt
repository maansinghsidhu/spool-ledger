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
        return try {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            drawQuotePdfPage(
                context = context,
                canvas = page.canvas,
                request = PdfQuoteRequest(studioName, customerName, input, breakdown),
            )
            doc.finishPage(page)
            val outDir = File(context.cacheDir, "quotes").apply { mkdirs() }
            val safeFile = File(outDir, "spoolledger-quote-${System.currentTimeMillis()}.pdf")
            FileOutputStream(safeFile).use { doc.writeTo(it) }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", safeFile)
        } finally {
            doc.close()
        }
    }

    private data class PdfQuoteRequest(
        val studioName: String,
        val customerName: String,
        val input: PrintCostInput,
        val breakdown: PrintCostBreakdown,
    )

    private data class PdfPaints(
        val title: Paint,
        val accent: Paint,
        val body: Paint,
        val mono: Paint,
    )

    private fun createPdfPaints(): PdfPaints =
        PdfPaints(
            title =
            Paint().apply {
                color = Color.parseColor("#141619")
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            },
            accent =
            Paint().apply {
                color = Color.parseColor("#EA580C")
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            },
            body =
            Paint().apply {
                color = Color.parseColor("#1F2937")
                textSize = 12f
            },
            mono =
            Paint().apply {
                color = Color.parseColor("#141619")
                textSize = 12f
                typeface = Typeface.MONOSPACE
            },
        )

    private fun drawQuotePdfPage(
        context: Context,
        canvas: android.graphics.Canvas,
        request: PdfQuoteRequest,
    ) {
        val paints = createPdfPaints()
        val safeStudio = boundSingleLine(request.studioName, MAX_TITLE_CHARS, "Maker Bench Studio")
        val safeJob = boundSingleLine(request.input.jobName, MAX_FIELD_CHARS, "3D Print")
        val safeCustomer = boundSingleLine(request.customerName, MAX_FIELD_CHARS, "")

        var y = 56f
        canvas.drawText(safeStudio, 44f, y, paints.title)
        y += 22f
        canvas.drawText(
            boundSingleLine(context.getString(R.string.export_pdf_subtitle), MAX_LINE_CHARS),
            44f,
            y,
            paints.accent,
        )
        y += 28f
        canvas.drawText(
            boundSingleLine(context.getString(R.string.export_pdf_job, safeJob), MAX_LINE_CHARS),
            44f,
            y,
            paints.body,
        )
        y += 18f
        if (safeCustomer.isNotBlank()) {
            canvas.drawText(
                boundSingleLine(context.getString(R.string.export_pdf_customer, safeCustomer), MAX_LINE_CHARS),
                44f,
                y,
                paints.body,
            )
            y += 18f
        }
        canvas.drawText(
            boundSingleLine(
                context.getString(
                    R.string.export_pdf_summary,
                    request.breakdown.totalGrams.toInt(),
                    fmt(request.input.printDurationHours),
                ),
                MAX_LINE_CHARS,
            ),
            44f,
            y,
            paints.body,
        )
        y += 30f

        buildPdfLines(context, request.input, request.breakdown).forEach { (label, amount) ->
            canvas.drawText(boundSingleLine(label, MAX_LABEL_CHARS), 44f, y, paints.body)
            canvas.drawText(boundSingleLine(amount, MAX_AMOUNT_CHARS), 420f, y, paints.mono)
            y += 22f
        }

        if (request.breakdown.batchMatrix.isNotEmpty()) {
            drawPdfBatchSection(context, canvas, paints, y + 18f, request.breakdown)
        }
    }

    private fun drawPdfBatchSection(
        context: Context,
        canvas: android.graphics.Canvas,
        paints: PdfPaints,
        startY: Float,
        breakdown: PrintCostBreakdown,
    ) {
        var y = startY
        canvas.drawText(
            boundSingleLine(context.getString(R.string.export_pdf_batch_header), MAX_LINE_CHARS),
            44f,
            y,
            paints.accent,
        )
        y += 22f
        breakdown.batchMatrix.forEach { row ->
            val text =
                boundSingleLine(
                    context.getString(
                        R.string.export_pdf_batch_row,
                        row.quantity,
                        row.discountPercent,
                        fmt(row.unitPrice),
                        fmt(row.totalPrice),
                    ),
                    MAX_LINE_CHARS,
                )
            canvas.drawText(text, 44f, y, paints.mono)
            y += 20f
        }
    }

    private const val MAX_TITLE_CHARS = 38
    private const val MAX_FIELD_CHARS = 48
    private const val MAX_LINE_CHARS = 68
    private const val MAX_LABEL_CHARS = 42
    private const val MAX_AMOUNT_CHARS = 18

    private fun boundSingleLine(
        raw: String,
        maxChars: Int,
        fallback: String = "",
    ): String {
        val clean = raw.replace('\n', ' ').replace('\r', ' ').trim().ifEmpty { fallback }
        return if (clean.length > maxChars) "${clean.take(maxChars - 1)}…" else clean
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
