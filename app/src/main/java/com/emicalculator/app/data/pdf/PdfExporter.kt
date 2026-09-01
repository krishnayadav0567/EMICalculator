package com.emicalculator.app.data.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import com.emicalculator.app.domain.model.AmortizationEntry
import com.emicalculator.app.domain.model.EmiResult
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.core.util.Formatters
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

/**
 * Offline PDF report generator using android.graphics.pdf.PdfDocument.
 * No server / library required.
 */
@Singleton
class PdfExporter @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun export(
        result: EmiResult,
        entries: List<AmortizationEntry>,
        currency: Currency,
        loanName: String = "EMI Report"
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "${loanName.replace(" ", "_")}_report.pdf")

        val pageWidth = 595
        val pageHeight = 842
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
        val canvas: Canvas = page.canvas

        val bg = Paint().apply { color = Color.rgb(7, 21, 45); style = Paint.Style.FILL }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bg)

        val title = Paint().apply {
            color = Color.rgb(74, 140, 255); textSize = 26f; isFakeBoldText = true
        }
        val label = Paint().apply { color = Color.rgb(169, 184, 208); textSize = 12f }
        val value = Paint().apply { color = Color.WHITE; textSize = 16f; isFakeBoldText = true }

        canvas.drawText(loanName, 40f, 60f, title)
        canvas.drawText("Generated ${Formatters.date(System.currentTimeMillis())}", 40f, 82f, label)

        // Summary rows
        val rows = listOf(
            "Monthly EMI" to Formatters.currencyPrecise(result.emi, currency),
            "Principal" to Formatters.currency(result.principal, currency),
            "Total Interest" to Formatters.currency(result.totalInterest, currency),
            "Total Payment" to Formatters.currency(result.totalPayment, currency),
            "Tenure" to Formatters.tenure(result.tenureMonths),
            "Interest Rate" to Formatters.percent(result.annualRate)
        )
        var y = 120f
        rows.forEach { (k, v) ->
            canvas.drawText(k, 40f, y, label)
            canvas.drawText(v, 300f, y, value)
            y += 34f
        }

        // Donut chart (principal vs interest)
        drawDonut(canvas, result, currency, 40f, y + 20f, 110f)
        y += 150f

        // Schedule header + rows (first 24)
        canvas.drawText("Amortization Schedule", 40f, y, title)
        y += 30f
        val colX = listOf(40f, 130f, 220f, 310f, 400f)
        listOf("Month", "EMI", "Interest", "Principal", "Balance").forEachIndexed { i, h ->
            canvas.drawText(h, colX[i], y, label)
        }
        y += 22f
        entries.take(24).forEach { e ->
            canvas.drawText("${e.month}", colX[0], y, value)
            canvas.drawText(Formatters.currencyPrecise(e.emi, currency), colX[1], y, label)
            canvas.drawText(Formatters.currencyPrecise(e.interest, currency), colX[2], y, label)
            canvas.drawText(Formatters.currencyPrecise(e.principal, currency), colX[3], y, label)
            canvas.drawText(Formatters.currency(e.balance, currency), colX[4], y, label)
            y += 24f
        }

        doc.finishPage(page)
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    private fun drawDonut(
        canvas: Canvas, result: EmiResult, currency: Currency, cx: Float, cy: Float, radius: Float
    ) {
        val total = result.totalPayment.coerceAtLeast(1.0)
        val principalAngle = (result.principal / total * 360).toFloat()
        val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        val pPaint = Paint().apply { color = Color.rgb(74, 140, 255); style = Paint.Style.STROKE; strokeWidth = 34f }
        val iPaint = Paint().apply { color = Color.rgb(255, 90, 95); style = Paint.Style.STROKE; strokeWidth = 34f }
        canvas.drawArc(rect, -90f, principalAngle, false, pPaint)
        canvas.drawArc(rect, -90f + principalAngle, 360f - principalAngle, false, iPaint)

        val centerText = Paint().apply { color = Color.WHITE; textSize = 20f; isFakeBoldText = true }
        val emiLabel = "EMI"
        val emiText = Formatters.currency(result.emi.roundToInt().toDouble(), currency)
        canvas.drawText(emiLabel, cx - 20f, cy - 6f, Paint().apply { color = Color.rgb(169,184,208); textSize = 12f })
        canvas.drawText(emiText, cx - 40f, cy + 16f, centerText)
    }
}
