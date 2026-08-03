package com.andersonps.cashly.util

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.model.Category
import java.io.File
import java.io.FileOutputStream
import java.time.format.DateTimeFormatter
import java.util.*

class PdfGenerator(private val context: Context) {

    fun generateMonthlyReport(
        transactions: List<Transaction>,
        categories: List<Category>,
        month: Int,
        year: Int
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint()

        val margin = 40f
        var currentY = 60f

        // Draw Watermark
        drawWatermark(canvas)

        // Title
        paint.color = Color.BLACK
        paint.textSize = 24f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val monthName = java.time.Month.of(month).name.lowercase().replaceFirstChar { it.uppercase() }
        val title = context.getString(R.string.monthly_report_title, monthName, year)
        canvas.drawText(title, margin, currentY, paint)
        currentY += 40f

        // Table Header
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.date_label), margin, currentY, paint)
        canvas.drawText(context.getString(R.string.title_label), margin + 80, currentY, paint)
        canvas.drawText(context.getString(R.string.category_label), margin + 250, currentY, paint)
        canvas.drawText(context.getString(R.string.amount_label), margin + 400, currentY, paint)
        currentY += 10f
        canvas.drawLine(margin, currentY, 555f, currentY, paint)
        currentY += 20f

        // Transactions
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM")
        
        var totalIncome = 0.0
        var totalExpenses = 0.0

        transactions.forEach { tx ->
            if (currentY > 750) {
                // Potential for multi-page here, but keeping it simple for now
                // as per requirement for "a monthly report" which usually fits A4
            }

            canvas.drawText(tx.date.format(dateFormatter), margin, currentY, paint)
            
            val titleText = if (tx.title.length > 25) tx.title.substring(0, 22) + "..." else tx.title
            canvas.drawText(titleText, margin + 80, currentY, paint)
            
            val category = categories.find { it.id == tx.categoryId }?.name ?: context.getString(R.string.general_category)
            canvas.drawText(category, margin + 250, currentY, paint)
            
            val amountColor = if (tx.type == TransactionType.INCOME) Color.parseColor("#2E7D32") else Color.parseColor("#C62828")
            paint.color = amountColor
            val amountText = String.format("%.2f", tx.amount)
            canvas.drawText(amountText, margin + 400, currentY, paint)
            
            paint.color = Color.BLACK
            currentY += 20f

            if (tx.type == TransactionType.INCOME) totalIncome += tx.amount else totalExpenses += tx.amount
        }

        currentY += 20f
        canvas.drawLine(margin, currentY, 555f, currentY, paint)
        currentY += 30f

        // Totals
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.total_income) + ":", margin + 250, currentY, paint)
        canvas.drawText(String.format("%.2f", totalIncome), margin + 400, currentY, paint)
        currentY += 20f
        canvas.drawText(context.getString(R.string.total_expenses) + ":", margin + 250, currentY, paint)
        canvas.drawText(String.format("%.2f", totalExpenses), margin + 400, currentY, paint)
        currentY += 20f
        canvas.drawText(context.getString(R.string.net_balance) + ":", margin + 250, currentY, paint)
        canvas.drawText(String.format("%.2f", totalIncome - totalExpenses), margin + 400, currentY, paint)

        // Footer Branding
        drawFooterBranding(canvas, 842f)

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "report_${month}_${year}.pdf")
        return try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun drawWatermark(canvas: Canvas) {
        val drawable = ContextCompat.getDrawable(context, R.drawable.ic_splash) ?: return
        val bitmap = Bitmap.createBitmap(108, 108, Bitmap.Config.ARGB_8888)
        val bitmapCanvas = Canvas(bitmap)
        drawable.setBounds(0, 0, bitmapCanvas.width, bitmapCanvas.height)
        drawable.draw(bitmapCanvas)

        val paint = Paint().apply {
            alpha = 20 // Light watermark
        }
        
        // Draw centered
        canvas.drawBitmap(bitmap, (canvas.width / 2f) - 54, (canvas.height / 2f) - 54, paint)
    }

    private fun drawFooterBranding(canvas: Canvas, pageHeight: Float) {
        val paint = Paint().apply {
            color = Color.GRAY
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        
        val footerY = pageHeight - 40f
        val text = context.getString(R.string.powered_by)
        val textWidth = paint.measureText(text)
        
        canvas.drawText(text, 40f, footerY, paint)
        
        // Draw icon next to text
        val drawable = ContextCompat.getDrawable(context, R.drawable.ic_splash) ?: return
        val iconSize = 20
        val iconBitmap = Bitmap.createBitmap(iconSize, iconSize, Bitmap.Config.ARGB_8888)
        val iconCanvas = Canvas(iconBitmap)
        drawable.setBounds(0, 0, iconSize, iconSize)
        drawable.draw(iconCanvas)
        
        canvas.drawBitmap(iconBitmap, 40f + textWidth + 5, footerY - 12, null)
    }
}
