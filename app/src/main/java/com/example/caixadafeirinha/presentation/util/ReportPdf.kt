package com.example.caixadafeirinha.presentation.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.presentation.state.ReportUiState
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color.parseColor("#1B1B1B")
private val Green = Color.parseColor("#1E7B4B")
private val RedC = Color.parseColor("#C62E3A")

private class PdfWriter(private val doc: PdfDocument) {
    private val pageW = 595
    private val pageH = 842
    private val margin = 40f
    private var pageNo = 0
    private var page: PdfDocument.Page? = null
    private var canvas: Canvas? = null
    private var y = margin

    private fun paint(size: Float, color: Int, bold: Boolean = false) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }

    private val titlePaint = paint(22f, Color.parseColor("#2B1556"), bold = true)
    private val subPaint = paint(11f, Color.parseColor("#6B6B6B"))
    private val sectionPaint = paint(14f, Color.parseColor("#5B2BB5"), bold = true)
    private val labelPaint = paint(11f, Color.parseColor("#444444"))
    private val valuePaint = paint(11f, Ink, bold = true).apply { textAlign = Paint.Align.RIGHT }
    private val linePaint = Paint().apply {
        color = Color.parseColor("#E3DAF5")
        strokeWidth = 1f
    }

    private fun newPage() {
        page?.let { doc.finishPage(it) }
        pageNo++
        val p = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create())
        page = p
        canvas = p.canvas
        y = margin
    }

    private fun ensure(space: Float) {
        if (page == null || y + space > pageH - margin) newPage()
    }

    private fun fit(text: String, p: Paint, maxW: Float): String {
        if (p.measureText(text) <= maxW) return text
        val count = p.breakText(text, true, maxW - p.measureText("…"), null)
        return text.take(count) + "…"
    }

    fun title(text: String, sub: String) {
        ensure(60f)
        canvas!!.drawText(text, margin, y + 22f, titlePaint)
        y += 30f
        canvas!!.drawText(sub, margin, y + 11f, subPaint)
        y += 26f
    }

    fun section(text: String) {
        ensure(44f)
        y += 10f
        canvas!!.drawText(text, margin, y + 14f, sectionPaint)
        y += 22f
        canvas!!.drawLine(margin, y, pageW - margin, y, linePaint)
        y += 8f
    }

    fun row(label: String, value: String, valueColor: Int = Ink) {
        ensure(20f)
        valuePaint.color = valueColor
        val shownValue = fit(value, valuePaint, (pageW - 2 * margin) * 0.6f)
        val maxLabel = pageW - 2 * margin - valuePaint.measureText(shownValue) - 12f
        canvas!!.drawText(fit(label, labelPaint, maxLabel), margin, y + 12f, labelPaint)
        canvas!!.drawText(shownValue, pageW - margin, y + 12f, valuePaint)
        y += 20f
    }

    fun finish() {
        page?.let { doc.finishPage(it) }
        page = null
    }
}

fun createReportPdf(context: Context, state: ReportUiState): File {
    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
    val safeName = state.feiraName
        .replace(Regex("[^A-Za-z0-9]+"), "_")
        .trim('_')
        .ifBlank { "feira" }
    val file = File(dir, "relatorio_$safeName.pdf")

    val doc = PdfDocument()
    try {
        val w = PdfWriter(doc)
        val date = SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", Locale("pt", "BR")).format(Date())
        w.title(
            "Relatório da feira",
            "${state.feiraName.ifBlank { "Feira" }} · gerado em $date"
        )

        val s = state.summary
        if (s == null) {
            w.section("Sem dados")
            w.row("Nenhuma informação disponível.", "")
        } else {
            val reached = s.goalCents > 0 && s.goalValueCents >= s.goalCents

            w.section("Resultado")
            w.row("Faturamento total", s.revenueCents.toBrl())
            w.row("Total investido", s.investedCents.toBrl())
            w.row("Lucro final", s.profitCents.toBrl(), if (s.profitCents >= 0) Green else RedC)
            if (s.revenueCents > 0) {
                w.row("Margem de lucro", "${s.profitCents * 100 / s.revenueCents}%")
            }
            if (s.goalCents > 0) {
                w.row(
                    "Meta de ${s.goalCents.toBrl()}",
                    if (reached) "Atingida" else "Falta ${s.remaininToGoalCents.toBrl()}",
                    if (reached) Green else Ink
                )
            }

            w.section("Resumo de produtos")
            w.row("Itens vendidos", s.itemsSold.toString())
            w.row("Itens em estoque", s.itemsInSTock.toString())
            w.row("Ticket médio", s.averageTicketCents.toBrl())
            w.row("Potencial do estoque (venda)", s.stockPotentialCents.toBrl())

            w.section("Vendas por pagamento")
            PaymentMethod.entries.forEach {
                w.row(it.label(), (s.revenueByPayment[it] ?: 0L).toBrl())
            }

            val e = state.extras
            if (e.salesCount > 0) {
                w.section("Mais vendidos")
                e.topSellers.forEachIndexed { i, p ->
                    w.row("${i + 1}º ${p.name}", "${p.quantity} un · ${p.revenueCents.toBrl()}")
                }

                w.section("Destaques da feira")
                e.mostProfitable?.let {
                    w.row("Mais lucrativo: ${it.name}", (it.profitCents ?: 0L).toBrl())
                }
                e.mostLeftover?.let {
                    w.row("Mais sobrou no estoque: ${it.name}", "${it.stock} un")
                }
                w.row(
                    "Produtos esgotados",
                    if (e.soldOut.isEmpty()) "Nenhum" else e.soldOut.size.toString()
                )
                e.soldOut.forEach { w.row("   • $it", "") }
                e.peakHour?.let {
                    w.row("Horário de pico", "${it}h às ${(it + 1) % 24}h (${e.peakHourSales} vendas)")
                }

                w.section("Números da feira")
                w.row("Vendas realizadas", e.salesCount.toString())
                w.row("Maior venda", e.biggestSaleCents.toBrl())
                w.row("Capital parado no estoque (custo)", e.stockCostCents.toBrl())
            }
        }

        w.finish()
        FileOutputStream(file).use { doc.writeTo(it) }
    } finally {
        doc.close()
    }
    return file
}

fun Context.sharePdf(file: File) {
    val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(
        Intent.createChooser(send, "Compartilhar relatório")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}