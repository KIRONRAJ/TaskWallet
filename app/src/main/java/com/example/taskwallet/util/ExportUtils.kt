package com.example.taskwallet.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import com.example.taskwallet.data.Expense
import com.example.taskwallet.data.Income
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ExportUtils {

    fun exportToCSV(context: Context, expenses: List<Expense>, incomes: List<Income>) {
        val fileName = "Taskwallet_Export_${System.currentTimeMillis()}.csv"
        val csvContent = StringBuilder()
        csvContent.append("Type,Source/Note,Amount,Category,Date\n")
        
        incomes.forEach {
            csvContent.append("Income,${it.source},${it.amount},Income,${formatDate(it.date)}\n")
        }
        expenses.forEach {
            csvContent.append("Expense,${it.note},${it.amount},${it.category},${formatDate(it.date)}\n")
        }

        saveFile(context, fileName, csvContent.toString().toByteArray())
    }

    fun exportToPDF(context: Context, expenses: List<Expense>, incomes: List<Income>) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        var y = 50f
        paint.textSize = 20f
        canvas.drawText("Taskwallet Financial Summary", 50f, y, paint)
        y += 40f
        
        paint.textSize = 14f
        canvas.drawText("Generated on: ${formatDate(System.currentTimeMillis())}", 50f, y, paint)
        y += 40f

        canvas.drawText("Incomes:", 50f, y, paint)
        y += 20f
        incomes.forEach {
            canvas.drawText("${it.source}: Rp ${it.amount} (${formatDate(it.date)})", 70f, y, paint)
            y += 20f
            if (y > 800) return@forEach // Basic overflow handling
        }

        y += 20f
        canvas.drawText("Expenses:", 50f, y, paint)
        y += 20f
        expenses.forEach {
            canvas.drawText("${it.note}: Rp ${it.amount} - ${it.category} (${formatDate(it.date)})", 70f, y, paint)
            y += 20f
            if (y > 800) return@forEach
        }

        pdfDocument.finishPage(page)

        val fileName = "Taskwallet_Export_${System.currentTimeMillis()}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            Toast.makeText(context, "Exported to ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to export: ${e.message}", Toast.LENGTH_SHORT).show()
        }
        pdfDocument.close()
    }

    private fun formatDate(timestamp: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
    }

    private fun saveFile(context: Context, fileName: String, content: ByteArray) {
        val file = File(context.getExternalFilesDir(null), fileName)
        try {
            FileOutputStream(file).use { it.write(content) }
            Toast.makeText(context, "Exported to ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to export: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
