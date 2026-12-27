package com.northfield.mintloupe.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.mintloupe.domain.NumismaticEngine
import com.northfield.mintloupe.domain.SpecimenRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DealerPdfGenerator(private val context: Context) {
    suspend fun generateDealerCatalogPdf(specimens: List<SpecimenRecord>): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val outFile = File(exportDir, "MintLoupe_Dealer_Catalog.pdf")

                val doc = PdfDocument()
                val pageWidth = 595
                val pageHeight = 842
                val margin = 36f
                var pageNumber = 1
                var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                var canvas: Canvas = page.canvas

                val titlePaint = Paint().apply {
                    color = Color.rgb(16, 20, 19)
                    textSize = 20f
                    isFakeBoldText = true
                }
                val accentPaint = Paint().apply {
                    color = Color.rgb(138, 94, 12)
                    textSize = 11f
                    isFakeBoldText = true
                }
                val bodyPaint = Paint().apply {
                    color = Color.rgb(30, 36, 34)
                    textSize = 10f
                }
                val linePaint = Paint().apply {
                    color = Color.rgb(196, 143, 42)
                    strokeWidth = 1.5f
                }

                val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
                val totalMelt = specimens.sumOf { it.meltValueUsd }

                fun drawHeader(c: Canvas) {
                    c.drawText("MINTLOUPE — DEALER & ESTATE INSURANCE CATALOG", margin, 48f, titlePaint)
                    c.drawText(
                        "Generated: $dateStr  |  Specimens: ${specimens.size}  |  Total Melt Floor: $${
                            String.format(Locale.US, "%.2f", totalMelt)
                        }",
                        margin,
                        68f,
                        accentPaint,
                    )
                    c.drawLine(margin, 78f, pageWidth - margin, 78f, linePaint)
                }

                drawHeader(canvas)
                var y = 102f

                if (specimens.isEmpty()) {
                    canvas.drawText("No specimens logged in ledger yet.", margin, y, bodyPaint)
                } else {
                    specimens.forEachIndexed { idx, s ->
                        if (y > pageHeight - 70f) {
                            doc.finishPage(page)
                            pageNumber += 1
                            page = doc.startPage(
                                PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create(),
                            )
                            canvas = page.canvas
                            drawHeader(canvas)
                            y = 102f
                        }
                        val grade = NumismaticEngine.sheldonGradeInfo(s.sheldonGrade, s.kind)
                        val heading = "${idx + 1}. ${s.year} ${s.mintMark} ${s.title}".take(62)
                        val metrics =
                            "Grade: ${grade.code} (${grade.categoryTitle})  |  Weight: ${
                                String.format(Locale.US, "%.2fg", s.grossWeightGrams)
                            } (${s.metalSymbol})  |  Melt: $${
                                String.format(Locale.US, "%.2f", s.meltValueUsd)
                            }"
                        canvas.drawText(heading, margin, y, titlePaint.apply { textSize = 12f })
                        y += 16f
                        canvas.drawText(metrics, margin + 8f, y, bodyPaint)
                        y += 14f
                        if (s.notes.isNotBlank()) {
                            canvas.drawText("Notes: ${s.notes.take(88)}", margin + 8f, y, bodyPaint)
                            y += 14f
                        }
                        y += 8f
                    }
                }

                doc.finishPage(page)
                FileOutputStream(outFile).use { out -> doc.writeTo(out) }
                doc.close()
                outFile
            }
        }

    suspend fun writeExportText(fileName: String, content: String): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val outFile = File(exportDir, fileName)
                outFile.writeText(content, Charsets.UTF_8)
                outFile
            }
        }
}
