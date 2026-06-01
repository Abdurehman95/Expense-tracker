package com.efoy.money.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.efoy.money.domain.model.Transaction
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ExportUtils {

    fun exportTransactionsToCsv(context: Context, transactions: List<Transaction>) {
        if (transactions.isEmpty()) {
            Toast.makeText(context, "No transactions to export", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val csvHeader = "ID,Title,Category,Amount,Type,Date\n"
            val csvBody = StringBuilder()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

            transactions.forEach { tx ->
                val type = if (tx.isIncome) "Income" else "Expense"
                val dateStr = dateFormat.format(Date(tx.date))
                // Clean CSV commas
                val cleanTitle = tx.title.replace(",", " ")
                val cleanCategory = tx.category.replace(",", " ")
                csvBody.append("${tx.id},$cleanTitle,$cleanCategory,${tx.amount},$type,$dateStr\n")
            }

            val file = File(context.cacheDir, "efoy_money_report.csv")
            FileOutputStream(file).use { out ->
                out.write((csvHeader + csvBody.toString()).toByteArray())
            }

            shareFile(context, file, "text/csv", "Export Financial CSV")
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to export CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun exportTransactionsToPdf(context: Context, transactions: List<Transaction>) {
        if (transactions.isEmpty()) {
            Toast.makeText(context, "No transactions to export", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val pdfDocument = PdfDocument()
            // Standard A4 dimensions in points: 595 x 842
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint()
            val textPaint = Paint().apply {
                isAntiAlias = true
                color = Color.BLACK
            }

            // Header Banner
            paint.color = Color.parseColor("#4CAF50") // PrimaryGreen approx
            canvas.drawRect(0f, 0f, 595f, 90f, paint)

            textPaint.apply {
                color = Color.BLACK
                textSize = 22f
                isFakeBoldText = true
            }
            canvas.drawText("EFOY MONEY REPORT", 30f, 45f, textPaint)

            textPaint.apply {
                textSize = 12f
                isFakeBoldText = false
                color = Color.parseColor("#333333")
            }
            val dateStr = SimpleDateFormat("EEEE, MMMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date())
            canvas.drawText("Generated on: $dateStr", 30f, 70f, textPaint)

            // Content Summary
            textPaint.apply {
                textSize = 16f
                isFakeBoldText = true
                color = Color.BLACK
            }
            canvas.drawText("Financial Overview", 30f, 130f, textPaint)

            val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
            val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
            val netSavings = totalIncome - totalExpense

            textPaint.apply {
                textSize = 13f
                isFakeBoldText = false
            }
            canvas.drawText("Total Transactions: ${transactions.size}", 30f, 160f, textPaint)
            canvas.drawText("Total Income: \$${String.format("%.2f", totalIncome)}", 30f, 180f, textPaint)
            canvas.drawText("Total Expenses: \$${String.format("%.2f", totalExpense)}", 30f, 200f, textPaint)
            
            // Color Net Savings
            val netPaint = Paint(textPaint).apply {
                color = if (netSavings >= 0) Color.parseColor("#2E7D32") else Color.parseColor("#C62828")
                isFakeBoldText = true
            }
            canvas.drawText("Net Savings: \$${String.format("%.2f", netSavings)}", 30f, 220f, netPaint)

            // Draw Divider Line
            paint.color = Color.parseColor("#DDDDDD")
            canvas.drawLine(30f, 245f, 565f, 245f, paint)

            // Table Headers
            textPaint.apply {
                textSize = 13f
                isFakeBoldText = true
                color = Color.BLACK
            }
            canvas.drawText("Date", 35f, 275f, textPaint)
            canvas.drawText("Title", 130f, 275f, textPaint)
            canvas.drawText("Category", 300f, 275f, textPaint)
            canvas.drawText("Type", 420f, 275f, textPaint)
            canvas.drawText("Amount", 500f, 275f, textPaint)

            paint.color = Color.parseColor("#CCCCCC")
            canvas.drawLine(30f, 285f, 565f, 285f, paint)

            // Render Table Rows (up to 20 for single-page report safety)
            var currentY = 310f
            val maxRows = 20
            val listToRender = transactions.take(maxRows)
            val rowDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            listToRender.forEachIndexed { index, tx ->
                // Alternating row background for premium look
                if (index % 2 == 1) {
                    paint.color = Color.parseColor("#F5F5F5")
                    canvas.drawRect(30f, currentY - 18f, 565f, currentY + 6f, paint)
                }

                textPaint.apply {
                    textSize = 11f
                    isFakeBoldText = false
                    color = Color.parseColor("#333333")
                }
                
                canvas.drawText(rowDateFormat.format(Date(tx.date)), 35f, currentY, textPaint)
                
                val titleTruncated = if (tx.title.length > 22) tx.title.substring(0, 19) + "..." else tx.title
                canvas.drawText(titleTruncated, 130f, currentY, textPaint)
                canvas.drawText(tx.category, 300f, currentY, textPaint)
                
                val type = if (tx.isIncome) "Income" else "Expense"
                val typePaint = Paint(textPaint).apply {
                    color = if (tx.isIncome) Color.parseColor("#2E7D32") else Color.parseColor("#C62828")
                    isFakeBoldText = true
                }
                canvas.drawText(type, 420f, currentY, typePaint)
                canvas.drawText("\$${String.format("%.2f", tx.amount)}", 500f, currentY, textPaint)

                currentY += 24f
            }

            // Footer
            textPaint.apply {
                textSize = 9f
                isFakeBoldText = false
                color = Color.GRAY
            }
            canvas.drawText("Thank you for using Efoy Money Manager. Grow your financial future!", 30f, 810f, textPaint)

            pdfDocument.finishPage(page)

            val file = File(context.cacheDir, "efoy_money_report.pdf")
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            shareFile(context, file, "application/pdf", "Export Financial PDF")
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to export PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "com.efoy.money.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
