package com.subtracker.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.subtracker.app.data.model.Subscription
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * CSV export utility for subscription data.
 * Creates a CSV file and shares it via Android share intent.
 */
object CsvExporter {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    /**
     * Export subscriptions to CSV and trigger share intent.
     * @param context Android context
     * @param subscriptions List of subscriptions to export
     */
    fun exportAndShare(context: Context, subscriptions: List<Subscription>) {
        val csv = buildCsvString(subscriptions)
        val file = writeCsvFile(context, csv)
        shareFile(context, file)
    }

    /**
     * Build the CSV content string from subscriptions.
     */
    private fun buildCsvString(subscriptions: List<Subscription>): String {
        val sb = StringBuilder()
        sb.appendLine("Name,Cost,Currency,Billing Cycle,Category,Next Due Date,Monthly Equivalent,Notes")

        subscriptions.forEach { sub ->
            val dueDate = dateFormat.format(Date(sub.nextDueDate))
            val monthlyEquiv = "%.2f".format(sub.monthlyCost)
            val escapedName = "\"${sub.name.replace("\"", "\"\"")}\""
            val escapedNotes = "\"${sub.notes.replace("\"", "\"\"")}\""

            sb.appendLine("$escapedName,${sub.cost},${sub.currency},${sub.billingCycle.label},${sub.category.label},$dueDate,$monthlyEquiv,$escapedNotes")
        }

        return sb.toString()
    }

    /**
     * Write CSV string to a temporary file in app cache.
     */
    private fun writeCsvFile(context: Context, csv: String): File {
        val fileName = "subscriptions_${dateFormat.format(Date())}.csv"
        val file = File(context.cacheDir, fileName)
        file.writeText(csv)
        return file
    }

    /**
     * Share the CSV file via Android share intent.
     */
    private fun shareFile(context: Context, file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "My Subscriptions Export")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Export Subscriptions"))
    }
}
