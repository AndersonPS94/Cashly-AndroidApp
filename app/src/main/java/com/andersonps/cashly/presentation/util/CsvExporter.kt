package com.andersonps.cashly.presentation.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.andersonps.cashly.R
import java.io.File
import java.io.FileOutputStream

object CsvExporter {
    fun exportAndShare(context: Context, csvContent: String) {
        val fileName = "cashly_export_${System.currentTimeMillis()}.csv"
        val file = File(context.cacheDir, fileName)
        
        try {
            FileOutputStream(file).use { out ->
                out.write(csvContent.toByteArray())
            }
            
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.export_subject))
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(intent, context.getString(R.string.export_data_chooser)))
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
