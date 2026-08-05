package com.andersonps.cashly.util

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import androidx.core.content.ContextCompat
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.presentation.util.getLocalizedCategoryName
import java.io.File
import java.io.FileOutputStream
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class PdfGenerator(private val context: Context) {

    private val primaryGreen = Color.parseColor("#064E3B")
    private val incomeGreen = Color.parseColor("#10B981")
    private val expenseRed = Color.parseColor("#EF4444")
    private val neutralGray = Color.parseColor("#6B7280")
    private val tableHeaderBg = Color.parseColor("#F9FAFB")
    private val pillBg = Color.parseColor("#F3F4F6")

    private val margin = 40f
    private val pageWidth = 595
    private val pageHeight = 842
    private val contentWidth = pageWidth - 2 * margin

    fun generateMonthlyReport(
        transactions: List<Transaction>,
        categories: List<Category>,
        month: Int,
        year: Int
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        var currentY = 50f

        // 1. Header
        currentY = drawHeader(canvas, paint, month, year, currentY)

        // Calculate Totals
        val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalExpenses = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val netBalance = totalIncome - totalExpenses

        // 2. Resumo Executivo
        currentY = drawExecutiveSummary(canvas, paint, totalIncome, totalExpenses, netBalance, currentY)

        // 3. Distribuição de Despesas (Donut Chart)
        val expenseTransactions = transactions.filter { it.type == TransactionType.EXPENSE }
        val expensesByCategory = expenseTransactions.groupBy { it.categoryId }
            .mapValues { it.value.sumOf { t -> t.amount } }
            .toList()
            .sortedByDescending { it.second }

        currentY = drawExpenseDistribution(canvas, paint, expensesByCategory, categories, totalExpenses, currentY)

        // 4. Alocação por Categoria
        currentY = drawCategoryAllocation(canvas, paint, expensesByCategory, categories, totalExpenses, currentY)

        // 5. Maiores Despesas do Período
        drawTopExpenses(canvas, paint, expenseTransactions, categories, currentY)

        // 6. Footer
        drawFooter(canvas, paint)

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "Relatorio_${month}_${year}.pdf")
        return try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun drawHeader(canvas: Canvas, paint: Paint, month: Int, year: Int, startY: Float): Float {
        // Logo and Brand Name
        val logoSize = 40f
        val logoBitmap = drawableToBitmap(R.drawable.appicon, logoSize.toInt())
        val brandNameBitmap = drawableToBitmap(R.drawable.cashlyname, (logoSize * 3).toInt(), logoSize.toInt())
        
        if (logoBitmap != null) {
            canvas.drawBitmap(logoBitmap, margin, startY, paint)
        }
        if (brandNameBitmap != null) {
            canvas.drawBitmap(brandNameBitmap, margin + logoSize + 10f, startY, paint)
        }

        // Title and Info on the right
        paint.color = primaryGreen
        paint.textSize = 18f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        
        val monthName = java.time.Month.of(month).getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
            .replaceFirstChar { it.uppercase() }
            
        val titleText = context.getString(R.string.monthly_report_title, monthName, year)
        val titleWidth = paint.measureText(titleText)
        canvas.drawText(titleText, pageWidth - margin - titleWidth, startY + 15f, paint)

        paint.color = neutralGray
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        val periodText = "$monthName $year"
        val periodWidth = paint.measureText(periodText)
        canvas.drawText(periodText, pageWidth - margin - periodWidth, startY + 30f, paint)

        val reportId = "ID: #${System.currentTimeMillis().toString().takeLast(6)}"
        val idWidth = paint.measureText(reportId)
        canvas.drawText(reportId, pageWidth - margin - idWidth, startY + 45f, paint)

        // Subtitle below logo
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.LTGRAY
        canvas.drawText(context.getString(R.string.pdf_confidential), margin, startY + logoSize + 15f, paint)

        return startY + 80f
    }

    private fun drawExecutiveSummary(
        canvas: Canvas,
        paint: Paint,
        income: Double,
        expense: Double,
        balance: Double,
        startY: Float
    ): Float {
        val sectionTitle = context.getString(R.string.pdf_executive_summary)
        paint.color = primaryGreen
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(sectionTitle, margin, startY, paint)

        val cardWidth = (contentWidth - 20f) / 3f
        val cardHeight = 50f
        val cardY = startY + 10f

        // SALDO TOTAL
        drawSummaryCard(canvas, paint, context.getString(R.string.net_balance), balance, margin, cardY, cardWidth, cardHeight, if (balance >= 0) incomeGreen else expenseRed)
        // ENTRADAS
        drawSummaryCard(canvas, paint, context.getString(R.string.total_income), income, margin + cardWidth + 10f, cardY, cardWidth, cardHeight, Color.BLACK)
        // SAÍDAS
        drawSummaryCard(canvas, paint, context.getString(R.string.total_expenses), expense, margin + 2 * (cardWidth + 10f), cardY, cardWidth, cardHeight, expenseRed)

        return cardY + cardHeight + 40f
    }

    private fun drawSummaryCard(
        canvas: Canvas,
        paint: Paint,
        label: String,
        value: Double,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        valueColor: Int
    ) {
        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawRect(x, y, x + width, y + height, paint)
        
        paint.color = Color.parseColor("#E5E7EB")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        canvas.drawRect(x, y, x + width, y + height, paint)

        paint.style = Paint.Style.FILL
        paint.color = neutralGray
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(label, x + 10f, y + 15f, paint)

        paint.color = valueColor
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val valueText = String.format(Locale.getDefault(), "$ %.2f", value)
        canvas.drawText(valueText, x + 10f, y + 35f, paint)
    }

    private fun drawExpenseDistribution(
        canvas: Canvas,
        paint: Paint,
        expensesByCategory: List<Pair<Int, Double>>,
        categories: List<Category>,
        totalExpense: Double,
        startY: Float
    ): Float {
        paint.color = primaryGreen
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.pdf_expense_distribution), margin, startY, paint)

        val chartSize = 120f
        val chartX = margin + (contentWidth / 2f) - (chartSize / 2f)
        val chartY = startY + 20f
        val rectF = RectF(chartX, chartY, chartX + chartSize, chartY + chartSize)

        var currentAngle = 0f
        if (totalExpense > 0) {
            expensesByCategory.take(5).forEach { pair ->
                val category = categories.find { it.id == pair.first }
                val sweepAngle = (pair.second / totalExpense).toFloat() * 360f
                paint.color = category?.color?.toInt() ?: Color.LTGRAY
                canvas.drawArc(rectF, currentAngle, sweepAngle, false, paint.apply { style = Paint.Style.STROKE; strokeWidth = 25f })
                currentAngle += sweepAngle
            }
            // Draw remaining as "Others"
            if (currentAngle < 360f) {
                paint.color = Color.LTGRAY
                canvas.drawArc(rectF, currentAngle, 360f - currentAngle, false, paint.apply { style = Paint.Style.STROKE; strokeWidth = 25f })
            }
        } else {
            paint.color = Color.parseColor("#F3F4F6")
            canvas.drawArc(rectF, 0f, 360f, false, paint.apply { style = Paint.Style.STROKE; strokeWidth = 25f })
        }

        // Center Text
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.color = neutralGray
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.pdf_total_outflow), chartX + chartSize / 2f, chartY + chartSize / 2f - 5f, paint)
        
        paint.color = Color.BLACK
        paint.textSize = 10f
        canvas.drawText(String.format(Locale.getDefault(), "$ %.2f", totalExpense), chartX + chartSize / 2f, chartY + chartSize / 2f + 10f, paint)
        paint.textAlign = Paint.Align.LEFT

        // Legend below chart
        val legendY = chartY + chartSize + 30f
        val itemsPerRow = 3
        val colWidth = contentWidth / itemsPerRow
        expensesByCategory.take(6).forEachIndexed { index, pair ->
            val row = index / itemsPerRow
            val col = index % itemsPerRow
            val itemX = margin + col * colWidth
            val itemY = legendY + row * 20f
            
            val category = categories.find { it.id == pair.first }
            paint.color = category?.color?.toInt() ?: Color.LTGRAY
            canvas.drawCircle(itemX + 5f, itemY - 3f, 4f, paint)
            
            paint.color = Color.BLACK
            paint.textSize = 8f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            val percentage = if (totalExpense > 0) (pair.second / totalExpense * 100).toInt() else 0
            val catName = category?.let { getLocalizedCategoryName(context, it.name, it.icon) } ?: context.getString(R.string.pdf_others)
            val label = "$catName: $percentage%"
            canvas.drawText(label, itemX + 15f, itemY, paint)
        }

        return legendY + (expensesByCategory.take(6).size / itemsPerRow + 1) * 20f + 20f
    }

    private fun drawCategoryAllocation(
        canvas: Canvas,
        paint: Paint,
        expensesByCategory: List<Pair<Int, Double>>,
        categories: List<Category>,
        totalExpense: Double,
        startY: Float
    ): Float {
        paint.color = primaryGreen
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.pdf_category_allocation), margin, startY, paint)

        var currentY = startY + 20f
        expensesByCategory.take(5).forEach { pair ->
            val category = categories.find { it.id == pair.first }
            val name = category?.let { getLocalizedCategoryName(context, it.name, it.icon) } ?: context.getString(R.string.pdf_others)
            val amount = pair.second
            
            paint.color = Color.BLACK
            paint.textSize = 9f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(name, margin, currentY, paint)
            
            val amountText = String.format(Locale.getDefault(), "$ %.2f", amount)
            val amountWidth = paint.measureText(amountText)
            canvas.drawText(amountText, pageWidth - margin - amountWidth, currentY, paint)

            // Progress Bar
            val barWidth = contentWidth * 0.6f
            val barX = margin + 100f
            val barY = currentY - 8f
            val progress = if (totalExpense > 0) (amount / totalExpense).toFloat() else 0f
            
            paint.color = Color.parseColor("#F3F4F6")
            canvas.drawRoundRect(barX, barY, barX + barWidth, barY + 6f, 3f, 3f, paint)
            
            paint.color = category?.color?.toInt() ?: primaryGreen
            canvas.drawRoundRect(barX, barY, barX + (barWidth * progress), barY + 6f, 3f, 3f, paint)

            currentY += 20f
        }

        return currentY + 20f
    }

    private fun drawTopExpenses(
        canvas: Canvas,
        paint: Paint,
        expenses: List<Transaction>,
        categories: List<Category>,
        startY: Float
    ): Float {
        paint.color = primaryGreen
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.pdf_top_expenses), margin, startY, paint)

        val tableY = startY + 15f
        val colDate = margin
        val colDesc = margin + 60f
        val colCat = margin + 280f
        val colValue = pageWidth - margin

        // Header
        paint.color = tableHeaderBg
        canvas.drawRect(margin, tableY, pageWidth - margin, tableY + 25f, paint)
        
        paint.color = neutralGray
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.pdf_date), colDate + 5f, tableY + 16f, paint)
        canvas.drawText(context.getString(R.string.pdf_description), colDesc + 5f, tableY + 16f, paint)
        canvas.drawText(context.getString(R.string.pdf_category), colCat + 5f, tableY + 16f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(context.getString(R.string.pdf_net_value), colValue - 5f, tableY + 16f, paint)
        paint.textAlign = Paint.Align.LEFT

        var currentY = tableY + 40f
        val sortedExpenses = expenses.sortedByDescending { it.amount }.take(10)
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        sortedExpenses.forEach { tx ->
            if (currentY > pageHeight - 100f) return@forEach // Basic overflow check

            paint.color = Color.BLACK
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9f
            canvas.drawText(tx.date.format(dateFormatter), colDate + 5f, currentY, paint)

            // Description with wrap
            val desc = if (tx.title.length > 40) tx.title.take(37) + "..." else tx.title
            canvas.drawText(desc, colDesc + 5f, currentY, paint)

            // Category Pill
            val cat = categories.find { it.id == tx.categoryId }
            val catName = cat?.let { getLocalizedCategoryName(context, it.name, it.icon) } ?: context.getString(R.string.general_category)
            val catWidth = paint.measureText(catName) + 12f
            val pillRect = RectF(colCat + 5f, currentY - 10f, colCat + 5f + catWidth, currentY + 4f)
            paint.color = pillBg
            canvas.drawRoundRect(pillRect, 7f, 7f, paint)
            paint.color = Color.BLACK
            canvas.drawText(catName, colCat + 11f, currentY, paint)

            // Amount
            paint.color = expenseRed
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(String.format(Locale.getDefault(), "- $ %.2f", tx.amount), colValue - 5f, currentY, paint)
            paint.textAlign = Paint.Align.LEFT

            currentY += 25f
        }

        return currentY + 20f
    }

    private fun drawFooter(canvas: Canvas, paint: Paint) {
        val footerY = pageHeight - 40f
        paint.color = Color.LTGRAY
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val text = context.getString(R.string.powered_by)
        val textWidth = paint.measureText(text)
        
        val centerX = pageWidth / 2f
        val logoSize = 15f
        val startX = centerX - (textWidth + 5f + logoSize) / 2f
        
        canvas.drawText(text, startX, footerY, paint)
        
        val logoBitmap = drawableToBitmap(R.drawable.appicon, logoSize.toInt())
        if (logoBitmap != null) {
            canvas.drawBitmap(logoBitmap, startX + textWidth + 5f, footerY - 11f, paint)
        }
    }

    private fun drawableToBitmap(drawableId: Int, width: Int, height: Int = width): Bitmap? {
        val drawable = ContextCompat.getDrawable(context, drawableId) ?: return null
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
