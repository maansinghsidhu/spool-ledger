package io.appfactory.spoolledger.data

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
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
        studioName: String,
        customerName: String,
        input: PrintCostInput,
        breakdown: PrintCostBreakdown,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("# $studioName — 3D Print Quote")
        sb.appendLine()
        sb.appendLine("- **Job**: ${input.jobName}")
        if (customerName.isNotBlank()) {
            sb.appendLine("- **Customer**: $customerName")
        }
        val materials =
            input.allocations.joinToString(", ") {
                "${it.spoolName} (${it.material.displayName}, ${it.gramsUsed.toInt()} g)"
            }
        sb.appendLine("- **Filament**: $materials")
        sb.appendLine("- **Estimated Print Time**: ${fmt(input.printDurationHours)} hrs")
        sb.appendLine()
        sb.appendLine("## Cost Breakdown")
        sb.appendLine("| Line Item | Amount |")
        sb.appendLine("|---|---|")
        sb.appendLine("| Material (${breakdown.totalGrams.toInt()} g) | \$${fmt(breakdown.materialCost)} |")
        sb.appendLine("| Electricity (${breakdown.electricityKwh} kWh) | \$${fmt(breakdown.electricityCost)} |")
        sb.appendLine(
            "| Failure Buffer (${input.failureBufferPercent.toInt()}%) | " +
                "\$${fmt(breakdown.failureAllowanceCost)} |",
        )
        if (input.commercialMode) {
            sb.appendLine("| Machine Depreciation | \$${fmt(breakdown.depreciationCost)} |")
            sb.appendLine("| Post-Processing Labor | \$${fmt(breakdown.laborCost)} |")
            if (breakdown.extrasCost > 0.0) {
                sb.appendLine("| Hardware & Packaging | \$${fmt(breakdown.extrasCost)} |")
            }
            sb.appendLine("| Platform / Payment Fees | \$${fmt(breakdown.platformFeeCost)} |")
            sb.appendLine("| **Quoted Unit Price** | **\$${fmt(breakdown.suggestedUnitPrice)}** |")
        } else {
            sb.appendLine("| **True Base Cost** | **\$${fmt(breakdown.baseProductionCost)}** |")
        }

        if (breakdown.batchMatrix.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("## Batch Volume Pricing")
            sb.appendLine("| Qty | Discount | Unit Price | Batch Total |")
            sb.appendLine("|---|---|---|---|")
            breakdown.batchMatrix.forEach { row ->
                sb.appendLine(
                    "| ${row.quantity} | ${row.discountPercent}% | " +
                        "\$${fmt(row.unitPrice)} | \$${fmt(row.totalPrice)} |",
                )
            }
        }
        sb.appendLine()
        sb.appendLine("_Generated offline with SpoolLedger_")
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
        canvas.drawText("3D PRINT PRODUCTION QUOTE", 44f, y, accentPaint)
        y += 28f
        canvas.drawText("Job: ${input.jobName}", 44f, y, bodyPaint)
        y += 18f
        if (customerName.isNotBlank()) {
            canvas.drawText("Customer: $customerName", 44f, y, bodyPaint)
            y += 18f
        }
        canvas.drawText(
            "Filament: ${breakdown.totalGrams.toInt()} g  |  Duration: ${fmt(input.printDurationHours)} hrs",
            44f,
            y,
            bodyPaint,
        )
        y += 30f

        val lines = buildPdfLines(input, breakdown)
        lines.forEach { (label, amount) ->
            canvas.drawText(label, 44f, y, bodyPaint)
            canvas.drawText(amount, 420f, y, monoPaint)
            y += 22f
        }

        if (breakdown.batchMatrix.isNotEmpty()) {
            y += 18f
            canvas.drawText("BATCH VOLUME TIERS", 44f, y, accentPaint)
            y += 22f
            breakdown.batchMatrix.forEach { row ->
                val text =
                    "${row.quantity} units (${row.discountPercent}% off): " +
                        "\$${fmt(row.unitPrice)}/ea  ->  \$${fmt(row.totalPrice)}"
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
        input: PrintCostInput,
        breakdown: PrintCostBreakdown,
    ): List<Pair<String, String>> =
        buildList {
            add("Material Cost" to "\$${fmt(breakdown.materialCost)}")
            add("Electricity (${breakdown.electricityKwh} kWh)" to "\$${fmt(breakdown.electricityCost)}")
            add("Failure Buffer" to "\$${fmt(breakdown.failureAllowanceCost)}")
            if (input.commercialMode) {
                add("Printer Depreciation" to "\$${fmt(breakdown.depreciationCost)}")
                add("Post-Processing Labor" to "\$${fmt(breakdown.laborCost)}")
                add("Hardware & Packaging" to "\$${fmt(breakdown.extrasCost)}")
                add("Marketplace Fees" to "\$${fmt(breakdown.platformFeeCost)}")
                add("QUOTED UNIT PRICE" to "\$${fmt(breakdown.suggestedUnitPrice)}")
            } else {
                add("TOTAL BASE COST" to "\$${fmt(breakdown.baseProductionCost)}")
            }
        }

    private fun fmt(value: Double): String = String.format(Locale.US, "%.2f", value)
}
