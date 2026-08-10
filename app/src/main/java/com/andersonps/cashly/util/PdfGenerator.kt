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
    private val lightGreenBg = Color.parseColor("#F1F8F1")
    private val incomeGreen = Color.parseColor("#10B981")
    private val expenseRed = Color.parseColor("#EF4444")
    private val neutralGray = Color.parseColor("#6B7280")
    private val tableHeaderBg = Color.parseColor("#F9FAFB")
    private val pillBg = Color.parseColor("#F3F4F6")
    private val borderGray = Color.parseColor("#E5E7EB")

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
        // Square Logo on the left (Green box with Cashly icon)
        val logoSize = 40f
        val logoRect = RectF(margin, startY, margin + logoSize, startY + logoSize)
        paint.color = Color.parseColor("#F1F8F1") // lightGreenBg
        canvas.drawRoundRect(logoRect, 4f, 4f, paint)
        
        val iconSize = 25f
        val iconBitmap = drawableToBitmap(R.drawable.ic_splash, iconSize.toInt(), iconSize.toInt())
        if (iconBitmap != null) {
            canvas.drawBitmap(
                iconBitmap, 
                margin + (logoSize - iconSize) / 2f, 
                startY + (logoSize - iconSize) / 2f, 
                null
            )
        }

        // Title and Info on the right
        paint.color = primaryGreen
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        
        val reportTitle = context.getString(R.string.pdf_report_title)
        val titleWidth = paint.measureText(reportTitle)
        canvas.drawText(reportTitle, pageWidth - margin - titleWidth, startY + 12f, paint)

        paint.color = Color.parseColor("#065F46") // Slightly lighter primary green for labels
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        
        val monthName = java.time.Month.of(month).getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
            .replaceFirstChar { it.uppercase() }
        val periodText = context.getString(R.string.pdf_period_label, monthName, year)
        val periodWidth = paint.measureText(periodText)
        canvas.drawText(periodText, pageWidth - margin - periodWidth, startY + 28f, paint)

        paint.color = neutralGray
        paint.textSize = 8f
        val reportId = context.getString(R.string.pdf_report_id_label, year, month)
        val idWidth = paint.measureText(reportId)
        canvas.drawText(reportId, pageWidth - margin - idWidth, startY + 42f, paint)

        // Subtitle below logo
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = neutralGray
        canvas.drawText(context.getString(R.string.pdf_confidential), margin, startY + logoSize + 25f, paint)

        return startY + 100f
    }

    private fun drawExecutiveSummary(
        canvas: Canvas,
        paint: Paint,
        income: Double,
        expense: Double,
        balance: Double,
        startY: Float
    ): Float {
        // Section Background for Depth
        val bgRect = RectF(margin - 10f, startY - 25f, pageWidth - margin + 10f, startY + 85f)
        paint.color = lightGreenBg
        canvas.drawRoundRect(bgRect, 12f, 12f, paint)

        val sectionTitle = context.getString(R.string.pdf_executive_summary)
        paint.color = primaryGreen
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(sectionTitle, margin, startY - 5f, paint)

        val cardWidth = (contentWidth - 20f) / 3f
        val cardHeight = 55f
        val cardY = startY + 5f

        // SALDO TOTAL
        drawSummaryCard(canvas, paint, context.getString(R.string.net_balance), balance, margin, cardY, cardWidth, cardHeight, if (balance >= 0) incomeGreen else expenseRed)
        // ENTRADAS
        drawSummaryCard(canvas, paint, context.getString(R.string.total_income), income, margin + cardWidth + 10f, cardY, cardWidth, cardHeight, Color.BLACK)
        // SAÍDAS
        drawSummaryCard(canvas, paint, context.getString(R.string.total_expenses), expense, margin + 2 * (cardWidth + 10f), cardY, cardWidth, cardHeight, expenseRed)

        return cardY + cardHeight + 45f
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
        // Card Shadow/Border
        paint.color = borderGray
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        canvas.drawRoundRect(RectF(x, y, x + width, y + height), 8f, 8f, paint)

        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(x + 0.5f, y + 0.5f, x + width - 0.5f, y + height - 0.5f), 8f, 8f, paint)

        paint.style = Paint.Style.FILL
        paint.color = neutralGray
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(label, x + 12f, y + 18f, paint)

        paint.color = valueColor
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val valueText = String.format(Locale.getDefault(), "$ %.2f", value)
        canvas.drawText(valueText, x + 12f, y + 38f, paint)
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

        val chartSize = 130f
        val chartX = margin + 40f
        val chartY = startY + 20f
        val rectF = RectF(chartX, chartY, chartX + chartSize, chartY + chartSize)

        var currentAngle = 0f
        if (totalExpense > 0) {
            expensesByCategory.take(5).forEach { pair ->
                val category = categories.find { it.id == pair.first }
                val sweepAngle = (pair.second / totalExpense).toFloat() * 360f
                paint.color = category?.color?.toInt() ?: Color.LTGRAY
                canvas.drawArc(rectF, currentAngle, sweepAngle, false, paint.apply { style = Paint.Style.STROKE; strokeWidth = 30f })
                currentAngle += sweepAngle
            }
            // Draw remaining as "Others"
            if (currentAngle < 360f) {
                paint.color = Color.parseColor("#E5E7EB")
                canvas.drawArc(rectF, currentAngle, 360f - currentAngle, false, paint.apply { style = Paint.Style.STROKE; strokeWidth = 30f })
            }
        } else {
            paint.color = pillBg
            canvas.drawArc(rectF, 0f, 360f, false, paint.apply { style = Paint.Style.STROKE; strokeWidth = 30f })
        }

        // Center Text
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.color = neutralGray
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.pdf_total_outflow), chartX + chartSize / 2f, chartY + chartSize / 2f - 4f, paint)
        
        paint.color = Color.BLACK
        paint.textSize = 10f
        canvas.drawText(String.format(Locale.getDefault(), "$ %.2f", totalExpense), chartX + chartSize / 2f, chartY + chartSize / 2f + 11f, paint)
        paint.textAlign = Paint.Align.LEFT

        // Legend on the right of chart
        val legendX = chartX + chartSize + 50f
        var legendY = chartY + 15f
        expensesByCategory.take(6).forEach { pair ->
            val category = categories.find { it.id == pair.first }
            paint.color = category?.color?.toInt() ?: Color.LTGRAY
            canvas.drawRoundRect(RectF(legendX, legendY - 8f, legendX + 12f, legendY), 3f, 3f, paint)
            
            paint.color = Color.BLACK
            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            val percentage = if (totalExpense > 0) (pair.second / totalExpense * 100).toInt() else 0
            val catName = category?.let { getLocalizedCategoryName(context, it.name, it.icon, it.isDefault) } ?: context.getString(R.string.pdf_others)
            canvas.drawText("$catName ($percentage%)", legendX + 20f, legendY, paint)
            
            legendY += 20f
        }

        return startY + chartSize + 60f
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

        var currentY = startY + 25f
        expensesByCategory.take(5).forEach { pair ->
            val category = categories.find { it.id == pair.first }
            val name = category?.let { getLocalizedCategoryName(context, it.name, it.icon, it.isDefault) } ?: context.getString(R.string.pdf_others)
            val amount = pair.second
            
            paint.color = Color.BLACK
            paint.textSize = 9f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(name, margin, currentY, paint)
            
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            val amountText = String.format(Locale.getDefault(), "$ %.2f", amount)
            val amountWidth = paint.measureText(amountText)
            canvas.drawText(amountText, pageWidth - margin - amountWidth, currentY, paint)

            // Progress Bar
            val barWidth = contentWidth * 0.65f
            val barX = margin + 110f
            val barY = currentY - 8f
            val progress = if (totalExpense > 0) (amount / totalExpense).toFloat() else 0f
            
            paint.color = Color.parseColor("#F3F4F6")
            canvas.drawRoundRect(barX, barY, barX + barWidth, barY + 7f, 4f, 4f, paint)
            
            paint.color = category?.color?.toInt() ?: primaryGreen
            canvas.drawRoundRect(barX, barY, barX + (barWidth * progress), barY + 7f, 4f, 4f, paint)

            currentY += 25f
        }

        return currentY + 15f
    }

    private fun drawTopExpenses(
        canvas: Canvas,
        paint: Paint,
        expenses: List<Transaction>,
        categories: List<Category>,
        startY: Float
    ): Float {
        // Section Header with Background
        val headerBg = RectF(margin - 5f, startY - 15f, pageWidth - margin + 5f, startY + 10f)
        paint.color = lightGreenBg
        canvas.drawRoundRect(headerBg, 8f, 8f, paint)

        paint.color = primaryGreen
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.pdf_top_expenses), margin, startY, paint)

        val tableY = startY + 20f
        val colDate = margin
        val colDesc = margin + 65f
        val colCat = margin + 285f
        val colValue = pageWidth - margin

        // Table Header
        paint.color = tableHeaderBg
        canvas.drawRect(margin, tableY, pageWidth - margin, tableY + 28f, paint)
        
        paint.color = neutralGray
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(context.getString(R.string.pdf_date), colDate + 8f, tableY + 18f, paint)
        canvas.drawText(context.getString(R.string.pdf_description), colDesc + 8f, tableY + 18f, paint)
        canvas.drawText(context.getString(R.string.pdf_category), colCat + 8f, tableY + 18f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(context.getString(R.string.pdf_net_value), colValue - 8f, tableY + 18f, paint)
        paint.textAlign = Paint.Align.LEFT

        var currentY = tableY + 45f
        val sortedExpenses = expenses.sortedByDescending { it.amount }.take(10)
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        sortedExpenses.forEach { tx ->
            if (currentY > pageHeight - 60f) return@forEach 

            // Row background for alternating depth
            paint.color = Color.WHITE
            canvas.drawRect(margin, currentY - 15f, pageWidth - margin, currentY + 10f, paint)

            paint.color = Color.BLACK
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 9f
            canvas.drawText(tx.date.format(dateFormatter), colDate + 8f, currentY, paint)

            val desc = if (tx.title.length > 35) tx.title.take(32) + "..." else tx.title
            canvas.drawText(desc, colDesc + 8f, currentY, paint)

            // Category with color dot
            val cat = categories.find { it.id == tx.categoryId }
            val catName = cat?.let { getLocalizedCategoryName(context, it.name, it.icon, it.isDefault) } ?: context.getString(R.string.general_category)
            
            paint.color = cat?.color?.toInt() ?: Color.GRAY
            canvas.drawCircle(colCat + 12f, currentY - 3f, 3.5f, paint)
            
            paint.color = Color.BLACK
            canvas.drawText(catName, colCat + 22f, currentY, paint)

            // Amount
            paint.color = expenseRed
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(String.format(Locale.getDefault(), "- $ %.2f", tx.amount), colValue - 8f, currentY, paint)
            paint.textAlign = Paint.Align.LEFT

            // Thin separator line
            paint.color = borderGray
            paint.strokeWidth = 0.5f
            canvas.drawLine(margin, currentY + 12f, pageWidth - margin, currentY + 12f, paint)

            currentY += 30f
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
        
        val logoHeight = 12f
        val logoWidth = logoHeight * 4.5f
        
        val centerX = pageWidth / 2f
        val startX = centerX - (textWidth + 8f + logoWidth) / 2f
        
        canvas.drawText(text, startX, footerY, paint)
        
        val brandNameBitmap = drawableToBitmap(R.drawable.cashlyname, logoWidth.toInt(), logoHeight.toInt())
        if (brandNameBitmap != null) {
            canvas.drawBitmap(brandNameBitmap, startX + textWidth + 8f, footerY - 9f, paint)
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
